package br.com.raroacademy.projetofinal.service.alocacao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoAtualizarDatasDTO;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.alocacao.AlocacaoRespostaDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoAtualizarDTO;
import br.com.raroacademy.projetofinal.mapper.alocacao.MapeadorDeAlocacoes;
import br.com.raroacademy.projetofinal.model.alocacao.Alocacao;
import br.com.raroacademy.projetofinal.model.alocacao.AlocacaoEquipamento;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;
import br.com.raroacademy.projetofinal.repository.alocacao.AlocacaoEquipamentoRepository;
import br.com.raroacademy.projetofinal.service.alocacao.auxiliar.AuxiliarAlocacaoService;
import br.com.raroacademy.projetofinal.service.equipamento.EquipamentoService;

@Service
public class AlocacaoService {
	
	@Autowired
	private AuxiliarAlocacaoService auxiliarAlocacaoService;

    @Autowired
    private AlocacaoEquipamentoRepository alocacaoEquipamentoRepository;

    @Autowired
    private EquipamentoService equipamentoService;

    
    public AlocacaoRespostaDTO cadastrar(AlocacaoRequisicaoDTO dto) {
        Equipamento equipamento = auxiliarAlocacaoService.buscarEquipamentoValido(dto.numeroSerie());
        Colaborador colaborador = auxiliarAlocacaoService.buscarColaborador(dto);
        
        EquipamentoAtualizarDTO atualizarDTO = MapeadorDeAlocacoes.paraEquipamentoAtualizarDTO(equipamento);
        equipamentoService.atualizarEquipamento(equipamento.getNumeroSerie(), atualizarDTO);
        
        Alocacao alocacao = MapeadorDeAlocacoes.paraEntidadeAlocacao(dto, equipamento, colaborador);
        auxiliarAlocacaoService.processarAlocacaoComAtualizacoes(alocacao, equipamento);
        
        AlocacaoEquipamento alocacaoEquipamento = MapeadorDeAlocacoes.paraEntidadeAlocacaoEquipamento(dto, equipamento, colaborador);
        alocacaoEquipamentoRepository.save(alocacaoEquipamento);
        
        return MapeadorDeAlocacoes.paraAlocacaoRespostaDTO(alocacao);
    }

    public AlocacaoRespostaDTO atualizaDataEnvio(Long id, AlocacaoAtualizarDatasDTO dto) {
    	Alocacao alocacao = auxiliarAlocacaoService.validarEAtualizarData(id, dto.data(), Alocacao::setDataEnvio);
        auxiliarAlocacaoService.salvarAlocacao(alocacao);      
        return MapeadorDeAlocacoes.paraAlocacaoRespostaDTO(alocacao);
    }

    public AlocacaoRespostaDTO atualizaDataEntrega(Long id, AlocacaoAtualizarDatasDTO dto) {
    	Alocacao alocacao = auxiliarAlocacaoService.validarEAtualizarData(id, dto.data(), Alocacao::setDataEntrega);
    	auxiliarAlocacaoService.salvarAlocacao(alocacao);   	
    	return MapeadorDeAlocacoes.paraAlocacaoRespostaDTO(alocacao);
    }

    public AlocacaoRespostaDTO atualizaDataDevolucao(Long id, AlocacaoAtualizarDatasDTO dto) {
    	Alocacao alocacao = auxiliarAlocacaoService.validarEAtualizarData(id, dto.data(), Alocacao::setDataDevolucao);
        auxiliarAlocacaoService.salvarAlocacao(alocacao);      
        return MapeadorDeAlocacoes.paraAlocacaoRespostaDTO(alocacao);
    }

    public Page<AlocacaoRespostaDTO> listarTodas(Pageable paginacao) {
        return auxiliarAlocacaoService.listarTodos(paginacao);
    }

    public AlocacaoRespostaDTO buscarPorId(Long id) {
        return MapeadorDeAlocacoes.paraAlocacaoRespostaDTO(auxiliarAlocacaoService.buscaAlocacaoPorId(id));
    }

    public void deletar(Long id) {
        auxiliarAlocacaoService.deletarAlocacao(id);
    }
}
