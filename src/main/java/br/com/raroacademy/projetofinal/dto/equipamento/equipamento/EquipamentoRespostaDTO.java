package br.com.raroacademy.projetofinal.dto.equipamento.equipamento;

import java.time.LocalDate;
import java.util.List;

import br.com.raroacademy.projetofinal.dto.equipamento.especificacao.EspecificacaoRespostaDTO;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO da resposta do cadastro de equipamento")
public record EquipamentoRespostaDTO(
		@Schema(description = "Número de série do equipamento cadastrado")
		String numeroSerie,
		@Schema(description = "Modelo do equipamento cadastrado")
	    String modelo,
		@Schema(description = "Marca do equipamento cadastrado")
	    String marca,
		@Schema(description = "Data de aquisição do equipamento cadastrado")
	    LocalDate dataAquisicao,
		@Schema(description = "Tempo de uso do equipamento cadastrado")
	    Integer tempoDeUso,
		@Schema(description = "Status do equipamento cadastrado")
	    STATUS_EQUIPAMENTO status,
		@Schema(description = "Tipo do equipamento cadastrado")
	    String tipoEquipamento,
		@Schema(description = "Especificações do equipamento cadastrado")
	    List<EspecificacaoRespostaDTO> especificacoes
) {}