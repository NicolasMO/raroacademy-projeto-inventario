package br.com.raroacademy.projetofinal.dto.pedido;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "DTO para paginação dos pedidos")
public record PedidoRespostaPaginaDTO(
		@Schema(description = "Número total de equipamentos que foram solicitados")
		long totalEquipamentosSolicitados,
		@Schema(description = "Número total de equipamentos que foram entregues")
	    long totalEquipamentosEntregues,
		@Schema(description = "Número total de equipamentos que estão pendentes")
	    long totalEquipamentosPendentes,
		@Schema(description = "Lista de pedidos")
		List<PedidoRespostaDTO> pedidos,
		@Schema(description = "Página atual da listagem")
	    int paginaAtual,
		@Schema(description = "Número total de páginas da lista")
	    int totalPaginas,
		@Schema(description = "Número total de elementos")
	    long totalElementos	    
) {}
