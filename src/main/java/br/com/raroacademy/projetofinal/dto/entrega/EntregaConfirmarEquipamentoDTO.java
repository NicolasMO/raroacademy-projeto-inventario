package br.com.raroacademy.projetofinal.dto.entrega;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EntregaConfirmarEquipamentoDTO(
		@NotNull
		@NotBlank
	    Long idEquipamentoEntrega,
	    
	    @NotNull
	    @NotBlank
	    String numeroSerie
) {}