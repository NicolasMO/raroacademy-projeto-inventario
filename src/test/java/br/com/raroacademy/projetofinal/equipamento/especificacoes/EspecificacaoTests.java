package br.com.raroacademy.projetofinal.equipamento.especificacoes;

import static org.hamcrest.Matchers.equalTo;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import br.com.raroacademy.projetofinal.dto.equipamento.especificacao.EspecificacaoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.especificacao.EspecificacaoRespostaDTO;
import br.com.raroacademy.projetofinal.repository.equipamento.EspecificacaoRepository;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import jakarta.transaction.Transactional;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
public class EspecificacaoTests {
	
	@Autowired
    private MockMvc mockMvc;

	@Autowired
	private EspecificacaoRepository especificacaoRepository;

	@AfterEach
	void limparBanco() {
	    especificacaoRepository.deleteAll();
	}
	
    @BeforeEach
    void setup() {
        RestAssuredMockMvc.mockMvc(mockMvc);
    }
    
    @Test
    void deveCriarEspecificacao() {
        var dto = new EspecificacaoRequisicaoDTO("Armazenamento", "500GB");

        RestAssuredMockMvc
            .given()
                .contentType("application/json")
                .body(dto)
            .when()
                .post("/especificacoes")
            .then()
                .statusCode(201)
                .body("descricao", equalTo("Armazenamento"))
                .body("valor", equalTo("500GB"));
    }
    
    @Test
    void naoDeveCadastrarEspecificacaoComChaveDescricaoEValorExistentes() {
    	var dto = new EspecificacaoRequisicaoDTO("Armazenamento", "500GB");
    	
        RestAssuredMockMvc
            .given()
                .contentType("application/json")
                .body(dto)
            .when()
                .post("/especificacoes")
            .then()
                .statusCode(201);

        RestAssuredMockMvc
            .given()
                .contentType("application/json")
                .body(dto)
            .when()
                .post("/especificacoes")
            .then()
                .statusCode(400)
                .body("erro", equalTo("Especificação duplicada"))
                .body("detalhes[0]", equalTo("Especificação já cadastrada."));
    }
    
    @Test
    void deveBuscarEspecificacaoPorId() {
        var dtoCriacao = new EspecificacaoRequisicaoDTO("Processador", "Intel i7");

        var especificacaoCriada = RestAssuredMockMvc.given()
            .contentType("application/json")
            .body(dtoCriacao)
            .when()
            .post("/especificacoes")
            .then()
            .statusCode(201)
            .extract()
            .as(EspecificacaoRespostaDTO.class);

        RestAssuredMockMvc.given()
            .contentType("application/json")
            .when()
            .get("/especificacoes/{id}", especificacaoCriada.id().toString())
            .then()
            .statusCode(200)
            .body("descricao", equalTo("Processador"))
            .body("valor", equalTo("Intel i7"));
    }

    @Test
    void deveAlterarEspecificacao() {
        var dtoCriacao = new EspecificacaoRequisicaoDTO("Armazenamento", "12GB");

        var criada = RestAssuredMockMvc.given()
            .contentType("application/json")
            .body(dtoCriacao)
            .when()
            .post("/especificacoes")
            .then()
            .statusCode(201)
            .extract()
            .as(EspecificacaoRespostaDTO.class);

        var dtoAtualizado = new EspecificacaoRequisicaoDTO("Memória RAM", "12 GB");

        RestAssuredMockMvc.given()
            .contentType("application/json")
            .body(dtoAtualizado)
            .when()
            .put("/especificacoes/{id}", criada.id().toString())
            .then()
            .statusCode(200)
            .body("descricao", equalTo("Memória RAM"))
            .body("valor", equalTo("12 GB"));
    }

    @Test
    void deveDeletarEspecificacao() {
        var dtoCriacao = new EspecificacaoRequisicaoDTO("Processador", "Intel i5");

        var criada = RestAssuredMockMvc.given()
            .contentType("application/json")
            .body(dtoCriacao)
            .when()
            .post("/especificacoes")
            .then()
            .statusCode(201)
            .extract()
            .as(EspecificacaoRespostaDTO.class);

        RestAssuredMockMvc.given()
            .contentType("application/json")
            .when()
            .delete("/especificacoes/{id}", criada.id().toString())
            .then()
            .statusCode(204);

        RestAssuredMockMvc.given()
            .contentType("application/json")
            .when()
            .get("/especificacoes/{id}", criada.id().toString())
            .then()
            .statusCode(404);
    }

}
