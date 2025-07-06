package br.com.raroacademy.projetofinal.dto.equipamento;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CadastroTipoEquipamentoDTO(
        @NotBlank String nome,
        @NotBlank @Min(value = 0, message = "O tempo de configuração deve ser 0 ou maior.") Integer tempoConfiguracao
) {}
