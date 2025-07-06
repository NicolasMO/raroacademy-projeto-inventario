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
}
