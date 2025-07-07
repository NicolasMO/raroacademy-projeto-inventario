package br.com.raroacademy.projetofinal.dto.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EsqueciSenhaRequisicaoDTO(
        @NotBlank @Email String email
) {}
