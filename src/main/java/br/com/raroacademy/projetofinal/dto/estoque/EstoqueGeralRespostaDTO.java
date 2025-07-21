package br.com.raroacademy.projetofinal.dto.estoque;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO para resposta")
public record EstoqueGeralRespostaDTO(
		@Schema(description = "Identificador do registro do estoque")
		Long id,
		@Schema(description = "Tipo de equipamento do registro do estoque")
		String tipoEquipamento,
		@Schema(description = "Estoque mínimo do tipo de equipamento")
	    Integer estoqueMinimo,
		@Schema(description = "Quantidade atual do tipo de equipamento")
	    Long quantidadeAtual
) {}
