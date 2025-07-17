package br.com.raroacademy.projetofinal.security;

import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;

@Component
public class JwtService {
    private final String CHAVE_SECRETA = "sua-chave-secreta-muito-grande-e-segura-para-o-jwt-1234567890";
    private final long DURACAO_TOKEN_MILLIS = 2 * 60 * 60 * 1000;

    private Key obterChave() {
        return Keys.hmacShaKeyFor(CHAVE_SECRETA.getBytes());
    }
}
