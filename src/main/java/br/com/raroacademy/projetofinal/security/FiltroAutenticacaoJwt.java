package br.com.raroacademy.projetofinal.security;

import br.com.raroacademy.projetofinal.dto.response.ApiErroResposta;
import br.com.raroacademy.projetofinal.exception.usuario.TokenInvalidoException;
import br.com.raroacademy.projetofinal.repository.usuario.UsuarioRepositorio;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Component
public class FiltroAutenticacaoJwt implements Filter {

    private final JwtService jwtService;
    private final UsuarioRepositorio usuarioRepositorio;
    private final ObjectMapper objectMapper;

    public FiltroAutenticacaoJwt(JwtService jwtService, UsuarioRepositorio usuarioRepositorio, ObjectMapper objectMapper) {
        this.jwtService = jwtService;
        this.usuarioRepositorio = usuarioRepositorio;
        this.objectMapper = objectMapper;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest requisicao = (HttpServletRequest) request;
        HttpServletResponse resposta = (HttpServletResponse) response;
        String cabecalhoAutorizacao = requisicao.getHeader("Authorization");

        try {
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
                }
            }

            chain.doFilter(request, response);

        } catch (TokenInvalidoException ex) {
            ApiErroResposta erro = new ApiErroResposta(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Token inválido",
                    ex.getMessage(),
                    List.of(ex.getMessage())
            );

            resposta.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resposta.setContentType("application//json");
            resposta.getWriter().write(objectMapper.writeValueAsString(erro));
        }
    }
}
