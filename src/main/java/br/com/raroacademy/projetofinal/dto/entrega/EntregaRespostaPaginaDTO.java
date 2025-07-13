package br.com.raroacademy.projetofinal.dto.entrega;

import java.util.List;

public record EntregaRespostaPaginaDTO(
		long totalEquipamentosSolicitados,
	    long totalEquipamentosEntregues,
	    long totalEquipamentosPendentes,
		List<EntregaRespostaDTO> entregas,
	    int paginaAtual,
	    int totalPaginas,
	    long totalElementos	    
) {}
