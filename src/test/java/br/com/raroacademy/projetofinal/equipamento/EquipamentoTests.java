package br.com.raroacademy.projetofinal.test.controller;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItems;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoAtualizarDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.equipamento.EquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.especificacao.EspecificacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.especificacao.EspecificacaoRespostaDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.TipoEquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.TipoEquipamentoRespostaDTO;
import br.com.raroacademy.projetofinal.enums.STATUS_EQUIPAMENTO;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import jakarta.transaction.Transactional;

@SpringBootTest
@Transactional
@AutoConfigureMockMvc(addFilters = false)
public class EquipamentoTests {

	@Autowired
	private MockMvc mockMvc;

	@BeforeEach
	void setup() {
		RestAssuredMockMvc.mockMvc(mockMvc);
	}

	@Test
	void deveCadastrarEquipamento() {
		var tipoDto = new TipoEquipamentoRequisicaoDTO("Celular", 5, 10);

		var tipoCriado = RestAssuredMockMvc.given().contentType("application/json").body(tipoDto).when()
				.post("/tipos-equipamentos").then().statusCode(201).extract().as(TipoEquipamentoRespostaDTO.class);

		var especificacaoDto = new EspecificacaoRequisicaoDTO("RAM", "8GB");
		var especificacaoCriada = RestAssuredMockMvc.given().contentType("application/json").body(especificacaoDto)
				.when().post("/especificacoes").then().statusCode(201).extract().as(EspecificacaoRespostaDTO.class);

		var equipamentoDto = new EquipamentoRequisicaoDTO("NUMSERIE123", "Modelo A", "Marca B", LocalDate.now(),
				STATUS_EQUIPAMENTO.DISPONIVEL, tipoCriado.id(), List.of(especificacaoCriada.id()));

		RestAssuredMockMvc.given().contentType("application/json").body(equipamentoDto).when().post("/equipamentos")
				.then().statusCode(201).body("numeroSerie", equalTo("NUMSERIE123")).body("modelo", equalTo("Modelo A"))
				.body("marca", equalTo("Marca B")).body("status", equalTo("DISPONIVEL"));
	}

	@Test
	void naoDeveCadastrarEquipamentoComNumeroDeSerieDuplicado() {
		var tipoDto = new TipoEquipamentoRequisicaoDTO("Notebook", 5, 10);
		var tipoCriado = RestAssuredMockMvc.given().contentType("application/json").body(tipoDto).when()
				.post("/tipos-equipamentos").then().statusCode(201).extract().as(TipoEquipamentoRespostaDTO.class);

		var especificacaoDto = new EspecificacaoRequisicaoDTO("Memória", "8 GB");
		var especificacaoCriada = RestAssuredMockMvc.given().contentType("application/json").body(especificacaoDto)
				.when().post("/especificacoes").then().statusCode(201).extract().as(EspecificacaoRespostaDTO.class);

		var numeroSerie = "NUMSERIE123";

		var equipamentoDto = new EquipamentoRequisicaoDTO(numeroSerie, "Modelo Único", "Marca Única", LocalDate.now(),
				STATUS_EQUIPAMENTO.DISPONIVEL, tipoCriado.id(), List.of(especificacaoCriada.id()));

		RestAssuredMockMvc.given().contentType("application/json").body(equipamentoDto).when().post("/equipamentos")
				.then().statusCode(201);

		RestAssuredMockMvc.given().contentType("application/json").body(equipamentoDto).when().post("/equipamentos")
				.then().body("erro", equalTo("Número de série duplicado"))
				.body("detalhes[0]", equalTo("Já existe um equipamento com esse número de série: NUMSERIE123"));
	}

	@Test
	void deveBuscarEquipamentoPorNumeroSerie() {
		var tipoDto = new TipoEquipamentoRequisicaoDTO("Tablet", 8, 15);
		var tipoCriado = RestAssuredMockMvc.given().contentType("application/json").body(tipoDto).when()
				.post("/tipos-equipamentos").then().statusCode(201).extract().as(TipoEquipamentoRespostaDTO.class);

		var especificacaoDto = new EspecificacaoRequisicaoDTO("Tela", "10 polegadas");
		var especificacaoCriada = RestAssuredMockMvc.given().contentType("application/json").body(especificacaoDto)
				.when().post("/especificacoes").then().statusCode(201).extract().as(EspecificacaoRespostaDTO.class);

		var numeroSerie = "SERIE-TAB-001";
		var equipamentoDto = new EquipamentoRequisicaoDTO(numeroSerie, "Galaxy Tab A", "Samsung", LocalDate.now(),
				STATUS_EQUIPAMENTO.DISPONIVEL, tipoCriado.id(), List.of(especificacaoCriada.id()));

		RestAssuredMockMvc.given().contentType("application/json").body(equipamentoDto).when().post("/equipamentos")
				.then().statusCode(201);

		RestAssuredMockMvc.given().when().get("/equipamentos/{numeroSerie}", numeroSerie).then().statusCode(200)
				.body("numeroSerie", equalTo(numeroSerie)).body("modelo", equalTo("Galaxy Tab A"))
				.body("marca", equalTo("Samsung")).body("status", equalTo("DISPONIVEL"))
				.body("tipoEquipamento", equalTo("Tablet")).body("especificacoes.size()", equalTo(1));
	}
	
