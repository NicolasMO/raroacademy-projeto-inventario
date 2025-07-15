package br.com.raroacademy.projetofinal.dto.pedido;

import java.time.LocalDate;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "DTO para requisição do pedido de equipamento")
public record PedidoRequisicaoDTO(
		@NotNull(message = "A data de solicitação é obrigatória")
		@Schema(description = "Data em que a solicitação foi feita")
	    LocalDate dataSolicitacao,

		@Schema(description = "Data de previsão da entrega do pedido")
	    LocalDate dataPrevisaoEntrega,

	    @NotNull(message = "A lista de equipamentos é obrigatória")
	    @Size(min = 1, message = "A entrega deve conter ao menos um equipamento")
		@Schema(description = "Lista de equipamentos solicitados")
	    List<@Valid EquipamentoPedidoDTO> equipamentos
) {}
