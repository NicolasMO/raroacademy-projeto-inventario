package br.com.raroacademy.projetofinal.dto.colaborador;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO para alterar dados do endereço")
public record EnderecoParcialDTO(
        @Schema(description = "CEP do endereço")
        String cep,
        @Schema(description = "Tipo do endereço")
        String tipo_endereco
) {}