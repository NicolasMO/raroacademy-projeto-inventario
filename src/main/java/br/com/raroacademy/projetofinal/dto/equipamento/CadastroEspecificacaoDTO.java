package br.com.raroacademy.projetofinal.dto.equipamento;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CadastroEspecificacaoDTO(
        @NotBlank @NotNull String descricao,
        @NotBlank @NotNull String valor
) {}
