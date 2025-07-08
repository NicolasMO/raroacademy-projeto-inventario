package br.com.raroacademy.projetofinal.dto.equipamento;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EquipamentoAtualizarDTO(
		@NotNull @NotBlank
        String modelo,
        
        @NotNull @NotBlank
        String marca,
 
        @NotNull
        Long tipoEquipamentoId,
 
        @NotNull
        List<Long> especificacoesIds
) {}
