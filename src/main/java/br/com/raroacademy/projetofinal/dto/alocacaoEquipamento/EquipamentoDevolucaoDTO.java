package br.com.raroacademy.projetofinal.dto.alocacaoEquipamento;

import jakarta.validation.constraints.NotBlank;

public record EquipamentoDevolucaoDTO(
        @NotBlank String observacao
) {}