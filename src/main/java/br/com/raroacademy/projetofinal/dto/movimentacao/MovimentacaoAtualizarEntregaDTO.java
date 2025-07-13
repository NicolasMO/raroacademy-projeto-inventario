package br.com.raroacademy.projetofinal.dto.movimentacao;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record MovimentacaoAtualizarEntregaDTO(
        @NotNull
        LocalDate dataEntrega
) {}
