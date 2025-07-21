package br.com.raroacademy.projetofinal.dto.equipamento.equipamento;

import java.util.List;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import br.com.raroacademy.projetofinal.config.desserializador.DesserializadorListaLong;
import br.com.raroacademy.projetofinal.config.desserializador.DesserializadorLong;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "DTO para alterar os dados do equipamento")
public record EquipamentoAtualizarDTO(
		@NotNull(message = "O modelo é obrigatório.")
		@NotBlank(message = "A modelo não pode ser vazio.")
        @Schema(description = "Modelo do equipamento a ser alterado")
        String modelo,
        
        @NotNull(message = "A marca é obrigatória.")
        @NotBlank(message = "A marca não pode ser vazia.")
        @Schema(description = "Marca do equipamento a ser alterado")
        String marca,

        @JsonDeserialize(using = DesserializadorLong.class)
		@NotNull(message = "O ID do tipo de equipamento é obrigatório.")
        @Schema(description = "Tipo do equipamento a ser alterado")
        Long tipoEquipamentoId,

        @NotNull
        STATUS_EQUIPAMENTO statusEquipamento,

        @JsonDeserialize(using = DesserializadorListaLong.class)
		@NotNull(message = "A lista de especificações é obrigatória.")
        @Schema(description = "Especificações do equipamento a ser alterado")
        List<Long> especificacoesIds
) {}
