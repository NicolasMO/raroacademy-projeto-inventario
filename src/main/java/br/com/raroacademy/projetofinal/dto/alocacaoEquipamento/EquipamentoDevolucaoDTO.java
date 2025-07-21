package br.com.raroacademy.projetofinal.dto.alocacaoEquipamento;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "DTO para registrar a devolução de um equipamento")
public record EquipamentoDevolucaoDTO(
        @Schema(description = "Observação pertinente")
        @NotBlank String observacao,
        @Schema(description = "Data que a devolução foi feita")
        LocalDate dataDevolucao
) {}