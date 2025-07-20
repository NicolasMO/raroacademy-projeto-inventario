package br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "DTO de resposta para o cadastro do tipo do equipamento")
public record TipoEquipamentoRespostaDTO(
		@Schema(description = "Identificador do tipo do equipamento cadastrado")
		Long id,
		@Schema(description = "Nome do tipo do equipamento cadastrado")
        String nome,
		@Schema(description = "Tempo de configuração do tipo do equipamento cadastrado")
        Integer tempoConfiguracao,
		@Schema(description = "Estoque mínimo do tipo do equipamento cadastrado")
        Integer estoqueMinimo
) {}
