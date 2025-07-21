package br.com.raroacademy.projetofinal.dto.pedido;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "DTO para confirmação da entrega de equipamento do pedido")
public record PedidoConfirmarEquipamentoDTO(
		@NotNull(message = "O ID do equipamento é obrigatório")
		@Schema(description = "Identificador do equipamento no pedido")
	    Long idEquipamento,

	    @NotNull(message = "O número de série é obrigatório")
	    @NotBlank(message = "O número de série não pode estar em branco")
		@Schema(description = "Número de série do equipamento no pedido")
	    String numeroSerie,

		@Schema(description = "Data de entrega do pedido")
	    LocalDate dataEntrega
) {}