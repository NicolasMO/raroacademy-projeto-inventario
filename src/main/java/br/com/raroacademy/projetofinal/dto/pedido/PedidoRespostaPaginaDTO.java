package br.com.raroacademy.projetofinal.dto.pedido;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "DTO para paginação dos pedidos")
public record PedidoRespostaPaginaDTO(
		long totalEquipamentosSolicitados,
	    long totalEquipamentosEntregues,
	    long totalEquipamentosPendentes,
		List<PedidoRespostaDTO> pedidos,
	    int paginaAtual,
	    int totalPaginas,
	    long totalElementos	    
) {}
