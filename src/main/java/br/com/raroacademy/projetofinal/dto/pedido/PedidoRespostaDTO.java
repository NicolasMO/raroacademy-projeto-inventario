package br.com.raroacademy.projetofinal.dto.pedido;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;

@Schema(description = "DTO de resposta à requisição dos pedidos de novos equipamentos")
public record PedidoRespostaDTO(
		@Schema(description = "Identificador do registro do pedido")
		Long idPedido,
		@Schema(description = "Data da solicitação do pedido")
	    LocalDate dataSolicitacao,
		@Schema(description = "Data da entrega prevista dos equipamentos")
	    LocalDate dataPrevisaoEntrega,
		@Schema(description = "Data da entrega do pedido")
	    LocalDate dataEntrega,
		@Schema(description = "Status do pedido, se foi entregue ou não")
	    String status,
		@Schema(description = "Lista de equipamentos no pedido")
	    List<EquipamentoPedidoDTO> equipamentos
) {}
