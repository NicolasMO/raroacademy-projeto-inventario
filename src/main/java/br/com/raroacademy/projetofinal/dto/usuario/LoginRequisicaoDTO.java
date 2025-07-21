package br.com.raroacademy.projetofinal.dto.usuario;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "DTO para requisitar login no sistema")
public record LoginRequisicaoDTO(
        @NotBlank(message = "O campo 'email' é obrigatório.")
        @Email(message = "Formato de e-mail inválido.")
        @Schema(description = "E-mail do usuário cadastrado no sistema para login")
        String email,

        @NotBlank(message = "O campo 'senha' é obrigatório.")
        @Schema(description = "Senha do usuário para login")
        String senha
) {}
