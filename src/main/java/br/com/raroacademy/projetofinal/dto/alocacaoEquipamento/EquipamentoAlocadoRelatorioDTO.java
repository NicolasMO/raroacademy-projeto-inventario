package br.com.raroacademy.projetofinal.dto.alocacaoEquipamento;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "DTO para o relatório de equipamentos alocados")
public record EquipamentoAlocadoRelatorioDTO(
		@Schema(description = "Total de equipamentos previstos para alocação")
		long totalPrevisto,
		@Schema(description = "Total de equipamentos devolvidos")
	    long totalDevolvido,
		@Schema(description = "Total de equipamentos pendentes para alocar")
	    long totalPendente,
		@Schema(description = "Número da página atual da listagem")
	    int paginaAtual,
		@Schema(description = "Número total de páginas da listagem")
	    int totalPaginas,
		@Schema(description = "Número total de equipamentos alocados")
	    long totalElementos,
		@Schema(description = "Número de alocações por página")
	    int quantidadePorPagina,
		@Schema(description = "Detalhes pertinentes")
	    List<EquipamentoAlocadoRespostaDTO> detalhes
) {}
