package br.com.raroacademy.projetofinal.dto.entrega;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EntregaConfirmarEquipamentoDTO(
		@NotNull
	    Long idEquipamento,
	    
	    @NotNull
	    @NotBlank
	    String numeroSerie
) {}