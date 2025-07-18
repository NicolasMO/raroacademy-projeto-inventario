package br.com.raroacademy.projetofinal.security;

import br.com.raroacademy.projetofinal.repository.usuario.UsuarioRepositorio;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collections;

@Component
public class FiltroAutenticacaoJwt implements Filter {

    private final JwtService jwtService;
    private final UsuarioRepositorio usuarioRepositorio;

    public FiltroAutenticacaoJwt(JwtService jwtService, UsuarioRepositorio usuarioRepositorio) {
        this.jwtService = jwtService;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest requisicao = (HttpServletRequest) request;
        String cabecalhoAutorizacao = requisicao.getHeader("Authorization");

        if (cabecalhoAutorizacao != null && cabecalhoAutorizacao.startsWith("Bearer ")) {
            String jwt = cabecalhoAutorizacao.substring(7);
            String email = jwtService.validarToken(jwt);

            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                usuarioRepositorio.findByEmail(email).ifPresent(usuario -> {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            usuario.getEmail(),
                            null,
                            Collections.emptyList()
                    );
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    System.out.println("Usuário autenticado via JWT: " + email);
                });
            } else {
                ((jakarta.servlet.http.HttpServletResponse) response).sendError(
                        jakarta.servlet.http.HttpServletResponse.SC_UNAUTHORIZED, "Token JWT inválido"
                );
                return;
            }
        }

        chain.doFilter(request, response);
    }
}
