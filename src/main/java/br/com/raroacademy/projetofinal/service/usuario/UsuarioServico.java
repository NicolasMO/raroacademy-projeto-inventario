package br.com.raroacademy.projetofinal.service.usuario;

import br.com.raroacademy.projetofinal.dto.usuario.UsuarioRequisicaoDTO;
import br.com.raroacademy.projetofinal.exception.usuario.EmailJaCadastradoException;
import br.com.raroacademy.projetofinal.exception.usuario.UsuarioNaoEncontradoException;
import br.com.raroacademy.projetofinal.model.usuario.TokenRecuperacaoSenha;
import br.com.raroacademy.projetofinal.model.usuario.Usuario;
import br.com.raroacademy.projetofinal.repository.usuario.TokenRecuperacaoSenhaRepositorio;
import br.com.raroacademy.projetofinal.repository.usuario.UsuarioRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsuarioServico {

    private final UsuarioRepositorio usuarioRepositorio;
    private final PasswordEncoder codificador;
    private final TokenRecuperacaoSenhaRepositorio tokenRepositorio;
    private final EmailServico emailServico;

    @Autowired
    public UsuarioServico(
            UsuarioRepositorio usuarioRepositorio,
            PasswordEncoder codificador,
            TokenRecuperacaoSenhaRepositorio tokenRepositorio,
            EmailServico emailServico
    ) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.codificador = codificador;
        this.tokenRepositorio = tokenRepositorio;
        this.emailServico = emailServico;
    }

    public Usuario criar(Usuario usuario) {
        String emailNormalizado = usuario.getEmail().toLowerCase();

        if (usuarioRepositorio.findByEmail(emailNormalizado).isPresent()) {
            throw new EmailJaCadastradoException("Já existe um usuário com este e-mail.");
        }

        usuario.setEmail(emailNormalizado);
        usuario.setSenha(codificador.encode(usuario.getSenha()));
        return usuarioRepositorio.save(usuario);
    }

    public void solicitarRecuperacaoSenha(String email) {
        String emailNormalizado = email.toLowerCase();

        Usuario usuario = usuarioRepositorio.findByEmail(emailNormalizado)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário com este e-mail não foi encontrado."));

        TokenRecuperacaoSenha token = TokenRecuperacaoSenha.gerarPara(usuario);
        tokenRepositorio.save(token);

        String corpo = String.format("""
            <html>
            <body>
                <h2>Recuperação de senha</h2>
                <p>Olá, %s!</p>
                <p>Use o código abaixo para redefinir sua senha:</p>
                <p style="font-size: 14px; font-weight: bold;">%s</p>
                <p><em>Este código é válido por 2 horas.</em></p>
            </body>
            </html>
        """, usuario.getNome(), token.getToken());

        emailServico.enviarEmail(usuario.getEmail(), "Recuperação de Senha", corpo);
    }

    public void redefinirSenha(String token, String novaSenha) {
        var tokenRecuperacao = tokenRepositorio.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Token inválido."));

        if (tokenRecuperacao.isUtilizado() || tokenRecuperacao.getDataExpiracao().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Token expirado ou já utilizado.");
        }

        Usuario usuario = tokenRecuperacao.getUsuario();
        usuario.setSenha(codificador.encode(novaSenha));
        usuarioRepositorio.save(usuario);

        tokenRecuperacao.setUtilizado(true);
        tokenRepositorio.save(tokenRecuperacao);
    }

    public List<Usuario> listarTodos() {
        return usuarioRepositorio.findAll();
    }

    public Usuario atualizar(Long id, UsuarioRequisicaoDTO dto) {
        Usuario usuario = usuarioRepositorio.findById(id)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário não encontrado."));

        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email().toLowerCase());
        usuario.setSenha(codificador.encode(dto.senha()));

        return usuarioRepositorio.save(usuario);
    }

    public void deletar(Long id) {
        if (!usuarioRepositorio.existsById(id)) {
            throw new UsuarioNaoEncontradoException("Usuário não encontrado.");
        }
        usuarioRepositorio.deleteById(id);
    }

    public Usuario criarDTO(UsuarioRequisicaoDTO dto) {
        if (usuarioRepositorio.findByEmail(dto.email()).isPresent()) {
            throw new EmailJaCadastradoException("Já existe um usuário com este e-mail.");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email());
        usuario.setSenha(codificador.encode(dto.senha()));

        return usuarioRepositorio.save(usuario);
    }
}
