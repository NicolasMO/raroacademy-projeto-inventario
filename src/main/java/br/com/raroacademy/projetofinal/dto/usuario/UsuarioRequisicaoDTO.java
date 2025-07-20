package br.com.raroacademy.projetofinal.dto.usuario;

import br.com.raroacademy.projetofinal.validation.usuario.SenhaForte;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "DTO da requisição de cadastro de usuário")
public record UsuarioRequisicaoDTO(
        @NotBlank(message = "Nome não pode ficar em branco") String nome,
        @Email(message = "Formato de e-mail inválido")
        @NotBlank(message = "E-mail não pode ficar em branco")
        @Schema(description = "E-mail a ser cadastrado para o usuário entrar no sistema")
        String email,

        @SenhaForte
        @Schema(description = "Senha a ser cadastrada para o usuário entrar no sistema")
        String senha

) {}