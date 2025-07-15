package br.com.raroacademy.projetofinal.dto.pedido;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "DTO para pegar as especificações do equipamento no pedido")
public record EquipamentoPedidoEspecificacaoDTO(
		@NotNull(message = "A descrição da especificação é obrigatória")
	    @NotBlank(message = "A descrição da especificação não pode estar em branco")
		@Schema(description = "Descrição da especificação")
	    String descricao,

	    @NotNull(message = "O valor da especificação é obrigatório")
	    @NotBlank(message = "O valor da especificação não pode estar em branco")
		@Schema(description = "Valor da especificação")
	    String valor
) {}
