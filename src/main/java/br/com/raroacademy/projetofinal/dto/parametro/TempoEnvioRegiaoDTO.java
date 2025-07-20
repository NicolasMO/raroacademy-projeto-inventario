package br.com.raroacademy.projetofinal.dto.parametro;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "DTO para definir o tempo de envio, em dias, para cada região")
public record TempoEnvioRegiaoDTO(
        @Schema(description = "Nome da região do país")
        @NotBlank(message = "regiao não pode ser vazia") String regiao,
        @Schema(description = "Tempo de envio (dias)")
        @NotNull(message = "tempoEnvioDias é obrigatório")
        @Min(value = 0, message = "tempoEnvioDias deve ser zero ou maior")
        Integer tempoEnvioDias
) {}
