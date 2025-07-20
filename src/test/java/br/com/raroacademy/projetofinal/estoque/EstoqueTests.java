package br.com.raroacademy.projetofinal.estoque;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.TipoEquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.TipoEquipamentoRespostaDTO;
import br.com.raroacademy.projetofinal.equipamento.equipamento.ComandosDeEquipamento;
import br.com.raroacademy.projetofinal.equipamento.tipoequipamento.ComandosDeTipoEquipamento;
import jakarta.transaction.Transactional;

@SpringBootTest
@Transactional
@AutoConfigureMockMvc(addFilters = false)
public class EstoqueTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ComandosDeEquipamento comandosDeEquipamento;

	@Autowired
	private ComandosDeTipoEquipamento comandosDeTipoEquipamento;

	private Long idTipoGrampeador;

	@BeforeEach
	void preparar() {
		TipoEquipamentoRespostaDTO tipo;
		try {
			tipo = comandosDeTipoEquipamento.buscarPorNome("Grampeador");
		} catch (RuntimeException e) {
			tipo = comandosDeTipoEquipamento.criarTipo(new TipoEquipamentoRequisicaoDTO("Grampeador", 10, 50));
		}
		idTipoGrampeador = tipo.id();

		comandosDeEquipamento.criarEquipamentoTeste("TESOURA-001", idTipoGrampeador);
	}

	@Test
	void deveListarEstoqueGeral() throws Exception {
		mockMvc.perform(get("/estoque/geral").param("tipoEquipamento", "Grampeador").param("status", "DISPONIVEL")
				.param("pagina", "0").param("tamanho", "10").accept(APPLICATION_JSON)).andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray())
				.andExpect(jsonPath("$.content[0].tipoEquipamento").value("Grampeador"))
				.andExpect(jsonPath("$.content[0].quantidadeAtual").value(1));
	}

	@Test
	void deveListarEstoqueDetalhado() throws Exception {
		comandosDeEquipamento.criarEquipamentoTeste("NUMSERIE123", idTipoGrampeador);

		mockMvc.perform(get("/estoque/detalhado").param("tipoEquipamento", "Grampeador").param("status", "DISPONIVEL")
				.param("pagina", "0").param("tamanho", "10").accept(APPLICATION_JSON)).andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray())
				.andExpect(jsonPath("$.content[0].tipoEquipamento").value("Grampeador"))
				.andExpect(jsonPath("$.paginaAtual").value(0));
	}

}