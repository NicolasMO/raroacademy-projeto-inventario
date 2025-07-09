package br.com.raroacademy.projetofinal.dto.movimentacao;

import java.time.LocalDate;

public record MovimentacaoRespostaDTO(
        Long id,
        String equipamentoId,
//        Long colaboradorId,
        LocalDate dataEnvio,
        LocalDate dataEntrega,
        LocalDate dataEntregaPrevista,
        LocalDate dataDevolucao,
        LocalDate dataDevolucaoPrevista
) {}
