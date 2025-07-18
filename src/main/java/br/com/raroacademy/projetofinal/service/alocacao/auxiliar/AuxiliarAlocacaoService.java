package br.com.raroacademy.projetofinal.service.alocacao.auxiliar;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.function.BiConsumer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoRespostaDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoAtualizarDTO;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import br.com.raroacademy.projetofinal.exception.equipamento.equipamento.EquipamentoNaoEncontradoException;
import br.com.raroacademy.projetofinal.exception.equipamento.equipamento.NumeroSerieDuplicadoException;
import br.com.raroacademy.projetofinal.mapper.alocacao.MapeadorDeAlocacoes;
import br.com.raroacademy.projetofinal.model.alocacao.Alocacao;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;
import br.com.raroacademy.projetofinal.repository.alocacao.AlocacaoRepository;
import br.com.raroacademy.projetofinal.repository.colaborador.ColaboradorRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.EquipamentoRepository;
import br.com.raroacademy.projetofinal.service.equipamento.EquipamentoService;
import br.com.raroacademy.projetofinal.service.parametro.ParametroService;

@Component
public class AuxiliarAlocacaoService {

    @Autowired
    private AlocacaoRepository alocacaoRepository;
    
	@Autowired
    private EquipamentoRepository equipamentoRepository;

    @Autowired
    private ColaboradorRepository colaboradorRepository;
    
    @Autowired
    private EquipamentoService equipamentoService;
    
    @Autowired
    private ParametroService parametroService;

    public Page<AlocacaoRespostaDTO> listarTodos(Pageable paginacao) {
    	Page<Alocacao> alocacoes = alocacaoRepository.findAll(paginacao);

        if (alocacoes.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Alocação não encontrada");
        }

        return alocacoes.map(MapeadorDeAlocacoes::paraAlocacaoRespostaDTO);	
	}
        
    public Alocacao salvarAlocacao(Alocacao alocacao) {
        return alocacaoRepository.save(alocacao);
    }
    
    public void processarAlocacaoComAtualizacoes(Alocacao alocacao, Equipamento equipamento) {
        EquipamentoAtualizarDTO atualizarDTO = MapeadorDeAlocacoes.paraEquipamentoAtualizarDTO(equipamento);
        equipamentoService.atualizarEquipamento(equipamento.getNumeroSerie(), atualizarDTO);

        salvarAlocacao(alocacao);
        atualizarTempoEnvioSePossivel(alocacao);
        atualizarTempoConsumoSePossivel(alocacao);
    }
    
    public void deletarAlocacao(Long id) {
    	Alocacao alocacao = alocacaoRepository.findById(id)
    			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alocação não encontrada"));

	    if (alocacao.getEquipamento().getStatus() == STATUS_EQUIPAMENTO.ALOCADO) {
	        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível deletar uma alocação com equipamento ainda alocado.");
	    }
    	    
        alocacaoRepository.deleteById(id);
    }
    
    public Alocacao buscaAlocacaoPorId(Long id) {
        return alocacaoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alocação não encontrada"));
    }
    
    public Colaborador buscarColaborador(AlocacaoRequisicaoDTO dto) {
        if (dto.colaboradorId() != null) {
            return colaboradorRepository.findById(dto.colaboradorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Colaborador não encontrado"));
        } else if (dto.colaboradorNome() != null) {
            return colaboradorRepository.findByNome(dto.colaboradorNome());
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Campos de ID e nome de colaborador não informados");
        }
    }
    
    public Equipamento buscarEquipamentoValido(String numeroSerie) {
        Equipamento equipamento = equipamentoRepository.findById(numeroSerie)
            .orElseThrow(() -> new EquipamentoNaoEncontradoException("Equipamento não encontrado"));

        if (equipamento.getStatus() == STATUS_EQUIPAMENTO.ALOCADO) {
            throw new NumeroSerieDuplicadoException("Equipamento já alocado");
        }
        return equipamento;
    }
    
    public Alocacao validarEAtualizarData(Long id, LocalDate novaData, BiConsumer<Alocacao, LocalDate> setter) {
        Alocacao alocacao = alocacaoRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alocação não encontrada"));

        setter.accept(alocacao, novaData);
        return alocacao;
    }
    
    public void atualizarTempoEnvioSePossivel(Alocacao alocacao) {
        if (alocacao.getDataEnvio() != null && alocacao.getDataEntrega() != null) {
            long diasEnvio = ChronoUnit.DAYS.between(
                    alocacao.getDataEnvio(),
                    alocacao.getDataEntrega()
            );

            String regiao = alocacao.getColaborador().getEndereco().getRegiao();
            Long tipoEquipamentoId = alocacao.getEquipamento().getTipoEquipamento().getId();

            parametroService.atualizarTempoEnvioPorRegiao(tipoEquipamentoId, regiao, (int) diasEnvio);
        }
    }

    public void atualizarTempoConsumoSePossivel(Alocacao alocacao) {
        if (alocacao.getDataEnvio() == null) return;

        Long tipoEquipamentoId = alocacao.getEquipamento().getTipoEquipamento().getId();
        List<Alocacao> alocacoesComEnvio = alocacaoRepository.buscarTodosEnviosPorTipo(tipoEquipamentoId);

        if (alocacoesComEnvio.size() < 2) return;

        long somaDias = 0;
        int totalIntervalosValidos = 0;

        for (int i = 1; i < alocacoesComEnvio.size(); i++) {
            var envioAnterior = alocacoesComEnvio.get(i - 1).getDataEnvio();
            var envioAtual = alocacoesComEnvio.get(i).getDataEnvio();
            long intervalo = ChronoUnit.DAYS.between(envioAnterior, envioAtual);

            if (intervalo > 0) {
                somaDias += intervalo;
                totalIntervalosValidos++;
            }
        }

        if (totalIntervalosValidos > 0) {
            int mediaDias = (int) (somaDias / totalIntervalosValidos);
            parametroService.atualizarTempoConsumoEstoque(tipoEquipamentoId, mediaDias);
        }
    }



}
