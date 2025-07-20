package br.com.raroacademy.projetofinal.security;

import br.com.raroacademy.projetofinal.exception.usuario.TokenInvalidoException;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtService {
    private final String CHAVE_SECRETA = "sua-chave-secreta-muito-grande-e-segura-para-o-jwt-1234567890";
    private final long DURACAO_TOKEN_MILLIS = 2 * 60 * 60 * 1000;

    private Key obterChave() {
        return Keys.hmacShaKeyFor(CHAVE_SECRETA.getBytes());
    }

    public String gerarToken(String email) {
        Date agora = new Date();
        Date expiracao = new Date(agora.getTime() + DURACAO_TOKEN_MILLIS);

        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(agora)
                .setExpiration(expiracao)
                .signWith(obterChave(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String validarToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(obterChave())
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();
        } catch (JwtException e) {
            throw new TokenInvalidoException("Token JWT inválido ou malformado.");
        }
    }
}
