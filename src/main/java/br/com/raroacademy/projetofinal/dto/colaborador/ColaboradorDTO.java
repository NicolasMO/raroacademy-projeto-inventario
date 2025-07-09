package br.com.raroacademy.projetofinal.dto.colaborador;

import jakarta.validation.constraints.NotNull;

import java.util.Date;
import java.util.List;

public record ColaboradorDTO(

        Long id,

        String nome,

        String email,

        String cpf,

        String telefone,

        List<EnderecoDTO> endereco,

        Date data_admissao,

        Date data_demissao


) {
}
