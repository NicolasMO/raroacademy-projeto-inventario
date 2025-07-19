package br.com.raroacademy.projetofinal.comandos;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.AtualizarTipoEquipamentoEstoqueMinimoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.TipoEquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.TipoEquipamentoRespostaDTO;
import br.com.raroacademy.projetofinal.mock.TestMocksTipoEquipamento;
import br.com.raroacademy.projetofinal.repository.equipamento.TipoEquipamentoRepository;
import br.com.raroacademy.projetofinal.service.equipamento.TipoEquipamentoService;

@Component
public class ComandosDeTipoEquipamento {

	@Autowired
	private TipoEquipamentoService tipoEquipamentoService;
	
	@Autowired
	private TipoEquipamentoRepository tipoEquipamentoRepository;

	public TipoEquipamentoRespostaDTO criarTipo(TipoEquipamentoRequisicaoDTO dto) {
		TipoEquipamentoRequisicaoDTO tipo = TestMocksTipoEquipamento.novaRequisicaoTipo(dto.nome(), dto.tempoConfiguracao(), dto.estoqueMinimo());
		return tipoEquipamentoService.criar(tipo);
	}

	public TipoEquipamentoRespostaDTO alterarTipo(Long id, TipoEquipamentoRequisicaoDTO dto) {
		return tipoEquipamentoService.atualizarTipoEquipamento(id, dto);
	}
	
	public TipoEquipamentoRequisicaoDTO fazerRequisicaoAtualizada() {
        return TestMocksTipoEquipamento.novaRequisicaoTipo("Tablet", 8, 30);
    }
	
	public TipoEquipamentoRespostaDTO alterarEstoqueMinimo(Long id, int estoqueMinimo) {
	    AtualizarTipoEquipamentoEstoqueMinimoDTO dto = new AtualizarTipoEquipamentoEstoqueMinimoDTO(estoqueMinimo);
	    return tipoEquipamentoService.atualizarEstoqueMinimo(id, dto);
	}
	
	public void deletarTipo(Long id) {
	    tipoEquipamentoService.deletar(id);
	}

	public TipoEquipamentoRespostaDTO buscarTipoPorId(Long id) {
	    return tipoEquipamentoService.buscarPorId(id);
	}
	
	public TipoEquipamentoRespostaDTO buscarPorNome(String nome) {
        var tipo = tipoEquipamentoRepository.findByNomeIgnoreCase(nome)
            .orElseThrow(() -> new RuntimeException("Tipo de equipamento não encontrado: " + nome));
        
        return new TipoEquipamentoRespostaDTO(tipo.getId(), tipo.getNome(), tipo.getTempoConfiguracao(), tipo.getEstoqueMinimo());
    }
}