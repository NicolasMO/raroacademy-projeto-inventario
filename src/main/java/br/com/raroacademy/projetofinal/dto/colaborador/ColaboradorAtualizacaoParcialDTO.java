package br.com.raroacademy.projetofinal.dto.colaborador;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.br.CPF;

import java.sql.Date;

public record ColaboradorAtualizacaoParcialDTO(

        String nome,
        @Email
        String email,
        @CPF
        String cpf,
        String cargo,

        @Pattern(
                regexp = "\\(\\d{2}\\) (\\d{4}|\\d{5})-\\d{4}",
                message = "Formato do telefone inválido. Use (61) 9999-0000 ou (61) 99999-0000"
        )
        String telefone,
        Date data_admissao,
        Date data_demissao,
        EnderecoParcialDTO endereco
) {}