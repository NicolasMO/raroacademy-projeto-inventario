package br.com.raroacademy.projetofinal.dto.pedido;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO para mostrar o total de equipamentos no pedido por status")
public record PedidoTotalEquipamentosPorPeriodoDTO(
		@Schema(description = "Número total de equipamentos que foram solicitados")
		long totalSolicitados,
		@Schema(description = "Número total de equipamentos que foram entregues")
		long totalEntregues,
		@Schema(description = "Número total de equipamentos que estão pendentes")
		long totalPendentes
) {}
