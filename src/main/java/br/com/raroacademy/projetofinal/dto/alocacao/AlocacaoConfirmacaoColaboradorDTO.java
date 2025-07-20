package br.com.raroacademy.projetofinal.dto.alocacao;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record AlocacaoConfirmacaoColaboradorDTO(
        @NotNull
        LocalDate dataDevolucaoPrevista,

        LocalDate dataDevolucao
) {}
