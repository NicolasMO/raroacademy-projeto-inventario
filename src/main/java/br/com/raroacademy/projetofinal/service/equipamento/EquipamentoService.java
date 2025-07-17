package br.com.raroacademy.projetofinal.service.equipamento;

import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoAtualizarDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoRespostaDTO;
import br.com.raroacademy.projetofinal.exception.equipamento.equipamento.NumeroSerieDuplicadoException;
import br.com.raroacademy.projetofinal.mapper.equipamento.MapeadorDeEquipamentos;
import br.com.raroacademy.projetofinal.model.equipamento.Equipamento;
import br.com.raroacademy.projetofinal.model.equipamento.Especificacao;
import br.com.raroacademy.projetofinal.model.equipamento.TipoEquipamento;
import br.com.raroacademy.projetofinal.service.equipamento.auxiliar.AuxiliarEquipamentoService;
import br.com.raroacademy.projetofinal.service.estoque.EstoqueService;

@Service
public class EquipamentoService {

    @Autowired
	private AuxiliarEquipamentoService auxiliarEquipamentoService;
    
    @Autowired
    private EstoqueService estoqueService;


    public void criar(EquipamentoRequisicaoDTO dto) {
    	if (auxiliarEquipamentoService.existeNumeroSerie(dto.numeroSerie())) {
            throw new NumeroSerieDuplicadoException("Já existe um equipamento com esse número de série: " + dto.numeroSerie());
        }

    	TipoEquipamento tipo = auxiliarEquipamentoService.buscarTipoPorId(dto.tipoEquipamentoId());
        Set<Especificacao> especificacoes = auxiliarEquipamentoService.buscarEspecificacoesValidas(dto.especificacoesIds());

        Equipamento novoEquipamento = MapeadorDeEquipamentos.converteDoDTO(dto, tipo, especificacoes);
        auxiliarEquipamentoService.salvarEquipamento(novoEquipamento);
        estoqueService.verificarEstoquePorTipo(tipo.getId());
    }

    public EquipamentoRespostaDTO buscarPorNumeroSerie(String numeroSerie) {
        return MapeadorDeEquipamentos.converteParaDTO(auxiliarEquipamentoService.buscarEquipamentoPorNumSerie(numeroSerie));
    }

    public Page<EquipamentoRespostaDTO> listarTodos(Pageable paginacao) {
    	return auxiliarEquipamentoService.listarTodos(paginacao)
    	        .map(MapeadorDeEquipamentos::converteParaDTO);
    }
    
    public void atualizarEquipamento(String numeroSerie, EquipamentoAtualizarDTO dto) {
    	Equipamento equipamento = auxiliarEquipamentoService.buscarEquipamentoPorNumSerie(numeroSerie);
        TipoEquipamento tipo = auxiliarEquipamentoService.buscarTipoPorId(dto.tipoEquipamentoId());
        Set<Especificacao> especificacoes = auxiliarEquipamentoService.buscarEspecificacoesValidas(dto.especificacoesIds());

        equipamento.atualizarComDTO(dto, tipo, especificacoes);
    }
    
    public void deletarEquipamento(String numeroSerie) {
    	auxiliarEquipamentoService.deletarEquipamento(numeroSerie);
	}    
}