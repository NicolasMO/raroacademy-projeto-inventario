package br.com.raroacademy.projetofinal.dto.alocacao;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Schema(description = "DTO para confirmar devolução do colaborador")
public record AlocacaoConfirmacaoColaboradorDTO(
        @NotNull (message = "Data de devolulçao prevista não pode ser nulo")
        @Schema(description = "Data prevista para a devolução")
        LocalDate dataDevolucaoPrevista,

        @Schema(description = "Data que a devolução foi feita")
        LocalDate dataDevolucao
) {}
