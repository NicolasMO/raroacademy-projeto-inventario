package br.com.raroacademy.projetofinal.dto.estoque;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "DTO para paginação dos detalhes do estoque de um equipamento")
public record EstoqueDetalhadoPaginaDTO(
		@Schema(description = "Conteúdo do estoque de um equipamento")
		List<EstoqueDetalhadoRespostaDTO> content,
		@Schema(description = "Página atual dos detalhes")
	    int paginaAtual,
		@Schema(description = "Total de páginas de detalhes")
	    int totalPaginas,
		@Schema(description = "Total de elementos alocados")
	    long totalElementos,
		@Schema(description = "Tamanho da paginação")
	    int tamanhoPagina,
		@Schema(description = "Informa se é última página ou não")
	    boolean ultimaPagina
) {}
