package br.com.raroacademy.projetofinal.dto.alocacaoEquipamento;

import java.time.LocalDate;

import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "DTO para o recebimento de um equipamento que estava alocado")
public record EquipamentoAlocadoRecebimentoDTO(
		@NotNull
		@Schema(description = "Identificador do cadastro do equipamento")
		Long equipamentoAlocadoId,
		@NotNull
		@Schema(description = "Número de série do equipamento")
		String numeroSerie,
		@NotNull
		@Schema(description = "Data de devolução do equipamento")
	    LocalDate dataDevolucao,
	    @NotNull
		@Schema(description = "Status atual do equipamento")
	    STATUS_EQUIPAMENTO statusEquipamento,
	    @NotBlank
		@Schema(description = "Observação pertinente")
	    String observacao
) {}