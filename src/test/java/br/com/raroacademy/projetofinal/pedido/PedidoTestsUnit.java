package br.com.raroacademy.projetofinal.pedido;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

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
import jakarta.transaction.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class PedidoTestsUnit {

	@Autowired
	private PedidoService pedidoService;

	@Autowired
	private ComandosDeTipoEquipamento comandosDeTipoEquipamento;

	@Autowired
	private ComandosDeEspecificacao comandosDeEspecificacao;

	@BeforeEach
	void prepararBanco() {
		comandosDeTipoEquipamento.criarTipo(new TipoEquipamentoRequisicaoDTO("Grampeador", 5, 10));

		comandosDeEspecificacao.criarEspecificacao(new EspecificacaoRequisicaoDTO("Quantidade de Grampos", "500"));
	}

	@Test
	void deveCriarPedido() {
		var dataSolicitacao = LocalDate.now();

		var especificacaoDto = new EquipamentoPedidoEspecificacaoDTO("Quantidade de Grampos", "500");
		var equipamentoDto = new EquipamentoPedidoDTO(null, "Modelo Teste", "Marca Teste", "Grampeador", false,
				List.of(especificacaoDto));
		var pedidoDto = new PedidoRequisicaoDTO(dataSolicitacao, List.of(equipamentoDto));

		pedidoService.solicitarPedido(pedidoDto);
		assertNotNull(pedidoDto);
		assertEquals(dataSolicitacao, pedidoDto.dataSolicitacao());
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

	    assertTrue(
	        ex instanceof TipoEquipamentoNaoEncontradoException ||
	        ex instanceof EspecificacaoNaoEncontradaException
	    );
	}
}
