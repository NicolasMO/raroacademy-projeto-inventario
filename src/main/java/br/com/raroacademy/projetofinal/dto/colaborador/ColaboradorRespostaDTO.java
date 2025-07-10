package br.com.raroacademy.projetofinal.dto.colaborador;

import java.util.Date;
import java.util.List;

public record ColaboradorRespostaDTO(
        Long id,
        String nome,
        String email,
        String cpf,
        String telefone,
        Date dataAdmissao,
        Date dataDemissao,
        List<EnderecoRespostaDTO> enderecos

) {
}
