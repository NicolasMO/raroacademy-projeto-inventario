package br.com.raroacademy.projetofinal.equipamento.tipoequipamento;

import static org.hamcrest.Matchers.equalTo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.AtualizarTipoEquipamentoEstoqueMinimoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.TipoEquipamentoRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.equipamento.tipoEquipamento.TipoEquipamentoRespostaDTO;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import jakarta.transaction.Transactional;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
public class TipoEquipamentoTests {

	@Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        RestAssuredMockMvc.mockMvc(mockMvc);
    }

    @Test
    void deveCriarTipoEquipamento() {
        var dto = new TipoEquipamentoRequisicaoDTO("Grampeador", 5, 10);

        RestAssuredMockMvc
            .given()
                .contentType("application/json")
                .body(dto)
            .when()
                .post("/tipos-equipamentos")
            .then()
                .statusCode(201)
                .body("nome", equalTo("Grampeador"));
    }
    
    @Test
    void naoDeveCadastrarTipoEquipamentoComNomeExistente() {
        var dto = new TipoEquipamentoRequisicaoDTO("Grampeador", 5, 10);

        RestAssuredMockMvc
            .given()
                .contentType("application/json")
                .body(dto)
            .when()
                .post("/tipos-equipamentos")
            .then()
                .statusCode(201);

        RestAssuredMockMvc
            .given()
                .contentType("application/json")
                .body(dto)
            .when()
                .post("/tipos-equipamentos")
            .then()
                .statusCode(400)
                .body("erro", equalTo("Tipo de equipamento duplicado"))
                .body("detalhes[0]", equalTo("Grampeador")) ;
    }
    
    
    @Test
    void deveAlterarTipoEquipamento() {
        var dtoCriacao = new TipoEquipamentoRequisicaoDTO("Celular", 5, 10);
        var respostaCriacao = RestAssuredMockMvc
            .given()
                .contentType("application/json")
                .body(dtoCriacao)
            .when()
                .post("/tipos-equipamentos")
            .then()
                .statusCode(201)
                .extract()
                .as(TipoEquipamentoRespostaDTO.class);

        var dtoAtualizado = new TipoEquipamentoRequisicaoDTO("Grampeador", 7, 15);

        RestAssuredMockMvc
            .given()
                .contentType("application/json")
                .body(dtoAtualizado)
            .when()
                .put("/tipos-equipamentos/{id}", respostaCriacao.id().toString())
            .then()
                .statusCode(201)
                .body("nome", equalTo("Grampeador"))
                .body("tempoConfiguracao", equalTo(7))
                .body("estoqueMinimo", equalTo(15));
    }
  
    
    @Test
    void deveAlterarEstoqueMinimo() {
        var dtoCriacao = new TipoEquipamentoRequisicaoDTO("Celular", 5, 10);

        var tipoCriado = RestAssuredMockMvc
            .given()
                .contentType("application/json")
                .body(dtoCriacao)
            .when()
                .post("/tipos-equipamentos")
            .then()
                .statusCode(201)
                .extract()
                .as(TipoEquipamentoRespostaDTO.class);

        var estoqueValido = new AtualizarTipoEquipamentoEstoqueMinimoDTO(25);

        RestAssuredMockMvc
            .given()
                .contentType("application/json")
                .body(estoqueValido)
            .when()
                .patch("/tipos-equipamentos/{id}/estoque-minimo", tipoCriado.id().toString())
            .then()
                .statusCode(202)
                .body("estoqueMinimo", equalTo(estoqueValido.estoqueMinimo()));
    }

    @Test
    void naoDeveAlterarEstoqueParaMenorQue0() {
        var dtoCriacao = new TipoEquipamentoRequisicaoDTO("Celular", 5, 10);

        var tipoCriado = RestAssuredMockMvc
            .given()
                .contentType("application/json")
                .body(dtoCriacao)
            .when()
                .post("/tipos-equipamentos")
            .then()
                .statusCode(201)
                .extract()
                .as(TipoEquipamentoRespostaDTO.class);

        var estoqueInvalido = new AtualizarTipoEquipamentoEstoqueMinimoDTO(-2);

        RestAssuredMockMvc
            .given()
                .contentType("application/json")
                .body(estoqueInvalido)
            .when()
                .patch("/tipos-equipamentos/{id}/estoque-minimo", tipoCriado.id().toString())
            .then()
                .statusCode(400);
    }

    @Test
    void deveDeletarTipoEquipamento() {
        var dtoCriacao = new TipoEquipamentoRequisicaoDTO("Celular", 5, 10);

        var tipoCriado = RestAssuredMockMvc
            .given()
                .contentType("application/json")
                .body(dtoCriacao)
            .when()
                .post("/tipos-equipamentos")
            .then()
                .statusCode(201)
                .extract()
                .as(TipoEquipamentoRespostaDTO.class);

        RestAssuredMockMvc
            .given()
                .contentType("application/json")
            .when()
                .delete("/tipos-equipamentos/{id}", tipoCriado.id().toString())
            .then()
                .statusCode(204);
        
        RestAssuredMockMvc
            .given()
                .contentType("application/json")
            .when()
                .get("/tipos-equipamentos/{id}", tipoCriado.id().toString())
            .then()
                .statusCode(404);
    }
}
