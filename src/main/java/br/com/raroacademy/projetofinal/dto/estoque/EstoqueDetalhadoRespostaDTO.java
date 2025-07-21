package br.com.raroacademy.projetofinal.dto.estoque;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoRespostaDTO;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO da resposta dos detalhes do estoque de um tipo de equipamento")
public record EstoqueDetalhadoRespostaDTO(
		@Schema(description = "Identificador do registro dos detalhes do estoque de um tipo de equipamento")
		Long id,
		@Schema(description = "Tipo de equipamento")
	    String tipoEquipamento,
		@Schema(description = "Estoque mínimo do tipo de equipamento")
	    Integer estoqueMinimo,
		@Schema(description = "Quantidade atual do tipo de equipamento")
	    Long quantidadeEstoqueAtual,
	    @JsonInclude(JsonInclude.Include.NON_NULL)
		@Schema(description = "Status do estoque")
	    Long quantidadeEstoqueStatus,
		@Schema(description = "Lista de equipamentos do tipo")
	    List<EquipamentoRespostaDTO> equipamentos
) {}
