package br.com.raroacademy.projetofinal.dto.parametro;

import jakarta.validation.constraints.*;
import java.util.List;

public record ParametroDTO(
        @NotNull @Min(0) Integer tempoMedioReposicaoDias,
        @NotNull @Min(0) Integer tempoMedioConsumoEstoqueDias,
        @NotNull @DecimalMin("0.0") @DecimalMax("100.0") Double taxaMediaDefeituososPercentual,
        @NotNull List<TempoEnvioRegiaoDTO> temposEnvio
) {}
