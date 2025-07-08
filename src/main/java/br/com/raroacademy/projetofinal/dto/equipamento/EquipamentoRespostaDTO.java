package br.com.raroacademy.projetofinal.dto.equipamento;

import java.time.LocalDate;
import java.util.List;

public record EquipamentoRespostaDTO(
		String numeroSerie,
	    String modelo,
	    String marca,
	    LocalDate dataAquisicao,
	    Integer tempoDeUso,
	    String status,
	    String tipoEquipamento,
	    List<EspecificacaoRespostaDTO> especificacoes
) {}