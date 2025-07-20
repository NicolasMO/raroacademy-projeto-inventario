package br.com.raroacademy.projetofinal.dto.equipamento.especificacao;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO da resposta ao cadastrar os dados da especificação")
public record EspecificacaoRespostaDTO(
		@Schema(description = "Identificador do cadastro da especificação")
		Long id,
		@Schema(description = "Descrição da especificação cadastrada")
        String descricao,
		@Schema(description = "Valor da especificação cadastrada")
        String valor
) {}
