package br.com.raroacademy.projetofinal.dto.erro;

import java.time.LocalDateTime;

public record ApiErroResposta(
        String mensagem,
        int status,
        LocalDateTime timestamp
) {
    public static ApiErroResposta criar(String mensagem, int status) {
        return new ApiErroResposta(mensagem, status, LocalDateTime.now());
    }
}
