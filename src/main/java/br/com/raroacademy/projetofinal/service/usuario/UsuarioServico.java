package br.com.raroacademy.projetofinal.service.usuario;

import br.com.raroacademy.projetofinal.model.usuario.Usuario;
import br.com.raroacademy.projetofinal.repository.usuario.UsuarioRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioServico {

    private final UsuarioRepositorio usuarioRepositorio;
    private final PasswordEncoder encoder;

    @Autowired
    public UsuarioServico(UsuarioRepositorio usuarioRepositorio, PasswordEncoder encoder) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.encoder = encoder;
    }

    public Usuario criar(Usuario usuario) {

        usuario.setSenha(encoder.encode(usuario.getSenha()));
        return usuarioRepositorio.save(usuario);
    }
}
