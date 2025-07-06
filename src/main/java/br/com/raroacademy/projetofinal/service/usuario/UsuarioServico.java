package br.com.raroacademy.projetofinal.service.usuario;

import br.com.raroacademy.projetofinal.model.usuario.TokenRecuperacaoSenha;
import br.com.raroacademy.projetofinal.model.usuario.Usuario;
import br.com.raroacademy.projetofinal.repository.usuario.TokenRecuperacaoSenhaRepositorio;
import br.com.raroacademy.projetofinal.repository.usuario.UsuarioRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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
        usuario.setSenha(codificador.encode(usuario.getSenha()));
        return usuarioRepositorio.save(usuario);
    }

    public void solicitarRecuperacaoSenha(String email) {
        Usuario usuario = usuarioRepositorio
                .findByEmail(email.toLowerCase())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado."));

        TokenRecuperacaoSenha token = TokenRecuperacaoSenha.gerarPara(usuario);
        tokenRepositorio.save(token);
    }
}
