package br.com.raroacademy.projetofinal.dto.alocacaoEquipamento;

import java.time.LocalDate;

import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EquipamentoAlocadoRecebimentoDTO(
		@NotNull 
		Long equipamentoAlocadoId,
		@NotNull 
		String numeroSerie,
		@NotNull
	    LocalDate dataDevolucao,
	    @NotNull 
	    STATUS_EQUIPAMENTO statusEquipamento,
	    @NotBlank 
	    String observacao
) {}