	@Test
	void deveAtualizarEquipamento() {
	    var tipoCriado = RestAssuredMockMvc.given()
	        .contentType("application/json")
	        .body(new TipoEquipamentoRequisicaoDTO("Notebook", 10, 50))
	        .when().post("/tipos-equipamentos")
	        .then().statusCode(201)
	        .extract().as(TipoEquipamentoRespostaDTO.class);

	    var especificacaoCriada = RestAssuredMockMvc.given()
	        .contentType("application/json")
	        .body(new EspecificacaoRequisicaoDTO("Memória RAM", "8GB"))
	        .when().post("/especificacoes")
	        .then().statusCode(201)
	        .extract().as(EspecificacaoRespostaDTO.class);

	    var equipamentoCriadoDto = new EquipamentoRequisicaoDTO(
	        "NUMSERIE456",
	        "Modelo Inicial",
	        "Marca Inicial",
	        LocalDate.now(),
	        STATUS_EQUIPAMENTO.DISPONIVEL,
	        tipoCriado.id(),
	        List.of(especificacaoCriada.id())
	    );

	    RestAssuredMockMvc.given()
	        .contentType("application/json")
	        .body(equipamentoCriadoDto)
	        .when().post("/equipamentos")
	        .then().statusCode(201);

	    var novoTipo = RestAssuredMockMvc.given()
	        .contentType("application/json")
	        .body(new TipoEquipamentoRequisicaoDTO("Desktop", 7, 30))
	        .when().post("/tipos-equipamentos")
	        .then().statusCode(201)
	        .extract().as(TipoEquipamentoRespostaDTO.class);

	    var novaEspecificacao = RestAssuredMockMvc.given()
	        .contentType("application/json")
	        .body(new EspecificacaoRequisicaoDTO("Armazenamento", "1TB"))
	        .when().post("/especificacoes")
	        .then().statusCode(201)
	        .extract().as(EspecificacaoRespostaDTO.class);

	    var equipamentoAtualizarDto = new EquipamentoAtualizarDTO(
	        "Modelo Atualizado",
	        "Marca Atualizada",
	        novoTipo.id(),
	        STATUS_EQUIPAMENTO.EM_MANUTENCAO,
	        List.of(especificacaoCriada.id(), novaEspecificacao.id())
	    );

	    RestAssuredMockMvc.given()
	        .contentType("application/json")
	        .body(equipamentoAtualizarDto)
	        .when().put("/equipamentos/{numeroSerie}", "NUMSERIE456")
	        .then().statusCode(200)
	        .body("numeroSerie", equalTo("NUMSERIE456"))
	        .body("modelo", equalTo("Modelo Atualizado"))
	        .body("marca", equalTo("Marca Atualizada"))
	        .body("status", equalTo("EM_MANUTENCAO"))
	        .body("tipoEquipamento", equalTo("Desktop"))
	        .body("especificacoes.size()", equalTo(2))
	        .body("especificacoes.descricao", hasItems("Memória RAM", "Armazenamento"))
	        .body("especificacoes.valor", hasItems("8GB", "1TB"));
	}

	@Test
	void deveDeletarEquipamento() {
	    var tipoCriado = RestAssuredMockMvc.given()
	        .contentType("application/json")
	        .body(new TipoEquipamentoRequisicaoDTO("Monitor", 5, 10))
	        .when().post("/tipos-equipamentos")
	        .then().statusCode(201)
	        .extract().as(TipoEquipamentoRespostaDTO.class);

	    var especificacaoCriada = RestAssuredMockMvc.given()
	        .contentType("application/json")
	        .body(new EspecificacaoRequisicaoDTO("Resolução", "1920x1080"))
	        .when().post("/especificacoes")
	        .then().statusCode(201)
	        .extract().as(EspecificacaoRespostaDTO.class);

	    var numeroSerie = "NUMSERIEDEL123";
	    var equipamentoDto = new EquipamentoRequisicaoDTO(
	        numeroSerie,
	        "Modelo X",
	        "Marca Y",
	        LocalDate.now(),
	        STATUS_EQUIPAMENTO.DISPONIVEL,
	        tipoCriado.id(),
	        List.of(especificacaoCriada.id())
	    );

	    RestAssuredMockMvc.given()
	        .contentType("application/json")
	        .body(equipamentoDto)
	        .when().post("/equipamentos")
	        .then().statusCode(201);

	    RestAssuredMockMvc.given()
	        .when().delete("/equipamentos/{numeroSerie}", numeroSerie)
	        .then().statusCode(204);

	    RestAssuredMockMvc.given()
	        .when().get("/equipamentos/{numeroSerie}", numeroSerie)
	        .then().statusCode(404);
	}

}
