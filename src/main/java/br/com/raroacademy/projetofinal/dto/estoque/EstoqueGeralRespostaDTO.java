package br.com.raroacademy.projetofinal.dto.estoque;

public record EstoqueGeralRespostaDTO(
		String tipoEquipamento,
	    Integer estoqueMinimo,
	    Long quantidadeAtual
) {}
