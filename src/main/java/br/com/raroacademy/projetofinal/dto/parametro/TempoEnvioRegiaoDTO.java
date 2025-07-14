package br.com.raroacademy.projetofinal.dto.parametro;

import jakarta.validation.constraints.*;

public record TempoEnvioRegiaoDTO(
        @NotBlank String regiao,
        @NotNull @Min(0) Integer tempoEnvioDias
) {}
