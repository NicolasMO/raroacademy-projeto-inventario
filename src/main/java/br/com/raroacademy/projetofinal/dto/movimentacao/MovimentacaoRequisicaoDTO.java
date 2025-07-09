package br.com.raroacademy.projetofinal.dto.movimentacao;

import br.com.raroacademy.projetofinal.config.desserializador.DesserializadorLong;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record MovimentacaoRequisicaoDTO(
        @NotNull @NotBlank
        @JsonDeserialize(using = DesserializadorLong.class)
        String numeroSerie,

        @NotNull @NotBlank
        @JsonDeserialize(using = DesserializadorLong.class)
        Long colaboradorId,

//        @NotNull
//        LocalDate dataEnvio,

//        LocalDate dataEntrega,

        @NotNull
        LocalDate dataEntregaPrevista,

//        LocalDate dataDevolucao,

        @NotNull
        LocalDate dataDevolucaoPrevista
) {}