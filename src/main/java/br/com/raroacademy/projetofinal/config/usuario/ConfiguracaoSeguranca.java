package br.com.raroacademy.projetofinal.config.usuario;


import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import br.com.raroacademy.projetofinal.security.FiltroAutenticacaoJwt;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@Profile("!segurancaParaTeste")
@SecurityScheme(name = ConfiguracaoSeguranca.SECURITY, type = SecuritySchemeType.HTTP, bearerFormat = "JWT", scheme = "bearer")
public class ConfiguracaoSeguranca {

    private static final String[] ROTAS_PUBLICAS = {
            "/autenticacao/login",
            "/usuarios",
            "/usuarios/confirmar",
            "/usuarios/esqueci-senha",
            "/usuarios/redefinir-senha"
    };

    public static final String SECURITY = "bearerAuth";


    @Bean
    public SecurityFilterChain configurarSeguranca(HttpSecurity http, FiltroAutenticacaoJwt filtroAutenticacaoJwt) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers("/v3/api-docs/**", "swagger-ui/**", "swagger-ui.html").permitAll();
                    auth.requestMatchers(ROTAS_PUBLICAS).permitAll();
                    auth.anyRequest().authenticated();
                })
                .addFilterBefore(filtroAutenticacaoJwt, UsernamePasswordAuthenticationFilter.class)
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .exceptionHandling(ex -> ex.authenticationEntryPoint(this::tratarNaoAutenticado));

        return http.build();
    }

    private void tratarNaoAutenticado(
            jakarta.servlet.http.HttpServletRequest req,
            HttpServletResponse res,
            org.springframework.security.core.AuthenticationException ex) throws java.io.IOException {

        res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        res.setContentType("application/json");
        res.getWriter().write("{\"erro\": \"Usuário não autenticado\"}");
    }
}
