package br.com.raroacademy.projetofinal.pedido;

import static org.hamcrest.CoreMatchers.anyOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import br.com.raroacademy.projetofinal.dto.equipamento.especificacao.EspecificacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.especificacao.EspecificacaoRespostaDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.TipoEquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.TipoEquipamentoRespostaDTO;
import br.com.raroacademy.projetofinal.dto.pedido.EquipamentoPedidoDTO;
import br.com.raroacademy.projetofinal.dto.pedido.EquipamentoPedidoEspecificacaoDTO;
import br.com.raroacademy.projetofinal.dto.pedido.PedidoRequisicaoDTO;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import jakarta.transaction.Transactional;


@SpringBootTest
@Transactional
@AutoConfigureMockMvc(addFilters = false)
public class PedidoTests {

	@Autowired
	private MockMvc mockMvc;

	@BeforeEach
	void setup() {
		RestAssuredMockMvc.mockMvc(mockMvc);
	}

	@Test
	void deveCriarPedido() {
		var tipoDto = new TipoEquipamentoRequisicaoDTO("Grampeador", 2, 5);
		var tipoCriado = RestAssuredMockMvc.given().contentType("application/json").body(tipoDto).when()
				.post("/tipos-equipamentos").then().statusCode(201).extract().as(TipoEquipamentoRespostaDTO.class);

		var especDto = new EspecificacaoRequisicaoDTO("Quantidade de Grampos", "500");
		var especCriada = RestAssuredMockMvc.given().contentType("application/json").body(especDto).when()
				.post("/especificacoes").then().statusCode(201).extract().as(EspecificacaoRespostaDTO.class);

		var especEquipamentoDto = new EquipamentoPedidoEspecificacaoDTO(especCriada.descricao(), especCriada.valor());

		var equipamentoPedidoDto = new EquipamentoPedidoDTO(null,
				"Grampeador Max",
				"Grampeiro",
				tipoCriado.nome(),
				false,
				List.of(especEquipamentoDto)
		);

		var pedidoDto = new PedidoRequisicaoDTO(LocalDate.now(), List.of(equipamentoPedidoDto));

		RestAssuredMockMvc.given().contentType("application/json").body(pedidoDto).when().post("/pedidos").then()
				.statusCode(200).body(equalTo("Entrega solicitada com sucesso!"));
	}
	
	@Test
	void deveRetornarErroAoCriarPedidoComTipoOuEspecificacaoInexistente() throws Exception  {
	    String json = """
	    {
	      "dataSolicitacao": "2025-07-18",
	      "equipamentos": [
	        {
	          "modelo": "Modelo Falso",
	          "marca": "Marca Falsa",
	          "tipoEquipamento": "Tipo Inexistente",
	          "entregue": false,
	          "especificacoes": [
	            {
	              "descricao": "Especificação Inexistente",
	              "valor": "999"
	            }
	          ]
	        }
	      ]
	    }
	    """;

	    mockMvc.perform(post("/pedidos")
	            .contentType(APPLICATION_JSON)
	            .content(json))
	            .andExpect(status().isNotFound())
	            .andReturn();

	}
}
