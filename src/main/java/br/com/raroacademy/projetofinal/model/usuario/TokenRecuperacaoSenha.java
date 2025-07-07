package br.com.raroacademy.projetofinal.model.usuario;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;


@Entity
@Getter
@Setter
public class TokenRecuperacaoSenha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String token;

    private LocalDateTime dataExpiracao;

    private boolean utilizado = false;

    @ManyToOne
    private Usuario usuario;

    public static TokenRecuperacaoSenha gerarPara(Usuario usuario) {
        TokenRecuperacaoSenha t = new TokenRecuperacaoSenha();
        t.setToken(gerarTokenCurto());
        t.setDataExpiracao(LocalDateTime.now().plusHours(2));
        t.setUsuario(usuario);
        return t;
    }

    private static String gerarTokenCurto() {
        byte[] randomBytes = new byte[12];
        new java.security.SecureRandom().nextBytes(randomBytes);
        return java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

}
