package br.com.raroacademy.projetofinal.dto.entrega;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EntregaRequisicaoDTO(
		@NotNull(message = "A data de solicitação é obrigatória")
	    LocalDate dataSolicitacao,

	    LocalDate dataPrevisaoEntrega,

	    @NotNull(message = "A lista de equipamentos é obrigatória")
	    @Size(min = 1, message = "A entrega deve conter ao menos um equipamento")
	    List<@Valid EquipamentoEntregaDTO> equipamentos
) {}
