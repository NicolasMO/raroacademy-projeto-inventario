package br.com.raroacademy.projetofinal.dto.pedido;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "DTO para os equipamentos pedidos para reposição")
public record EquipamentoPedidoDTO(
		@Schema(description = "Identificador no banco do equipamento sendo pedido")
		Long equipamentoId,
		
	    @NotNull(message = "O modelo é obrigatório")
	    @NotBlank(message = "O modelo não pode estar em branco")
		@Schema(description = "Modelo do equipamento sendo reposto")
	    String modelo,

	    @NotNull(message = "A marca é obrigatória")
	    @NotBlank(message = "A marca não pode estar em branco")
		@Schema(description = "Marca do equipamento sendo reposto")
	    String marca,

	    @NotNull(message = "O tipo de equipamento é obrigatório")
	    @NotBlank(message = "O tipo de equipamento não pode estar em branco")
		@Schema(description = "Tipo do equipamento sendo reposto")
	    String tipoEquipamento,

		@Schema(description = "Indica se o pedido já foi entregue")
	    boolean entregue,
	    
	    @NotNull(message = "A lista de especificações é obrigatória")
	    @Size(min = 1, message = "Cada equipamento deve conter ao menos uma especificação")
		@Schema(description = "Especificações do equipamento sendo reposto")
	    List<@Valid EquipamentoPedidoEspecificacaoDTO> especificacoes
) {}
