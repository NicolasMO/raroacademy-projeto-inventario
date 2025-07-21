package br.com.raroacademy.projetofinal.dto.usuario;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "DTO para requisição para o caso de usuário esquecer senha")
public record EsqueciSenhaRequisicaoDTO(
        @NotBlank(message = "O campo 'email' é obrigatório.")
        @Email(message = "Formato de e-mail inválido.")
        @Schema(description = "E-mail do usuário para enviar o token e continuar o processo de geração de nova senha")
        String email
) {}
