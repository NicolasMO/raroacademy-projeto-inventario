package br.com.raroacademy.projetofinal.dto.usuario;

import br.com.raroacademy.projetofinal.validation.usuario.SenhaForte;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "DTO para geração de senha nova")
public record RedefinirSenhaDTO(
        @NotBlank(message = "O token é obrigatório.")
        @Schema(description = "Token do usuário gerado no login")
        String token,

        @SenhaForte
        @Schema(description = "Nova senha para alterar")
        String novaSenha
) {}
