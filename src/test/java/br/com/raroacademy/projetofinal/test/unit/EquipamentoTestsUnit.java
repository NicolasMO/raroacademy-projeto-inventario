package br.com.raroacademy.projetofinal.test.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import br.com.raroacademy.projetofinal.comandos.ComandosDeEquipamento;
import br.com.raroacademy.projetofinal.comandos.ComandosDeEspecificacao;
import br.com.raroacademy.projetofinal.comandos.ComandosDeTipoEquipamento;
import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoAtualizarDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoRespostaDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.especificacao.EspecificacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.TipoEquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import br.com.raroacademy.projetofinal.exception.equipamento.equipamento.EquipamentoNaoEncontradoException;
import br.com.raroacademy.projetofinal.exception.equipamento.equipamento.NumeroSerieDuplicadoException;
import br.com.raroacademy.projetofinal.service.equipamento.EquipamentoService;
import br.com.raroacademy.projetofinal.service.equipamento.auxiliar.AuxiliarEquipamentoService;
import jakarta.transaction.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class EquipamentoTestsUnit {

	@Autowired
	private EquipamentoService equipamentoService;

	@Autowired
	private AuxiliarEquipamentoService auxiliarEquipamentoService;

	@Autowired
	private ComandosDeTipoEquipamento comandosDeTipoEquipamento;

	@Autowired
	private ComandosDeEspecificacao comandosDeEspecificacao;

	@Autowired
	private ComandosDeEquipamento comandosDeEquipamento;

	@Test
	void deveCriarEquipamento() {
		var numeroSerie = comandosDeEquipamento.criarEquipamentoTeste("NUMSERIE123");

		EquipamentoRespostaDTO resposta = equipamentoService.buscarPorNumeroSerie(numeroSerie.numeroSerie());

		assertNotNull(resposta);
		assertEquals(resposta.numeroSerie(), resposta.numeroSerie());
		assertEquals("Modelo Inicial", resposta.modelo());
		assertEquals("Marca Inicial", resposta.marca());
		assertEquals(STATUS_EQUIPAMENTO.DISPONIVEL, resposta.status());
		assertEquals("Notebook", resposta.tipoEquipamento());
		assertEquals(2, resposta.especificacoes().size());
	}

	@Test
	void naoDeveCadastrarEquipamentoComNumeroDeSerieDuplicado() {

		var tipoCriado = comandosDeTipoEquipamento.criarTipo(new TipoEquipamentoRequisicaoDTO("Notebook", 10, 50));

		var especificacao1 = comandosDeEspecificacao
				.criarEspecificacao(new EspecificacaoRequisicaoDTO("Armazenamento", "256 GB"));

		var dto = new EquipamentoRequisicaoDTO("NUMSERIE123", "Modelo Teste", "Marca Teste", LocalDate.now(),
				STATUS_EQUIPAMENTO.DISPONIVEL, tipoCriado.id(), List.of(especificacao1.id()));

		equipamentoService.criar(dto);

		RuntimeException ex = assertThrows(NumeroSerieDuplicadoException.class, () -> {
			equipamentoService.criar(dto);
		});

		assertEquals("Já existe um equipamento com esse número de série: NUMSERIE123", ex.getMessage());
	}

	@Test
	void deveRetornarEquipamentoQuandoBuscarPorNumeroSerie() {

		var numeroSerie = comandosDeEquipamento.criarEquipamentoTeste("NUMSERIE123");

		EquipamentoRespostaDTO resposta = equipamentoService.buscarPorNumeroSerie(numeroSerie.numeroSerie());

		assertEquals(resposta.numeroSerie(), resposta.numeroSerie());
	}

	@Test
	void deveAtualizarEquipamentoAlterandoTodosOsCampos() {
		var numeroSerie = comandosDeEquipamento.criarEquipamentoTeste("NUMSERIE123");
		var novaEspecificacao = comandosDeEspecificacao
				.criarEspecificacao(new EspecificacaoRequisicaoDTO("Armazenamento", "1TB"));
		var novoTipo = comandosDeTipoEquipamento.criarTipo(new TipoEquipamentoRequisicaoDTO("Tipo Novo", 5, 10));

		EquipamentoRespostaDTO equipamentoAtual = equipamentoService.buscarPorNumeroSerie(numeroSerie.numeroSerie());

		var especificacoesAtualizadas = new ArrayList<Long>(
				equipamentoAtual.especificacoes().stream().map(e -> e.id()).toList());
		especificacoesAtualizadas.add(novaEspecificacao.id());

		var dtoAtualizado = new EquipamentoAtualizarDTO("Modelo Atualizado", "Marca Atualizada", novoTipo.id(),
				STATUS_EQUIPAMENTO.EM_MANUTENCAO, especificacoesAtualizadas);

		var respostaAtualizada = equipamentoService.atualizarEquipamento(numeroSerie.numeroSerie(), dtoAtualizado);

		assertNotNull(respostaAtualizada);
		assertEquals(numeroSerie.numeroSerie(), respostaAtualizada.numeroSerie());
		assertEquals("Modelo Atualizado", respostaAtualizada.modelo());
		assertEquals("Marca Atualizada", respostaAtualizada.marca());
		assertEquals("Tipo Novo", respostaAtualizada.tipoEquipamento());
		assertEquals(STATUS_EQUIPAMENTO.EM_MANUTENCAO, respostaAtualizada.status());

		assertTrue(respostaAtualizada.especificacoes().stream().anyMatch(e -> e.id().equals(novaEspecificacao.id())),
				"Deve conter a nova especificação adicionada");

		assertEquals(equipamentoAtual.especificacoes().size() + 1, respostaAtualizada.especificacoes().size());
	}

	@Test
	void deveDeletarEquipamento() {
	    var numeroSerie = comandosDeEquipamento.criarEquipamentoTeste("NUMSERIE123");

	    comandosDeEquipamento.deletarPorNumeroSerie(numeroSerie.numeroSerie());

	    RuntimeException ex = assertThrows(EquipamentoNaoEncontradoException.class, () -> {
	        equipamentoService.buscarPorNumeroSerie(numeroSerie.numeroSerie());
	    });

	    assertEquals("Equipamento com número de série 'NUMSERIE123' não encontrado.", ex.getMessage());
	}

}
