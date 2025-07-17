package br.com.raroacademy.projetofinal.security;

import br.com.raroacademy.projetofinal.repository.usuario.UsuarioRepositorio;
import jakarta.servlet.*;
import org.springframework.stereotype.Component;


@Component
public class FiltroAutenticacaoJwt implements Filter {

    private final JwtService jwtService;
    private final UsuarioRepositorio usuarioRepositorio;

    public FiltroAutenticacaoJwt(JwtService jwtService, UsuarioRepositorio usuarioRepositorio) {
        this.jwtService = jwtService;
        this.usuarioRepositorio = usuarioRepositorio;
    }
}
