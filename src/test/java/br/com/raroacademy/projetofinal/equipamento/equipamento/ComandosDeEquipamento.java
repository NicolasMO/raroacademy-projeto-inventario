package br.com.raroacademy.projetofinal.equipamento.equipamento;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoRespostaDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.especificacao.EspecificacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.especificacao.EspecificacaoRespostaDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.TipoEquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import br.com.raroacademy.projetofinal.equipamento.especificacoes.ComandosDeEspecificacao;
import br.com.raroacademy.projetofinal.equipamento.tipoequipamento.ComandosDeTipoEquipamento;
import br.com.raroacademy.projetofinal.mapper.equipamento.MapeadorDeEspecificacoes;
import br.com.raroacademy.projetofinal.model.equipamento.Especificacao;
import br.com.raroacademy.projetofinal.repository.equipamento.EspecificacaoRepository;
import br.com.raroacademy.projetofinal.service.equipamento.EquipamentoService;

@Component
public class ComandosDeEquipamento {

	@Autowired
	private EquipamentoService equipamentoService;

	@Autowired
	private ComandosDeTipoEquipamento comandosDeTipoEquipamento;

	@Autowired
	private ComandosDeEspecificacao comandosDeEspecificacao;
	
	@Autowired
	private EspecificacaoRepository especificacaoRepository;
	

	public EquipamentoRespostaDTO criarEquipamento(EquipamentoRequisicaoDTO dto) {
		return equipamentoService.criar(dto);
	}

	public EquipamentoRespostaDTO criarEquipamentoCompleto() {
		var tipo = comandosDeTipoEquipamento.criarTipo(new TipoEquipamentoRequisicaoDTO("Notebook", 10, 5));

		var especificacao = comandosDeEspecificacao.criarEspecificacao(new EspecificacaoRequisicaoDTO("RAM", "16GB"));

		var requisicao = TestMocksEquipamento.novaRequisicaoEquipamento(tipo.id(), Set.of(especificacao.id()));

		return equipamentoService.criar(requisicao);
	}

	public void deletarPorNumeroSerie(String numeroSerie) {
		equipamentoService.deletarEquipamento(numeroSerie);
	}

	public EquipamentoRespostaDTO criarEquipamentoTeste(String numeroSerie) {
		var tipoCriado = comandosDeTipoEquipamento.criarTipo(new TipoEquipamentoRequisicaoDTO("Grampeador", 10, 50));
		var especificacao = comandosDeEspecificacao
				.criarEspecificacao(new EspecificacaoRequisicaoDTO("Quantidade de grampos", "500"));

		var dto = new EquipamentoRequisicaoDTO(numeroSerie, "Modelo Inicial", "Marca Inicial", LocalDate.now(),
				STATUS_EQUIPAMENTO.DISPONIVEL, tipoCriado.id(), List.of(especificacao.id()));

		return equipamentoService.criar(dto);
	}
	
	public EquipamentoRespostaDTO criarEquipamentoTeste(String numeroSerie, Long tipoEquipamentoId) {
	    EspecificacaoRespostaDTO especificacao;

	    try {
	        Especificacao entidade = especificacaoRepository
	            .findByDescricaoIgnoreCaseAndValorIgnoreCase("Quantidade de grampos", "500")
	            .orElseThrow();
	        
	        especificacao = MapeadorDeEspecificacoes.paraEspecificacaoRespostaDTO(entidade);
	    } catch (RuntimeException e) {
	        especificacao = comandosDeEspecificacao.criarEspecificacao(
	            new EspecificacaoRequisicaoDTO("Quantidade de grampos", "500")
	        );
	    }

	    var dto = new EquipamentoRequisicaoDTO(
	        numeroSerie,
	        "Modelo Inicial",
	        "Marca Inicial",
	        LocalDate.now(),
	        STATUS_EQUIPAMENTO.DISPONIVEL,
	        tipoEquipamentoId,
	        List.of(especificacao.id())
	    );

	    return equipamentoService.criar(dto);
	}


}