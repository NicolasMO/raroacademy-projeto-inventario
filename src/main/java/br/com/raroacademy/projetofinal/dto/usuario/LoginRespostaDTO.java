package br.com.raroacademy.projetofinal.dto.usuario;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO para retornar sucesso de login/ token gerado no login")
public record LoginRespostaDTO(
        @Schema(description = "Mensagem a ser mostrada/token gerado")
        String tokenJwt
) {}
