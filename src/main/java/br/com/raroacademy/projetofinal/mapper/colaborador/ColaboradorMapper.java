package br.com.raroacademy.projetofinal.mapper.colaborador;

import br.com.raroacademy.projetofinal.dto.colaborador.*;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.model.colaborador.EnderecoColaborador;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ColaboradorMapper {

    @Autowired
    private EnderecoMapper enderecoMapper;

    // 🔹 Criação de entidade
    public Colaborador toEntity(ColaboradorRequisicaoDTO dto, EnderecoColaborador endereco) {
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

    // 🔹 Conversão para resposta
    public ColaboradorRespostaDTO toRespostaDTO(Colaborador entity) {
        EnderecoRespostaDTO enderecoDTO = null;
        if (entity.getEndereco() != null) {
            enderecoDTO = enderecoMapper.toRespostaDTO(entity.getEndereco());
        }

        return new ColaboradorRespostaDTO(
                entity.getId(),
                entity.getNome(),
                entity.getEmail(),
                entity.getCpf(),
                entity.getCargo(),
                entity.getTelefone(),
                entity.getData_admissao(),
                entity.getData_demissao(),
                enderecoDTO
        );
    }

    // 🔹 Atualização total (PUT)
    public void atualizarEntidade(Colaborador colaborador, ColaboradorRequisicaoDTO dto) {
        colaborador.setNome(dto.nome());
        colaborador.setEmail(dto.email());
        colaborador.setCpf(dto.cpf());
        colaborador.setCargo(dto.cargo());
        colaborador.setTelefone(dto.telefone());
        colaborador.setData_admissao(dto.data_admissao());
        colaborador.setData_demissao(dto.data_demissao());
    }

    // 🔹 Atualização parcial (PATCH)
    public void atualizarParcial(Colaborador colaborador, ColaboradorAtualizacaoParcialDTO dto) {
        if (dto.nome() != null && !dto.nome().isBlank()) colaborador.setNome(dto.nome());
        if (dto.email() != null && !dto.email().isBlank()) colaborador.setEmail(dto.email());
        if (dto.cpf() != null && !dto.cpf().isBlank()) colaborador.setCpf(dto.cpf());
        if (dto.cargo() != null && !dto.cargo().isBlank()) colaborador.setCargo(dto.cargo());
        if (dto.telefone() != null && !dto.telefone().isBlank()) colaborador.setTelefone(dto.telefone());
        if (dto.data_admissao() != null) colaborador.setData_admissao(dto.data_admissao());
        if (dto.data_demissao() != null) colaborador.setData_demissao(dto.data_demissao());
    }
}