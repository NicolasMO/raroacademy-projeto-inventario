package br.com.raroacademy.projetofinal.service.colaborador;

import br.com.raroacademy.projetofinal.client.ViaCepClient;
import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorRespostaDTO;
import br.com.raroacademy.projetofinal.dto.colaborador.EnderecoRespostaDTO;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.model.colaborador.EnderecoColaborador;
import br.com.raroacademy.projetofinal.repository.colaborador.ColaboradorRepository;
import br.com.raroacademy.projetofinal.repository.colaborador.EnderecoColaboradorRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Component
public class ColaboradorService {

    @Autowired
    private ColaboradorRepository colaboradorRepository;

    @Autowired
    private EnderecoColaboradorRepository enderecoColaboradorRepository;

    @Autowired
    private ViaCepClient viaCepClient;

    @PersistenceContext
    private EntityManager entityManager;

    private String limparCep(String cep) {
        if (cep == null) return null;
        return cep.replaceAll("\\D", "");
    }


    @Transactional
    public void salvarColaborador(ColaboradorRequisicaoDTO reqDTO) {
        Colaborador colaborador = new Colaborador();
        colaborador.setNome(reqDTO.nome());
        colaborador.setEmail(reqDTO.email());
        colaborador.setCpf(reqDTO.cpf());
        colaborador.setCargo(reqDTO.cargo());
        colaborador.setTelefone(reqDTO.telefone());
        colaborador.setData_admissao(reqDTO.data_admissao());
        colaborador.setData_demissao(reqDTO.data_demissao());

        colaborador = colaboradorRepository.save(colaborador);

        String cepLimpo = limparCep(reqDTO.endereco().cep());
        String cep = reqDTO.endereco().cep();
        var enderecoViaCep = viaCepClient.getEndereco(cepLimpo);

        EnderecoColaborador endereco = new EnderecoColaborador();
        endereco.setColaborador(colaborador);
        endereco.setCep(cep);
        endereco.setUf(enderecoViaCep.uf());
        endereco.setEstado(enderecoViaCep.estado());
        endereco.setBairro(enderecoViaCep.bairro());
        endereco.setLogradouro(enderecoViaCep.logradouro());
        endereco.setTipoEndereco(reqDTO.endereco().tipo_endereco());
        endereco.setRegiao(enderecoViaCep.regiao());

        enderecoColaboradorRepository.save(endereco);
    }

    public  ColaboradorRespostaDTO buscarPorId(Long id){

        return entityManager.find(ColaboradorRespostaDTO.class, id);
    }

    @Transactional
    public List<Colaborador> buscarTodosColaboradores(){
        //   String jplq = """
        //           SELECT c FROM Colaborador c
        //           """;
        //   return entityManager.createQuery(jplq, ColaboradorRespostaDTO.class).getResultList();
        return colaboradorRepository.findAll();
    }

    @Transactional
    public void deletarPorId(Long id) {
        Colaborador colaborador = entityManager.find(Colaborador.class, id);

        if (colaborador == null) {
            throw new EntityNotFoundException("Colaborador com ID " + id + " não encontrado.");
        }

        entityManager.remove(colaborador);
    }

    @Transactional
    public void atualizarPorId(Long id, ColaboradorRequisicaoDTO reqDTO) {
        Colaborador colaborador = colaboradorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Colaborador com ID " + id + " não encontrado."));

        colaborador.setNome(reqDTO.nome());
        colaborador.setEmail(reqDTO.email());
        colaborador.setCpf(reqDTO.cpf());
        colaborador.setCargo(reqDTO.cargo());
        colaborador.setTelefone(reqDTO.telefone());
        colaborador.setData_admissao(reqDTO.data_admissao());
        colaborador.setData_demissao(reqDTO.data_demissao());

        colaboradorRepository.save(colaborador);
    }

    @Transactional
    public void atualizarParcial(Long id, ColaboradorRequisicaoDTO dto) {
        Colaborador colaborador = colaboradorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Colaborador com ID " + id + " não encontrado."));

        if (dto.nome() != null && !dto.nome().isBlank()) {
            colaborador.setNome(dto.nome());
        }
        if (dto.email() != null && !dto.email().isBlank()) {
            colaborador.setEmail(dto.email());
        }
        if (dto.cargo() != null && !dto.cargo().isBlank()) {
            colaborador.setCargo(dto.cargo());
        }
        if (dto.cpf() != null && !dto.cpf().isBlank()) {
            colaborador.setCpf(dto.cpf());
        }
        if (dto.telefone() != null && !dto.telefone().isBlank()) {
            colaborador.setTelefone(dto.telefone());
        }
        if (dto.data_admissao() != null) {
            colaborador.setData_admissao(dto.data_admissao());
        }
        if (dto.data_demissao() != null) {
            colaborador.setData_demissao(dto.data_demissao());
        }

        colaboradorRepository.save(colaborador);
    }


}
