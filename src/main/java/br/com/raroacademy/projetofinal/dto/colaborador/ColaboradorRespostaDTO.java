package br.com.raroacademy.projetofinal.dto.colaborador;

import java.sql.Date;
import java.util.List;

public record ColaboradorRespostaDTO(
        Long id,
        String nome,
        String email,
        String cpf,
        String telefone,
        Date dataAdmissao,
        Date dataDemissao,
        EnderecoRespostaDTO enderecos

) {
}
