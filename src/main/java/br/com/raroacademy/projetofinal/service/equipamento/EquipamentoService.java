package br.com.raroacademy.projetofinal.service.equipamento;

import java.util.Set;

import br.com.raroacademy.projetofinal.service.parametro.ParametroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoAtualizarDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoRespostaDTO;
import br.com.raroacademy.projetofinal.mapper.equipamento.MapeadorDeEquipamentos;
import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;
import br.com.raroacademy.projetofinal.model.equipamento.Especificacao;
import br.com.raroacademy.projetofinal.model.equipamento.TipoEquipamento;
import br.com.raroacademy.projetofinal.service.equipamento.auxiliar.AuxiliarEquipamentoService;
import br.com.raroacademy.projetofinal.service.estoque.EstoqueService;
import br.com.raroacademy.projetofinal.repository.equipamento.EquipamentoRepository;


@Service
public class EquipamentoService {

    @Autowired
	private AuxiliarEquipamentoService auxiliarEquipamentoService;
    
    @Autowired
    private EstoqueService estoqueService;

    @Autowired
    private ParametroService parametroService;

    @Autowired
    private EquipamentoRepository equipamentoRepository;


    public EquipamentoRespostaDTO criar(EquipamentoRequisicaoDTO dto) {
    	auxiliarEquipamentoService.validarNumeroSerieNaoExistente(dto.numeroSerie());

    	TipoEquipamento tipo = auxiliarEquipamentoService.buscarTipoPorId(dto.tipoEquipamentoId());
        Set<Especificacao> especificacoes = auxiliarEquipamentoService.buscarEspecificacoesValidas(dto.especificacoesIds());

        Equipamento novoEquipamento = MapeadorDeEquipamentos.converteDoDTO(dto, tipo, especificacoes);
        auxiliarEquipamentoService.salvarEquipamento(novoEquipamento);
        estoqueService.verificarEstoquePorTipo(tipo.getId());
        equipamentoRepository.save(novoEquipamento);
        parametroService.atualizarTaxaMediaDefeituosos(novoEquipamento.getTipoEquipamento().getId());

        return MapeadorDeEquipamentos.converteParaDTO(novoEquipamento);
    }

    public EquipamentoRespostaDTO buscarPorNumeroSerie(String numeroSerie) {
        return MapeadorDeEquipamentos.converteParaDTO(auxiliarEquipamentoService.buscarEquipamentoPorNumSerie(numeroSerie));
    }

    public Page<EquipamentoRespostaDTO> listarTodos(Pageable paginacao) {
    	return auxiliarEquipamentoService.listarTodos(paginacao)
    	        .map(MapeadorDeEquipamentos::converteParaDTO);
    }
    
    public EquipamentoRespostaDTO atualizarEquipamento(String numeroSerie, EquipamentoAtualizarDTO dto) {
    	Equipamento equipamento = auxiliarEquipamentoService.buscarEquipamentoPorNumSerie(numeroSerie);
        TipoEquipamento tipo = auxiliarEquipamentoService.buscarTipoPorId(dto.tipoEquipamentoId());
        Set<Especificacao> especificacoes = auxiliarEquipamentoService.buscarEspecificacoesValidas(dto.especificacoesIds());

        equipamento.atualizarComDTO(dto, tipo, especificacoes);
        parametroService.atualizarTaxaMediaDefeituosos(tipo.getId());
        
        return MapeadorDeEquipamentos.converteParaDTO(equipamento);
    }
    
    public void deletarEquipamento(String numeroSerie) {
    	auxiliarEquipamentoService.deletarEquipamento(numeroSerie);
	}    
}