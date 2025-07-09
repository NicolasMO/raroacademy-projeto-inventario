package br.com.raroacademy.projetofinal.dto.movimentacao;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record MovimentacaoAtualizarEnvioDTO(
        @NotNull
        Long id,

        @NotNull
        LocalDate dataEnvio
) {}
