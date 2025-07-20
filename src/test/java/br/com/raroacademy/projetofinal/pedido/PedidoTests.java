package br.com.raroacademy.projetofinal.pedido;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import br.com.raroacademy.projetofinal.dto.equipamento.especificacao.EspecificacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.TipoEquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.pedido.PedidoConfirmarEquipamentoDTO;
import br.com.raroacademy.projetofinal.equipamento.especificacoes.ComandosDeEspecificacao;
import br.com.raroacademy.projetofinal.equipamento.tipoequipamento.ComandosDeTipoEquipamento;
import br.com.raroacademy.projetofinal.repository.pedido.PedidoRepository;
import br.com.raroacademy.projetofinal.service.pedido.PedidoService;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import jakarta.transaction.Transactional;

@SpringBootTest
@Transactional
@AutoConfigureMockMvc(addFilters = false)
public class PedidoTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ComandosDeTipoEquipamento comandosDeTipoEquipamento;

	@Autowired
	private ComandosDeEspecificacao comandosDeEspecificacao;

	@Autowired
	private ComandosDePedido comandosDePedido;

	@Autowired
	private PedidoService pedidoService;

	@Autowired
	private PedidoRepository pedidoRepository;

	@BeforeEach
	void setup() {
		RestAssuredMockMvc.mockMvc(mockMvc);
	}

	@BeforeEach
	void prepararBanco() {
		comandosDeTipoEquipamento.criarTipo(new TipoEquipamentoRequisicaoDTO("Tesoura", 5, 10));
		comandosDeTipoEquipamento.criarTipo(new TipoEquipamentoRequisicaoDTO("Pegavaretas", 1, 3));

		comandosDeEspecificacao.criarEspecificacao(new EspecificacaoRequisicaoDTO("Corte afiado", "300"));
		comandosDeEspecificacao.criarEspecificacao(new EspecificacaoRequisicaoDTO("Quantidade de Grampos", "500"));


		var pedidoDto = comandosDePedido.criarPedidoComUmEquipamentoComPrevisao(LocalDate.of(2050, 1, 10));
		var resposta = pedidoService.solicitarPedido(pedidoDto);
		var equipamento = resposta.equipamentos().get(0);

		var confirmacao = new PedidoConfirmarEquipamentoDTO(
			equipamento.equipamentoId(),
			"SERIE123456",
			LocalDate.of(2050, 1, 20)
		);

		pedidoService.confirmarEquipamento(confirmacao); 
	}

	@Test
	void deveCriarPedido() {
		var pedidoDto = comandosDePedido.criarPedidoComUmEquipamento();

		RestAssuredMockMvc.given().contentType("application/json").body(pedidoDto).when().post("/pedidos").then()
				.statusCode(201);
	}

	@Test
	void deveRetornarErroAoCriarPedidoComTipoOuEspecificacaoInexistente() throws Exception {
		String json = comandosDePedido.criarPedidoInvalido();

		mockMvc.perform(post("/pedidos").contentType(APPLICATION_JSON).content(json)).andExpect(status().isNotFound())
				.andReturn();

	}

	@Test
	void deveCriarPedidoComDoisEquipamentos() throws Exception {
		String json = comandosDePedido.criarPedidoCom2EquipamentosJson();

		mockMvc.perform(post("/pedidos").contentType(APPLICATION_JSON).content(json)).andExpect(status().isCreated())
				.andExpect(jsonPath("$.idPedido").exists()).andExpect(jsonPath("$.equipamentos", hasSize(2))).andExpect(
						jsonPath("$.equipamentos[*].modelo", containsInAnyOrder("Tesoura Grande", "Tesoura de unha")));
	}

	@Test
	void deveConfirmarEntregaDeEquipamento() throws Exception {
		var pedidoDto = comandosDePedido.criarPedidoComUmEquipamento();
		var respostaPedido = pedidoService.solicitarPedido(pedidoDto);
		var equipamento = respostaPedido.equipamentos().get(0);

		var json = """
				    {
				        "idEquipamento": %d,
				        "numeroSerie": "SERIE1234567",
				        "dataDevolucao": "2025-01-27"
				    }
				""".formatted(equipamento.equipamentoId());

		mockMvc.perform(patch("/pedidos/confirmar-equipamento").contentType(APPLICATION_JSON).content(json))
				.andExpect(status().isOk()).andExpect(jsonPath("$.numeroSerie").value("SERIE1234567"))
				.andExpect(jsonPath("$.modelo").value("Modelo Teste"))
				.andExpect(jsonPath("$.marca").value("Marca Teste")).andExpect(jsonPath("$.dataAquisicao").exists())
				.andExpect(jsonPath("$.tempoDeUso").value(0)).andExpect(jsonPath("$.status").value("DISPONIVEL"))
				.andExpect(jsonPath("$.tipoEquipamento").value("Tesoura"))
				.andExpect(jsonPath("$.especificacoes[0].descricao").value("Quantidade de Grampos"))
				.andExpect(jsonPath("$.especificacoes[0].valor").value("500"));
	}

	@Test
	void deveListarPedidosPendentesPorDataPrevisaoEntrega() throws Exception {
		LocalDate inicio = LocalDate.now().minusDays(1);
		LocalDate fim = LocalDate.now().plusDays(10);

		prepararPedidosPendentes(inicio, fim);

		mockMvc.perform(get("/pedidos/previsao/pendente").param("inicio", inicio.toString())
				.param("fim", fim.toString()).param("page", "0").param("size", "10").contentType(APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(
						jsonPath("$.totalEquipamentosSolicitados").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)))
				.andExpect(
						jsonPath("$.totalEquipamentosPendentes").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)))
				.andExpect(jsonPath("$.pedidos").isArray())
				.andExpect(jsonPath("$.pedidos[0].equipamentos[0].entregue").value(false))
				.andExpect(jsonPath("$.paginaAtual").value(0));
	}

	@Test
	void deveListarEntreguesNoPeriodo() throws Exception {
		mockMvc.perform(
				get("/pedidos/entregues").param("inicio", "2050-01-01").param("fim", "2050-01-31")
				.param("pagina", "0").param("tamanho", "10").accept(APPLICATION_JSON))
				.andExpect(status().isOk()).andExpect(jsonPath("$.totalEquipamentosEntregues").value(1))
				.andExpect(jsonPath("$.pedidos").isArray());
	}

	private void prepararPedidosPendentes(LocalDate inicio, LocalDate fim) {
		var pedido = comandosDePedido.criarPedidoComUmEquipamentoComPrevisao(inicio.plusDays(1));
		pedidoService.solicitarPedido(pedido);
	}
}
