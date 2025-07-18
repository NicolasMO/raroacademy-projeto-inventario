package br.com.raroacademy.projetofinal.dto.alocacaoEquipamento;

import java.util.List;

public record EquipamentoAlocadoRelatorioDTO(
		long totalPrevisto,
	    long totalDevolvido,
	    long totalPendente,
	    int paginaAtual,
	    int totalPaginas,
	    long totalElementos,
	    int quantidadePorPagina,
	    List<EquipamentoAlocadoRespostaDTO> detalhes
) {}
