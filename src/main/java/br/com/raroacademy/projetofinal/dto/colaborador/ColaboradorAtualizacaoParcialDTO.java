package br.com.raroacademy.projetofinal.dto.colaborador;

import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.br.CPF;

import java.sql.Date;

@Schema(description = "DTO de atualização dos dados de colaborador")
public record ColaboradorAtualizacaoParcialDTO(

        @Pattern(regexp = "^[A-Za-zÀ-ÿ\\s]+$", message = "O nome deve conter apenas letras e espaços.")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
        @Schema(description = "Nome do colaborador a ser alterado")
        String nome,
        @Email(message = "Formato de e-mail inválido.")
        @Email
        @Schema(description = "E-mail do colaborador a ser alterado")
        String email,
        @CPF(message = "CPF inválido. Insira o CPF valido e sem pontuação.")
        @CPF(message = "CPF inválido. Insira o CPF valido e sem pontuação,")
        @Schema(description = "CPF do colaborador a ser alterado")
        String cpf,
        @Pattern(regexp = "^[A-Za-zÀ-ÿ\\s]+$", message = "O cargo deve conter apenas letras e espaços.")
        @Schema(description = "Cargo do colaborador a ser alterado")
        String cargo,

        @Pattern(
                regexp = "\\(\\d{2}\\) (\\d{4}|\\d{5})-\\d{4}",
                message = "Formato do telefone inválido. Use (61) 9999-0000 ou (61) 99999-0000"
        )
        @Schema(description = "Telefone do colaborador a ser alterado")
        String telefone,
        @Schema(description = "Data de admissão do colaborador a ser alterada")
        Date data_admissao,
        @Schema(description = "Data de demissão do colaborador a ser alterada")
        Date data_demissao,
        @Schema(description = "Endereço do colaborador a ser alterado")
        EnderecoParcialDTO endereco
) {}