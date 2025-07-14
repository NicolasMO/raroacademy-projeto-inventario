package br.com.raroacademy.projetofinal.dto.movimentacao;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "DTO de resposta ao cadastro da alocação")
public record MovimentacaoRespostaDTO(
        @Schema(description = "Identificador da alocação cadastrada")
        Long id,
        @Schema(description = "Número de série do equipamento da alocação cadastrada")
        String equipamentoId,
        @Schema(description = "Identificador do colaborador da alocação cadastrada")
        Long colaboradorId,
        @Schema(description = "Data de envio do equipamento da alocação cadastrada")
        LocalDate dataEnvio,
        @Schema(description = "Data de entrega do equipamento da alocação cadastrada")
        LocalDate dataEntrega,
        @Schema(description = "Data prevista da entrega do equipamento da alocação cadastrada")
        LocalDate dataEntregaPrevista,
        @Schema(description = "Data de devolução do equipamento da alocação cadastrada")
        LocalDate dataDevolucao,
        @Schema(description = "Data prevista de devolução do equipamento da alocação cadastrada")
        LocalDate dataDevolucaoPrevista
) {}
