package br.com.raroacademy.projetofinal.mapper.colaborador;

import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorRequisicaoDTO;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.model.colaborador.EnderecoColaborador;
import org.springframework.stereotype.Component;

@Component
public class ColaboradorMapper {

    public Colaborador toEntity(ColaboradorRequisicaoDTO  dto, EnderecoColaborador endereco) {
        Colaborador colaborador = new Colaborador();
        colaborador.setNome(dto.nome());
        colaborador.setEmail(dto.email());
        colaborador.setCpf(dto.cpf());
        colaborador.setCargo(dto.cargo());
        colaborador.setTelefone(dto.telefone());
        colaborador.setData_admissao(dto.data_admissao());
        colaborador.setData_demissao(dto.data_demissao());
        colaborador.setStatusAtivo(true);
        colaborador.setEndereco(endereco);

        endereco.setColaborador(colaborador);

        return colaborador;
    }
}