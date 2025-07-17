package br.com.raroacademy.projetofinal.mapper.colaborador;

import br.com.raroacademy.projetofinal.dto.colaborador.EnderecoRequisicaoDTO;
import br.com.raroacademy.projetofinal.model.colaborador.EnderecoColaborador;
import org.springframework.stereotype.Component;

@Component
public class EnderecoMapper {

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
}