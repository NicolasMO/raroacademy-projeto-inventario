package br.com.raroacademy.projetofinal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import br.com.raroacademy.projetofinal.comandos.ComandosDeTipoEquipamento;
import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.TipoEquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.TipoEquipamentoRespostaDTO;
import br.com.raroacademy.projetofinal.exception.equipamento.tipoEquipamento.TipoEquipamentoDuplicadoException;
import br.com.raroacademy.projetofinal.exception.equipamento.tipoEquipamento.TipoEquipamentoNaoEncontradoException;
import br.com.raroacademy.projetofinal.repository.equipamento.TipoEquipamentoRepository;
import jakarta.transaction.Transactional;

@SpringBootTest
@Transactional
public class TipoEquipamentoTests {

	@Autowired
	private ComandosDeTipoEquipamento comando;
	
	@Autowired TipoEquipamentoRepository tipoEquipamentoRepository;
	
	@BeforeEach
	void setUp() {
	    tipoEquipamentoRepository.deleteAll();
	}
	
	@Test
	void deveCriarTipoEquipamento() {
		TipoEquipamentoRespostaDTO resposta = comando.criarTipo(new TipoEquipamentoRequisicaoDTO("Celular", 5, 10));

		assertNotNull(resposta.id());
		assertEquals("Celular", resposta.nome());
		assertEquals(5, resposta.tempoConfiguracao());
		assertEquals(20, resposta.estoqueMinimo());
	}

	@Test
	void naoDeveCadastrarTipoEquipamentoComNomeExistente() {
		comando.criarTipo(new TipoEquipamentoRequisicaoDTO("Celular", 5, 10));
		TipoEquipamentoDuplicadoException exception = assertThrows(TipoEquipamentoDuplicadoException.class,
				() -> comando.criarTipo((new TipoEquipamentoRequisicaoDTO("Celular", 5, 10)))
		);

		assertEquals("Celular", exception.getMessage());
	}
	
	@Test
	void deveAlterarTipoEquipamento() {
	    TipoEquipamentoRespostaDTO tipoCriado = comando.criarTipo((new TipoEquipamentoRequisicaoDTO("Celular", 5, 10)));
	    TipoEquipamentoRequisicaoDTO dtoAtualizado = comando.fazerRequisicaoAtualizada();
	    TipoEquipamentoRespostaDTO tipoAlterado = comando.alterarTipo(tipoCriado.id(), dtoAtualizado);

	    assertEquals(dtoAtualizado.nome(), tipoAlterado.nome());
	    assertEquals(dtoAtualizado.tempoConfiguracao(), tipoAlterado.tempoConfiguracao());
	    assertEquals(dtoAtualizado.estoqueMinimo(), tipoAlterado.estoqueMinimo());
	}
	
	@Test
	void deveAlterarEstoqueMinimo() {
	    var tipoCriado = comando.criarTipo((new TipoEquipamentoRequisicaoDTO("Celular", 5, 10)));

	    var tipoAtualizado = comando.alterarEstoqueMinimo(tipoCriado.id(), 25);

	    assertEquals(25, tipoAtualizado.estoqueMinimo());
	}
	
	@Test
	void naoDeveAlterarEstoqueParaMenorQue0() {
	    var tipoCriado = comando.criarTipo((new TipoEquipamentoRequisicaoDTO("Celular", 5, 10)));

	    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
	        comando.alterarEstoqueMinimo(tipoCriado.id(), -5);
	    });

	    assertEquals("Estoque mínimo não pode ser menor que zero", exception.getMessage());
	}
	
	@Test
	void deveDeletarTipoEquipamento() {
	    var tipoCriado = comando.criarTipo((new TipoEquipamentoRequisicaoDTO("Celular", 5, 10)));

	    comando.deletarTipo(tipoCriado.id());


	    assertThrows(TipoEquipamentoNaoEncontradoException.class, () -> {
	        comando.buscarTipoPorId(tipoCriado.id());
	    });
	}
	
}
