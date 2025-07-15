package br.com.raroacademy.projetofinal.service.movimentacao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import br.com.raroacademy.projetofinal.dto.equipamento.EquipamentoAtualizarDTO;
import br.com.raroacademy.projetofinal.dto.movimentacao.MovimentacaoAtualizarDevolucaoDTO;
import br.com.raroacademy.projetofinal.dto.movimentacao.MovimentacaoAtualizarEntregaDTO;
import br.com.raroacademy.projetofinal.dto.movimentacao.MovimentacaoAtualizarEnvioDTO;
import br.com.raroacademy.projetofinal.dto.movimentacao.MovimentacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.movimentacao.MovimentacaoRespostaDTO;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;
import br.com.raroacademy.projetofinal.model.equipamento.Especificacao;
import br.com.raroacademy.projetofinal.model.movimentacao.AlocacaoEquipamento;
import br.com.raroacademy.projetofinal.model.movimentacao.Movimentacao;
import br.com.raroacademy.projetofinal.repository.colaborador.ColaboradorRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.EquipamentoRepository;
import br.com.raroacademy.projetofinal.repository.movimentacao.AlocacaoEquipamentoRepository;
import br.com.raroacademy.projetofinal.repository.movimentacao.MovimentacaoRepository;
import br.com.raroacademy.projetofinal.service.equipamento.EquipamentoService;

@Service
public class MovimentacaoService {

    @Autowired
    private MovimentacaoRepository movimentacaoRepository;

    @Autowired
    private EquipamentoRepository equipamentoRepository;
    
    @Autowired
    private AlocacaoEquipamentoRepository alocacaoEquipamentoRepository;

    @Autowired
    private ColaboradorRepository colaboradorRepository;

    @Autowired
    private EquipamentoService equipamentoService;

    public void criar(MovimentacaoRequisicaoDTO dto) {

        if(!equipamentoRepository.existsById(dto.numeroSerie())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipamento não encontrado");
        }

        if(!colaboradorRepository.existsById(dto.colaboradorId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Colaborador não encontrado");
        }

        Equipamento equipamento = equipamentoRepository.findById(dto.numeroSerie())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipamento não encontrado"));

        Colaborador colaborador = colaboradorRepository.findById(dto.colaboradorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Colaborador não encontrado"));

        EquipamentoAtualizarDTO atualizarDTO = new EquipamentoAtualizarDTO(
                equipamento.getModelo(),
                equipamento.getMarca(),
                equipamento.getTipoEquipamento().getId(),
                equipamento.getEspecificacoes().stream().map(Especificacao::getId).toList()
        );

        equipamentoService.atualizar(equipamento.getNumeroSerie(), atualizarDTO, STATUS_EQUIPAMENTO.ALOCADO);

        Movimentacao movimentacao = new Movimentacao(
                equipamento,
                colaborador,
                dto.dataEnvio(),
                null,
                dto.dataEntregaPrevista(),
                null,
                dto.dataDevolucaoPrevista()
        );

        movimentacaoRepository.save(movimentacao);
        
        AlocacaoEquipamento alocacao = new AlocacaoEquipamento();
        alocacao.setEquipamento(equipamento);
        alocacao.setColaborador(colaborador);
        alocacao.setDataEntregaPrevista(dto.dataEntregaPrevista());
        alocacao.setDataDevolucaoPrevista(dto.dataDevolucaoPrevista());
        alocacao.setDevolvido(false);
        alocacao.setStatusEquipamento(STATUS_EQUIPAMENTO.ALOCADO);
        alocacao.setObservacao("Registro gerado a partir da movimentação");

        alocacaoEquipamentoRepository.save(alocacao);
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
                        mov.getColaborador().getId(),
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
                movimentacao.getColaborador().getId(),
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
