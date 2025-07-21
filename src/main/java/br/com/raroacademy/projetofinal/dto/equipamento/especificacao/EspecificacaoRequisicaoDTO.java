package br.com.raroacademy.projetofinal.dto.equipamento.especificacao;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "DTO para cadastrar os dados da especificação")
public record EspecificacaoRequisicaoDTO(
        @NotNull @NotBlank(message = "A descrição é obrigatória")
        @Schema(description = "Descrição da especificação (ex.: Armazenamento HD)")
        String descricao,
        
        @NotNull @NotBlank(message = "O valor é obrigatório")
        @Schema(description = "Valor da especificação (ex.: 1 TB)")
        String valor
) {}
