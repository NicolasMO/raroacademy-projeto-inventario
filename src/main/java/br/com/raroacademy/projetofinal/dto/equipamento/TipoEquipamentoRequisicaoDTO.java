package br.com.raroacademy.projetofinal.dto.equipamento;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TipoEquipamentoRequisicaoDTO(
		@NotNull @NotBlank
        String nome,
        
        @NotNull
        @Min(value = 0, message = "O tempo de configuração deve ser 0 ou maior.") 
        Integer tempoConfiguracao,
        
        Integer estoqueMinimo
) {}
