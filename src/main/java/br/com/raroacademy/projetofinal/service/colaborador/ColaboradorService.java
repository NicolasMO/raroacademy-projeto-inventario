package br.com.raroacademy.projetofinal.service.colaborador;

import br.com.raroacademy.projetofinal.client.ViaCepClient;
import br.com.raroacademy.projetofinal.dto.colaborador.*;
import br.com.raroacademy.projetofinal.exception.colaborador.CpfDuplicadoException;
import br.com.raroacademy.projetofinal.exception.colaborador.EmailDuplicadoException;
import br.com.raroacademy.projetofinal.mapper.colaborador.ColaboradorMapper;
import br.com.raroacademy.projetofinal.mapper.colaborador.EnderecoMapper;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.model.colaborador.EnderecoColaborador;
import br.com.raroacademy.projetofinal.repository.colaborador.ColaboradorRepository;
import br.com.raroacademy.projetofinal.repository.colaborador.EnderecoColaboradorRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class ColaboradorService {

    @Autowired
    private ColaboradorRepository colaboradorRepository;

    @Autowired
    private EnderecoColaboradorRepository enderecoColaboradorRepository;

    @Autowired
    private ViaCepClient viaCepClient;

    @Autowired
    private ColaboradorMapper colaboradorMapper;

    @Autowired
    private EnderecoMapper enderecoMapper;

    @PersistenceContext
    private EntityManager entityManager;

    private String validarECepLimpo(String cep) {
        if (cep == null || cep.isBlank()) throw new IllegalArgumentException("CEP é obrigatório.");
        String cepLimpo = cep.replaceAll("\\D", "");
        if (cepLimpo.length() != 8) throw new IllegalArgumentException("CEP inválido. Deve conter 8 dígitos.");
        return cepLimpo;
    }

    private void validarEnderecoViaCep(EnderecoRequisicaoDTO endereco) {
        if (endereco == null || endereco.logradouro() == null || endereco.uf() == null || endereco.estado() == null)
            throw new IllegalArgumentException("CEP não encontrado ou inválido na API ViaCep.");
    }

    @Transactional
    public void salvarColaborador(ColaboradorRequisicaoDTO reqDTO) {
        if (colaboradorRepository.existsByCpf(reqDTO.cpf())) {
            throw new CpfDuplicadoException(reqDTO.cpf());
        }

        if (colaboradorRepository.existsByEmail(reqDTO.email())) {
            throw new EmailDuplicadoException(reqDTO.email());
        }

        String cepLimpo = validarECepLimpo(reqDTO.endereco().cep());
        EnderecoRequisicaoDTO viaCepDTO = viaCepClient.getEndereco(cepLimpo);
        validarEnderecoViaCep(viaCepDTO);

        EnderecoColaborador endereco = enderecoMapper.toEntity(viaCepDTO, reqDTO.endereco(), cepLimpo);
        Colaborador colaborador = colaboradorMapper.toEntity(reqDTO, endereco);

        colaboradorRepository.save(colaborador);
    }

    @Transactional
    public void atualizarPorId(Long id, ColaboradorRequisicaoDTO dto) {
        Colaborador colaborador = colaboradorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Colaborador com ID " + id + " não encontrado."));


        String cepLimpo = validarECepLimpo(dto.endereco().cep());
        EnderecoRequisicaoDTO viaCepDTO = viaCepClient.getEndereco(cepLimpo);
        validarEnderecoViaCep(viaCepDTO);

        if (colaboradorRepository.cpfDuplicadoParaOutro(id, dto.cpf())) {
            throw new CpfDuplicadoException(dto.cpf());
        }

        if (colaboradorRepository.emailDuplicadoParaOutro(id, dto.email())) {
            throw new EmailDuplicadoException(dto.email());
        }

        EnderecoColaborador endereco = colaborador.getEndereco();
        if (endereco == null) {
            endereco = new EnderecoColaborador();
            endereco.setColaborador(colaborador);
        }

        enderecoMapper.atualizar(endereco, viaCepDTO, dto.endereco(), cepLimpo);
        colaboradorMapper.atualizarEntidade(colaborador, dto);
        colaborador.setEndereco(endereco);

        colaboradorRepository.save(colaborador);
    }

    @Transactional
    public void atualizarParcial(Long id, ColaboradorAtualizacaoParcialDTO dto) {
        Colaborador colaborador = colaboradorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Colaborador com ID " + id + " não encontrado."));

        if (colaboradorRepository.cpfDuplicadoParaOutro(id, dto.cpf())) {
            throw new CpfDuplicadoException(dto.cpf());
        }

        if (colaboradorRepository.emailDuplicadoParaOutro(id, dto.email())) {
            throw new EmailDuplicadoException(dto.email());
        }

        colaboradorMapper.atualizarParcial(colaborador, dto);

        if (dto.endereco() != null && dto.endereco().cep() != null) {
            String cepLimpo = validarECepLimpo(dto.endereco().cep());
            EnderecoRequisicaoDTO viaCepDTO = viaCepClient.getEndereco(cepLimpo);
            validarEnderecoViaCep(viaCepDTO);

            EnderecoColaborador endereco = colaborador.getEndereco();
            if (endereco == null) {
                endereco = new EnderecoColaborador();
                endereco.setColaborador(colaborador);
            }

            enderecoMapper.atualizarParcial(endereco, viaCepDTO, dto.endereco(), cepLimpo);
            colaborador.setEndereco(endereco);
        }

        colaboradorRepository.save(colaborador);
    }

    @Transactional(readOnly = true)
    public ColaboradorRespostaDTO buscarPorId(Long id) {
        Colaborador colaborador = colaboradorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Colaborador com ID " + id + " não encontrado."));
        return colaboradorMapper.toRespostaDTO(colaborador);
    }

    @Transactional(readOnly = true)
    public Page<ColaboradorRespostaDTO> buscarTodosColaboradoresPaginados(Pageable pageable) {
        return colaboradorRepository.findByStatusAtivoTrue(pageable)
                .map(colaboradorMapper::toRespostaDTO);
    }

    @Transactional(readOnly = true)
    public Page<ColaboradorRespostaDTO> buscarColaboradoresInativos(Pageable pageable) {
        return colaboradorRepository.findByStatusAtivoFalse(pageable)
                .map(colaboradorMapper::toRespostaDTO);
    }

    @Transactional
    public void deletarPorId(Long id) {
        Colaborador colaborador = entityManager.find(Colaborador.class, id);
        if (colaborador == null) throw new EntityNotFoundException("Colaborador com ID " + id + " não encontrado.");
        entityManager.remove(colaborador);
    }

    @Transactional
    public void desativarColaborador(Long id) {
        Colaborador colaborador = colaboradorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Colaborador com ID " + id + " não encontrado."));
        colaborador.setStatusAtivo(false);
        colaboradorRepository.save(colaborador);
    }

    @Transactional
    public void ativarColaborador(Long id) {
        Colaborador colaborador = colaboradorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Colaborador com ID " + id + " não encontrado."));
        colaborador.setStatusAtivo(true);
        colaboradorRepository.save(colaborador);
    }

    @Transactional(readOnly = true)
    public Page<ColaboradorRespostaDTO> buscarNovasContratacoesPaginadas(Pageable pageable) {
        LocalDate hoje = LocalDate.now();
        return colaboradorRepository.findByDataAdmissaoGreaterThanEqual(hoje, pageable)
                .map(colaboradorMapper::toRespostaDTO);
    }
}