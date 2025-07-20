package br.com.raroacademy.projetofinal.pedido;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import br.com.raroacademy.projetofinal.dto.equipamento.especificacao.EspecificacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.TipoEquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.pedido.EquipamentoPedidoDTO;
import br.com.raroacademy.projetofinal.dto.pedido.EquipamentoPedidoEspecificacaoDTO;
import br.com.raroacademy.projetofinal.dto.pedido.PedidoRequisicaoDTO;
import br.com.raroacademy.projetofinal.equipamento.especificacoes.ComandosDeEspecificacao;
import br.com.raroacademy.projetofinal.equipamento.tipoequipamento.ComandosDeTipoEquipamento;
import br.com.raroacademy.projetofinal.exception.equipamento.especificacao.EspecificacaoNaoEncontradaException;
import br.com.raroacademy.projetofinal.exception.equipamento.tipoEquipamento.TipoEquipamentoNaoEncontradoException;
import br.com.raroacademy.projetofinal.service.pedido.PedidoService;
import br.com.raroacademy.projetofinal.service.pedido.auxiliar.AuxiliarPedidoService;
import jakarta.transaction.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class PedidoTestsUnit {

	@Autowired
	private PedidoService pedidoService;

	@Autowired
	private ComandosDePedido comandosDePedido;

	@Autowired
	private ComandosDeTipoEquipamento comandosDeTipoEquipamento;

	@Autowired
	private ComandosDeEspecificacao comandosDeEspecificacao;

	@Autowired
	private AuxiliarPedidoService auxiliarPedidoService;

	@BeforeEach
	void prepararBanco() {
		comandosDeTipoEquipamento.criarTipo(new TipoEquipamentoRequisicaoDTO("Tesoura", 5, 10));

		comandosDeEspecificacao.criarEspecificacao(new EspecificacaoRequisicaoDTO("Quantidade de Grampos", "500"));

	}

	@Test
	void deveCriarPedido() {
		var pedidoDto = comandosDePedido.criarPedidoComUmEquipamento();

		var resposta = pedidoService.solicitarPedido(pedidoDto);

		assertNotNull(resposta);
		assertEquals(pedidoDto.dataSolicitacao(), resposta.dataSolicitacao());
		assertEquals(1, resposta.equipamentos().size());
	}

	@Test
	void naoDeveCriarPedidoComTipoOuEspecificacaoInexistente() {
		var dataSolicitacao = LocalDate.now();

		var especificacaoDto = new EquipamentoPedidoEspecificacaoDTO("Especificação Inexistente", "999");
		var equipamentoDto = new EquipamentoPedidoDTO(null, "Modelo Falso", "Marca Falsa", "Tipo Inexistente", false,
				List.of(especificacaoDto));
		var pedidoDto = new PedidoRequisicaoDTO(dataSolicitacao, List.of(equipamentoDto));

		Exception ex = assertThrows(Exception.class, () -> {
			pedidoService.solicitarPedido(pedidoDto);
		});

		assertTrue(ex instanceof TipoEquipamentoNaoEncontradoException
				|| ex instanceof EspecificacaoNaoEncontradaException);
	}

	@Test
	void deveCriarPedidoComDoisEquipamentos() {
		var pedidoDto = comandosDePedido.criarPedidoComDoisEquipamentos();

		var resposta = pedidoService.solicitarPedido(pedidoDto);

		assertNotNull(resposta);
		assertEquals(pedidoDto.dataSolicitacao(), resposta.dataSolicitacao());
		assertEquals(2, resposta.equipamentos().size());

		var modelos = resposta.equipamentos().stream().map(e -> e.modelo()).collect(Collectors.toSet());

		assertTrue(modelos.contains("Tesoura Grande"));
		assertTrue(modelos.contains("Tesoura de unha"));
	}

	@Test
	void deveConfirmarEntregaDeEquipamento() {
		var pedidoDto = comandosDePedido.criarPedidoComUmEquipamento();
		var respostaPedido = pedidoService.solicitarPedido(pedidoDto);
		var equipamento = respostaPedido.equipamentos().get(0);

		var dtoConfirmacao = comandosDePedido.confirmarEntregaEquipamento(equipamento.equipamentoId(), "SERIE123456",
				LocalDate.of(2025, 7, 1));

		var respostaEquipamento = pedidoService.confirmarEquipamento(dtoConfirmacao);

		var equipamentoPedido = auxiliarPedidoService.buscarEquipamentoEntregaPorId(equipamento.equipamentoId());

		assertNotNull(respostaEquipamento);
		assertEquals("SERIE123456", respostaEquipamento.numeroSerie());
		assertTrue(equipamentoPedido.isEntregue());
	}

	@Test
	void deveListarPedidosPendentesPorDataPrevisaoEntrega() {
		LocalDate inicio = LocalDate.now().minusDays(1);
		LocalDate fim = LocalDate.now().plusDays(10);

		var pedido = comandosDePedido.criarPedidoComUmEquipamentoComPrevisao(inicio.plusDays(1));
		pedidoService.solicitarPedido(pedido);

		Pageable pageable = PageRequest.of(0, 10);
		var resultado = pedidoService.listarPrevisaoPedidosPendente(inicio, fim, pageable);

		assertNotNull(resultado);
		assertTrue(resultado.totalEquipamentosSolicitados() >= 1);
		assertTrue(resultado.totalEquipamentosPendentes() >= 1);
		assertFalse(resultado.pedidos().isEmpty());
		assertFalse(resultado.pedidos().get(0).equipamentos().get(0).entregue());
		assertEquals(0, resultado.paginaAtual());
	}

	void deveListarPedidosEntreguesNoPeriodo() {
	    LocalDate dataEntrega = LocalDate.of(2050, 1, 10);
	    LocalDate inicio = LocalDate.of(2050, 1, 1);
	    LocalDate fim = LocalDate.of(2050, 1, 31);

	    var pedidoDto = comandosDePedido.criarPedidoComUmEquipamentoComPrevisao(dataEntrega);
	    var respostaPedido = pedidoService.solicitarPedido(pedidoDto);
	    var equipamento = respostaPedido.equipamentos().get(0);

	    var dtoConfirmacao = comandosDePedido.confirmarEntregaEquipamento(
	        equipamento.equipamentoId(), "SERIE123456", dataEntrega
	    );

	    pedidoService.confirmarEquipamento(dtoConfirmacao);

	    Pageable pageable = PageRequest.of(0, 10);
	    var resultado = pedidoService.listarEquipamentosEntregues(inicio, fim, pageable);

	    assertNotNull(resultado);
	    assertEquals(1, resultado.totalEquipamentosEntregues());
	    assertFalse(resultado.pedidos().isEmpty());

	    var pedidoResposta = resultado.pedidos().get(0);
	    var equipamentoResposta = pedidoResposta.equipamentos().get(0);

	    assertEquals(equipamento.equipamentoId(), equipamentoResposta.equipamentoId());
	    assertTrue(equipamentoResposta.entregue());

	    assertEquals(0, resultado.paginaAtual());
	}
}
