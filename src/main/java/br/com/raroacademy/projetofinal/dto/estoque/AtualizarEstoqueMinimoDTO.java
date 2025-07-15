package br.com.raroacademy.projetofinal.dto.estoque;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "DTO para atualizar o estoque mínimo de um equipamento")
public record AtualizarEstoqueMinimoDTO(
		@NotNull
		@Schema(description = "Estoque mínimo a ser atualizar do equipamento")
		Integer estoqueMinimo
) {}

