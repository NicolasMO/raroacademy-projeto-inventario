package br.com.raroacademy.projetofinal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import br.com.raroacademy.projetofinal.comandos.ComandosDeEspecificacao;
import br.com.raroacademy.projetofinal.exception.equipamento.especificacao.EspecificacaoDuplicadaException;
import br.com.raroacademy.projetofinal.mock.TestMocksEspecificacao;
import jakarta.transaction.Transactional;

@SpringBootTest
@Transactional

public class EspecificacaoTests {
	@Autowired
	private ComandosDeEspecificacao comando;

	@Test
	void deveCriarEspecificacao() {
		var resposta = comando.criarEspecificacao();

		assertNotNull(resposta);
		assertEquals("Armazenamento", resposta.descricao());
		assertEquals("16 GB", resposta.valor());
	}

	@Test
	void naoDeveCadastrarEspecificacaoDuplicada() {
		comando.criarEspecificacao(TestMocksEspecificacao.novaRequisicaoEspecificacao("Armazenamento", "16 GB"));

		var exception = assertThrows(EspecificacaoDuplicadaException.class, () -> {
			comando.criarEspecificacao(TestMocksEspecificacao.novaRequisicaoEspecificacao("Armazenamento", "16 GB"));
		});

		assertEquals("Especificação já cadastrada.", exception.getMessage());
	}

	@Test
	void deveBuscarEspecificacaoPorId() {
		// Cria uma especificação para garantir que existe no banco
		var especificacaoCriada = comando
				.criarEspecificacao(TestMocksEspecificacao.novaRequisicaoEspecificacao("Processador", "Intel i7"));

		// Busca a especificação pelo ID retornado na criação
		var especificacaoBuscada = comando.buscarEspecificacaoPorId(especificacaoCriada.id());

		assertNotNull(especificacaoBuscada);
		assertEquals("Processador", especificacaoBuscada.descricao());
		assertEquals("Intel i7", especificacaoBuscada.valor());
	}

	@Test
	void deveAlterarEspecificacao() {
		var criada = comando.criarEspecificacao();

		var dtoAtualizado = TestMocksEspecificacao.novaRequisicaoEspecificacao("Memória RAM", "12 GB");
		var atualizada = comando.alterarEspecificacao(criada.id(), dtoAtualizado);

		assertEquals("Memória RAM", atualizada.descricao());
		assertEquals("12 GB", atualizada.valor());
	}

	@Test
	void deveDeletarEspecificacao() {
		var criada = comando.criarEspecificacao();
		comando.deletarEspecificacao(criada.id());
	}

}
