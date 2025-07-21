package br.com.raroacademy.projetofinal.dto.colaborador;

import io.swagger.v3.oas.annotations.media.Schema;

import java.sql.Date;

@Schema(description = "DTO da resposta ao cadastrar os dados de colaborador")
public record ColaboradorRespostaDTO(
        @Schema(description = "ID de cadastro do colaborador")
        Long id,
        @Schema(description = "Nome do colaborador cadastrado")
        String nome,
        @Schema(description = "E-mail do colaborador cadastrado")
        String email,
        @Schema(description = "CPF do colaborador cadastrado")
        String cpf,
        @Schema(description = "Cargo do colaborador cadastrado")
        String cargo,
        @Schema(description = "Telefone do colaborador cadastrado")
        String telefone,
        @Schema(description = "Data de admissão do colaborador cadastrado")
        Date data_admissao,
        @Schema(description = "Data de demissão do colaborador cadastrado")
        Date data_demissao,
        @Schema(description = "Endereço do colaborador cadastrado")
        EnderecoRespostaDTO enderecos

) {
}
