package br.com.raroacademy.projetofinal.dto.equipamento;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CadastroEquipamentoDTO(
        @NotBlank @NotNull String numeroSerie,
        @NotBlank @NotNull String modelo,
        @NotBlank @NotNull String marca,
        @NotBlank @NotNull LocalDate dataAquisicao,
        @NotBlank @NotNull Long tipoEquipamentoId,
        @NotBlank @NotNull List<Long> especificacoesIds
) {}
