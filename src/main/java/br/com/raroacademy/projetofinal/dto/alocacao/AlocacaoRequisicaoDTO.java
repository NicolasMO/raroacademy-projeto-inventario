package br.com.raroacademy.projetofinal.dto.alocacao;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Schema(description = "DTO de requisição de cadastro da alocação")
public record AlocacaoRequisicaoDTO(
        @NotNull (message = "Número de série não pode ser nulo")
        @NotBlank (message = "Número de série não pode estar em branco")
        @Schema(description = "Número de série do equipamento sendo alocado")
        String numeroSerie,

        @NotNull (message = "ID do colaborador não pode ser nulo")
        @Schema(description = "Identificador do colaborador que estará recebendo o equipamento")
        Long colaboradorId,

        @Schema(description = "Data na qual será enviada o equipamento")
        LocalDate dataEnvio,

        @Schema(description = "Data real na qual foi entregue o equipamento")
        LocalDate dataEntrega,

        @NotNull (message = "Data de entrega prevista não pode ser nula")
        @Schema(description = "Data prevista para ser entregue o equipamento")
        LocalDate dataEntregaPrevista,

        @Schema(description = "Data real na qual o equipamento foi devolvido à Raro")
        LocalDate dataDevolucao,

        @NotNull (message = "Data de devolução prevista não pode ser nula")
        @Schema(description = "Data prevista para ser devolvido o equipamento")
        LocalDate dataDevolucaoPrevista
) {}