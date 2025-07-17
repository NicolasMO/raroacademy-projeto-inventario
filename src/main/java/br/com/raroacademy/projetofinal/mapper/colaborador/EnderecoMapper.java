package br.com.raroacademy.projetofinal.mapper.colaborador;

import br.com.raroacademy.projetofinal.dto.colaborador.EnderecoParcialDTO;
import br.com.raroacademy.projetofinal.dto.colaborador.EnderecoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.colaborador.EnderecoRespostaDTO;
import br.com.raroacademy.projetofinal.model.colaborador.EnderecoColaborador;
import org.springframework.stereotype.Component;

@Component
public class EnderecoMapper {

    // 🔹 Criação completa
    public EnderecoColaborador toEntity(EnderecoRequisicaoDTO viaCepDTO, EnderecoRequisicaoDTO dto, String cepLimpo) {
        EnderecoColaborador endereco = new EnderecoColaborador();
        endereco.setCep(cepLimpo);
        endereco.setUf(viaCepDTO.uf());
        endereco.setEstado(viaCepDTO.estado());
        endereco.setBairro(viaCepDTO.bairro());
        endereco.setLogradouro(viaCepDTO.logradouro());
        endereco.setTipoEndereco(dto.tipo_endereco());
        endereco.setRegiao(viaCepDTO.regiao());
        return endereco;
    }

    // 🔹 Conversão para DTO de resposta
    public EnderecoRespostaDTO toRespostaDTO(EnderecoColaborador entity) {
        return new EnderecoRespostaDTO(
                entity.getLogradouro(),
                entity.getBairro(),
                entity.getUf(),
                entity.getEstado(),
                entity.getCep(),
                entity.getRegiao()
        );
    }

    // 🔹 Atualização completa (em atualizações PUT)
    public void atualizar(EnderecoColaborador endereco, EnderecoRequisicaoDTO viaCepDTO, EnderecoRequisicaoDTO dto, String cepLimpo) {
        endereco.setCep(cepLimpo);
        endereco.setUf(viaCepDTO.uf());
        endereco.setEstado(viaCepDTO.estado());
        endereco.setBairro(viaCepDTO.bairro());
        endereco.setLogradouro(viaCepDTO.logradouro());
        endereco.setTipoEndereco(dto.tipo_endereco());
        endereco.setRegiao(viaCepDTO.regiao());
    }

    // 🔹 Atualização parcial (PATCH)
    public void atualizarParcial(EnderecoColaborador endereco, EnderecoRequisicaoDTO viaCepDTO, EnderecoParcialDTO dto, String cepLimpo) {
        if (dto.cep() != null) endereco.setCep(cepLimpo);
        if (dto.tipo_endereco() != null) endereco.setTipoEndereco(dto.tipo_endereco());

        endereco.setUf(viaCepDTO.uf());
        endereco.setEstado(viaCepDTO.estado());
        endereco.setBairro(viaCepDTO.bairro());
        endereco.setLogradouro(viaCepDTO.logradouro());
        endereco.setRegiao(viaCepDTO.regiao());
    }
}