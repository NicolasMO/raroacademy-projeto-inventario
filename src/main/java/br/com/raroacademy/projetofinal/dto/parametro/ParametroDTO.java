package br.com.raroacademy.projetofinal.dto.parametro;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

@Schema(description = "DTO para cadastrar e atualizar os parâmetros")
public record ParametroDTO(
        @Schema(description = "Tempo médio para repôr equipamentos")
        @NotNull @Min(0) Integer tempoMedioReposicaoDias,
        @Schema(description = "Tempo médio de consumo do estoque")
        @NotNull @Min(0) Integer tempoMedioConsumoEstoqueDias,
        @Schema(description = "Taxa média dos equipamentos que ficam com defeito")
        @NotNull @DecimalMin("0.0") Double taxaMediaDefeituososPercentual,

        @NotEmpty(message = "temposEnvio não pode ser vazio")
        @Schema(description = "Tempo de envio por região")
        @Valid List<TempoEnvioRegiaoDTO> temposEnvio,

        @NotNull(message = "tipoEquipamentoId é obrigatório")
        @Schema(description = "Tipo de equipamento do parâmetro")
        Long tipoEquipamentoId
) {}
