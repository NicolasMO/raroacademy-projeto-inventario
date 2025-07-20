package br.com.raroacademy.projetofinal.estoque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.TipoEquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.estoque.EstoqueDetalhadoPaginaDTO;
import br.com.raroacademy.projetofinal.dto.estoque.EstoqueGeralRespostaDTO;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import br.com.raroacademy.projetofinal.equipamento.equipamento.ComandosDeEquipamento;
import br.com.raroacademy.projetofinal.equipamento.tipoequipamento.ComandosDeTipoEquipamento;
import br.com.raroacademy.projetofinal.service.estoque.EstoqueService;

@SpringBootTest
@Transactional
public class EstoqueTestsUnit {

	@Autowired
	private EstoqueService estoqueService;

	@Autowired
	private ComandosDeTipoEquipamento comandosDeTipoEquipamento;

	@Autowired
	private ComandosDeEquipamento comandosDeEquipamento;

	private Long idTipoGrampeador;

	@BeforeEach
	void preparar() {
		var tipo = comandosDeTipoEquipamento.criarTipo(new TipoEquipamentoRequisicaoDTO("Grampeador", 5, 50));
		idTipoGrampeador = tipo.id();

		comandosDeEquipamento.criarEquipamentoTeste("GRAMPO-001", idTipoGrampeador);
		comandosDeEquipamento.criarEquipamentoTeste("GRAMPO-002", idTipoGrampeador);
	}

	@Test
	void deveListarEstoqueGeral() {
		Page<EstoqueGeralRespostaDTO> resultado = estoqueService.obterEstoqueGeral("Grampeador",
				List.of(STATUS_EQUIPAMENTO.DISPONIVEL), PageRequest.of(0, 10));

		assertNotNull(resultado);
		assertFalse(resultado.isEmpty());

		var item = resultado.getContent().get(0);
		assertEquals("Grampeador", item.tipoEquipamento());
		assertEquals(2, item.quantidadeAtual());
	}

	@Test
	void deveListarEstoqueDetalhadoComEquipamentos() {
		EstoqueDetalhadoPaginaDTO resultado = estoqueService.obterEstoqueDetalhado(
				"Grampeador",
				List.of(STATUS_EQUIPAMENTO.DISPONIVEL),
				PageRequest.of(0, 10)
		);

		assertNotNull(resultado);
		assertFalse(resultado.content().isEmpty());

		var item = resultado.content().get(0);
		assertEquals("Grampeador", item.tipoEquipamento());
		assertEquals(2, item.equipamentos().size());
	}
}
