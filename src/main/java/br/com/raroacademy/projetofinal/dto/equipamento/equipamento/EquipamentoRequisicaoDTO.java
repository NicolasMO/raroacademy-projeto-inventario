package br.com.raroacademy.projetofinal.dto.equipamento.equipamento;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import br.com.raroacademy.projetofinal.config.desserializador.DesserializadorListaLong;
import br.com.raroacademy.projetofinal.config.desserializador.DesserializadorLong;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "DTO para cadastrar os dados do equipamento")
public record EquipamentoRequisicaoDTO(
		@NotNull @NotBlank
        @Schema(description = "Número de série do equipamento a ser cadastrado")
        String numeroSerie,
        
        @NotNull @NotBlank
        @Schema(description = "Modelo do equipamento a ser cadastrado")
        String modelo,
        
        @NotNull @NotBlank
        @Schema(description = "Marca do equipamento a ser cadastrado")
        String marca,
        
        @NotNull
        @Schema(description = "Data de aquisição do equipamento a ser cadastrado")
        LocalDate dataAquisicao,
        
        @NotNull
        @Schema(description = "Status do equipamento a ser cadastrado")
        STATUS_EQUIPAMENTO statusEquipamento,

        @NotNull
        @JsonDeserialize(using = DesserializadorLong.class)
        @Schema(description = "Tipo do equipamento a ser cadastrado")
        Long tipoEquipamentoId,
        
        @NotNull
        @JsonDeserialize(using = DesserializadorListaLong.class)
        @Schema(description = "Especificações do equipamento a ser cadastrado")
        List<Long> especificacoesIds
) {}
