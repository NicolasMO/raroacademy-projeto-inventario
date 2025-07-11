package br.com.raroacademy.projetofinal.service.movimentacao;

import br.com.raroacademy.projetofinal.dto.movimentacao.*;
import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;
import br.com.raroacademy.projetofinal.model.movimentacao.Movimentacao;
import br.com.raroacademy.projetofinal.repository.equipamento.EquipamentoRepository;
import br.com.raroacademy.projetofinal.repository.movimentacao.MovimentacaoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class MovimentacaoService {

    @Autowired
    private MovimentacaoRepository movimentacaoRepository;

    @Autowired
    private EquipamentoRepository equipamentoRepository;

//    @Autowired
//    private ColaboradorRepository colaboradorRepository;

    public void criar(MovimentacaoRequisicaoDTO dto) {

        if(!equipamentoRepository.existsById(dto.numeroSerie())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipamento não encontrado");
        }

//        if(!colaboradorRepository.existsBydId(dto.colaboradorId())) {
//            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Colaborador não encontrado");
//        }

        Equipamento equipamento = equipamentoRepository.getById(dto.numeroSerie());

//        Colaborador colaborador = colaboradorRepository.getById(dto.colaboradorId());

        Movimentacao movimentacao = new Movimentacao(
                equipamento,
//                dto.colaboradorId(),
                null,
                null,
                dto.dataEntregaPrevista(),
                null,
                dto.dataDevolucaoPrevista()
        );

        movimentacaoRepository.save(movimentacao);
    }

    public void atualizaDataEnvio(Long id, MovimentacaoAtualizarEnvioDTO dto) {
        Movimentacao movimentacao = movimentacaoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Movimentação não encontrada"));

        movimentacao.setDataEnvio(dto.dataEnvio());

        movimentacaoRepository.save(movimentacao);
    }

    public void atualizaDataEntrega(Long id, MovimentacaoAtualizarEntregaDTO dto) {
        Movimentacao movimentacao = movimentacaoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Movimentação não encontrada"));

        movimentacao.setDataEntrega(dto.dataEntrega());

        movimentacaoRepository.save(movimentacao);
    }

    public void atualizaDataDevolucao(Long id, MovimentacaoAtualizarDevolucaoDTO dto) {
        Movimentacao movimentacao = movimentacaoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Movimentação não encontrada"));

        movimentacao.setDataDevolucao(dto.dataDevolucao());

        movimentacaoRepository.save(movimentacao);
    }

    public Page<MovimentacaoRespostaDTO> listarTodas(Pageable paginacao) {
        return movimentacaoRepository.findAll(paginacao)
                .map(mov -> new MovimentacaoRespostaDTO(
                        mov.getId(),
                        mov.getEquipamento().getNumeroSerie(),
//                        mov.getColaborador().getId,
                        mov.getDataEnvio(),
                        mov.getDataEntrega(),
                        mov.getDataEntregaPrevista(),
                        mov.getDataDevolucao(),
                        mov.getDataDevolucaoPrevista()
                ));
    }

    public MovimentacaoRespostaDTO buscarPorId(Long id) {
        Movimentacao movimentacao = buscaMovimentacaoPorId(id);

        return new MovimentacaoRespostaDTO(
                movimentacao.getId(),
                movimentacao.getEquipamento().getNumeroSerie(),
                movimentacao.getDataEnvio(),
                movimentacao.getDataEntrega(),
                movimentacao.getDataEntregaPrevista(),
                movimentacao.getDataDevolucao(),
                movimentacao.getDataDevolucaoPrevista()
        );
    }

    public Movimentacao buscaMovimentacaoPorId(Long id) {
        return movimentacaoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Movimentação não encontrada"));
    }

    public void deletar(Long id) {
        if(!movimentacaoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Movimentação não encontrada");
        }
        movimentacaoRepository.deleteById(id);
    }
}
