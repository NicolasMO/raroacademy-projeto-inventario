package br.com.raroacademy.projetofinal.dto.alocacaoEquipamento;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;

public record EquipamentoDevolucaoDTO(
        @NotBlank String observacao,
        LocalDate dataDevolucao
) {}