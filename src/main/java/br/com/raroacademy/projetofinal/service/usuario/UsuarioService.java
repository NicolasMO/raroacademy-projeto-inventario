package br.com.raroacademy.projetofinal.service.usuario;

import br.com.raroacademy.projetofinal.dto.usuario.UsuarioRequisicaoDTO;
import br.com.raroacademy.projetofinal.enums.TipoToken;
import br.com.raroacademy.projetofinal.exception.usuario.*;
import br.com.raroacademy.projetofinal.model.usuario.TokenUsuario;
import br.com.raroacademy.projetofinal.model.usuario.Usuario;
import br.com.raroacademy.projetofinal.repository.usuario.TokenUsuarioRepository;
import br.com.raroacademy.projetofinal.repository.usuario.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder codificador;
    private final TokenUsuarioRepository tokenUsuarioRepository;
    private final EmailService emailService;

    @Autowired
    public UsuarioService(
        UsuarioRepository usuarioRepository,
        PasswordEncoder codificador,
        TokenUsuarioRepository tokenUsuarioRepository,
        EmailService emailService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.codificador = codificador;
        this.tokenUsuarioRepository = tokenUsuarioRepository;
        this.emailService = emailService;
    }

    public Usuario criarDTO(UsuarioRequisicaoDTO dto) {
        if (usuarioRepository.findByEmail(dto.email()).isPresent()) {
            throw new EmailJaCadastradoException("Já existe um usuário com este e-mail.");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email().toLowerCase());
        usuario.setSenha(codificador.encode(dto.senha()));
        usuario.setAtivo(false);

        usuarioRepository.save(usuario);

        TokenUsuario token = new TokenUsuario(
            UUID.randomUUID().toString(),
            LocalDateTime.now().plusHours(2),
            TipoToken.CONFIRMACAO_CADASTRO,
            usuario
        );
        tokenUsuarioRepository.save(token);

        String link = "http://localhost:8080/usuarios/confirmar?token=" + token.getToken();
        String corpo = String.format("""
            <html>
            <body>
                <h2>Confirmação de Cadastro</h2>
                <p>Olá, %s!</p>
                <p>Confirme seu cadastro clicando no link abaixo:</p>
                <p><a href="%s">Confirmar Cadastro</a></p>
                <p><em>Este link expira em 2 horas.</em></p>
            </body>
            </html>
        """, usuario.getNome(), link);

        emailService.enviarEmail(usuario.getEmail(), "Ative sua conta", corpo);

        return usuario;
    }

    public void confirmarCadastro(String token) {
        TokenUsuario tokenUsuario = tokenUsuarioRepository.findByToken(token).orElseThrow(() -> new TokenInvalidoException("Token invalido."));

        if (tokenUsuario.isUtilizado() || tokenUsuario.getDataExpiracao().isBefore(LocalDateTime.now())) {
            throw new TokenExpiradoOuUtilizadoException("Token expirado ou já utilizado.");
        }

        if (!tokenUsuario.getTipo().equals(TipoToken.CONFIRMACAO_CADASTRO)) {
            throw new RuntimeException("Tipo de token inválido para confirmação de cadastro.");
        }

        Usuario usuario = tokenUsuario.getUsuario();
        usuario.setAtivo(true);
        usuarioRepository.save(usuario);

        tokenUsuario.setUtilizado(true);
        tokenUsuarioRepository.save(tokenUsuario);
    }

    public void solicitarRecuperacaoSenha(String email) {
        String emailNormalizado = email.toLowerCase();

        Usuario usuario = usuarioRepository.findByEmail(emailNormalizado).orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário com este e-mail não foi encontrado."));

        TokenUsuario token = new TokenUsuario(
            UUID.randomUUID().toString(),
            LocalDateTime.now().plusHours(2),
            TipoToken.RECUPERACAO_SENHA,
            usuario
        );
        tokenUsuarioRepository.save(token);

        String corpo = String.format("""
            <html>
            <body>
                <h2>Recuperação de Senha</h2>
                <p>Olá, %s!</p>
                <p>Use o código abaixo para redefinir sua senha:</p>
                <p style="font-size: 14px; font-weight: bold;">%s</p>
                <p><em>Este código é válido por 2 horas.</em></p>
            </body>
            </html>
        """, usuario.getNome(), token.getToken());

        emailService.enviarEmail(usuario.getEmail(), "Recupere sua senha", corpo);
    }

    public void redefinirSenha(String token, String novaSenha) {
        TokenUsuario tokenRecuperacao = tokenUsuarioRepository.findByToken(token).orElseThrow(() -> new TokenInvalidoException("Este token não é válido."));

        if (tokenRecuperacao.isUtilizado() || tokenRecuperacao.getDataExpiracao().isBefore(LocalDateTime.now())) {
            throw new TokenExpiradoOuUtilizadoException("Este token está expirado ou já foi utilizado.");
        }

        if (!tokenRecuperacao.getTipo().equals(TipoToken.RECUPERACAO_SENHA)) {
            throw new RuntimeException("Tipo de token inválido para redefinição de senha.");
        }

        Usuario usuario = tokenRecuperacao.getUsuario();

        if (codificador.matches(novaSenha, usuario.getSenha())) {
            throw new SenhaRepetidaException("A nova senha não pode ser igual à senha atual.");
        }

        usuario.setSenha(codificador.encode(novaSenha));
        usuarioRepository.save(usuario);

        tokenRecuperacao.setUtilizado(true);
        tokenUsuarioRepository.save(tokenRecuperacao);
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Usuario atualizar(Long id, UsuarioRequisicaoDTO dto) {
        Usuario usuario = usuarioRepository.findById(id).orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado."));

        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email().toLowerCase());
        usuario.setSenha(codificador.encode(dto.senha()));

        return usuarioRepository.save(usuario);
    }

    public void deletar(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new UsuarioNaoEncontradoException("Usuário não encontrado.");
        }
        usuarioRepository.deleteById(id);
    }
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id).orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado."));
    }

    public void reenviarConfirmacaoCadastro(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário com este e-mail não foi encontrado."));

        if (usuario.isAtivo()) {
            throw new UsuarioJaConfirmadoException("Este usuário já está com o cadastro confirmado.");
        }

        TokenUsuario novoToken = new TokenUsuario(
                UUID.randomUUID().toString(),
                LocalDateTime.now().plusHours(2),
                TipoToken.CONFIRMACAO_CADASTRO,
                usuario
        );

        tokenUsuarioRepository.save(novoToken);

        String link = "http://localhost:8080/usuarios/confirmar?token=" + novoToken.getToken();
        String corpo = String.format("""
        <html>
        <body>
            <h2>Novo Link de Confirmação</h2>
            <p>Olá, %s!</p>
            <p>Este é seu novo link para confirmar o cadastro:</p>
            <p><a href="%s">Confirmar Cadastro</a></p>
            <p><em>Este link expira em 2 horas.</em></p>
        </body>
        </html>
    """, usuario.getNome(), link);

        emailService.enviarEmail(usuario.getEmail(), "Novo link de confirmação", corpo);
    }
}
