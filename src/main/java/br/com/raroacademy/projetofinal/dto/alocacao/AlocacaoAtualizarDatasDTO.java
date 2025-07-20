package br.com.raroacademy.projetofinal.dto.alocacao;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Schema(description = "DTO de atualização das datas de envio, entrega e devolução")
public record AlocacaoAtualizarDatasDTO(
        @NotNull (message = "Campo de data não pode ser nulo")
        @Schema(description = "Data a ser alterada, diferenciada pela url da requisição")
        LocalDate data
) {}
