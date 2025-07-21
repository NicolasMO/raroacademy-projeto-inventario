package br.com.raroacademy.projetofinal.colaborador;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Date;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
//import org.junit.jupiter.api.extension.MediaType;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import br.com.raroacademy.projetofinal.dto.colaborador.ColaboradorRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.colaborador.EnderecoRequisicaoDTO;
import br.com.raroacademy.projetofinal.model.colaborador.Colaborador;
import br.com.raroacademy.projetofinal.repository.colaborador.ColaboradorRepository;
import jakarta.transaction.Transactional;


@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
class ColaboradorControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ColaboradorRepository colaboradorRepository;

    private EnderecoRequisicaoDTO buildEnderecoDTO() {
        return new EnderecoRequisicaoDTO(
                "70200-001",
                "Residencial",
                "SQN 204 Bloco A",
                "Asa Norte",
                "DF",
                "Distrito Federal",
                "Centro-Oeste"
        );
    }
    private ColaboradorRequisicaoDTO buildColaboradorDTO() {
        return new ColaboradorRequisicaoDTO(
                "Maicon Oliveira",
                "maicon1.oliveira@email.com",
                "78727232042",
                "Desenvolvedor Back End",
                "(61) 99999-1234",
                buildEnderecoDTO(),
                Date.valueOf("2024-07-15"),
                Date.valueOf("2025-07-15")
        );
    }

    @Test
    void deveCriarColaboradorComSucesso() throws Exception {
        ColaboradorRequisicaoDTO dto = buildColaboradorDTO();

        mockMvc.perform(post("/colaborador")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mensagem").value("Colaborador criado com sucesso!"));
    }


    @Test
    void deveRetornarColaboradoresPaginados() throws Exception {
        mockMvc.perform(get("/colaborador?pagina=0&tamanho=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").exists());
    }

    @Test
    void deveDeletarColaboradorPorId() throws Exception {
        Colaborador colaborador = new Colaborador();
        colaborador.setNome("Maicon Oliveira");
        colaborador.setCpf("12345678901");
        colaborador.setEmail("maicon.oliveira@email.com");
        colaborador.setCargo("Back-End");
        colaborador.setTelefone("(61) 99999-1234");
        colaborador.setDataAdmissao(Date.valueOf("2024-07-15"));
        colaborador.setDataDemissao(Date.valueOf("2025-07-15"));
        colaborador.setStatusAtivo(true);

        colaboradorRepository.save(colaborador);

        Long idGerado = colaborador.getId();

        mockMvc.perform(delete("/colaborador/{id}", idGerado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem").value("Colaborador excluído com sucesso!"));
    }


    @Test
    void deveBuscarColaboradorPorId() throws Exception {
        Colaborador colaborador = new Colaborador();
        colaborador.setNome("Maicon Oliveira");
        colaborador.setCpf("12345678901");
        colaborador.setEmail("maicon@email.com");
        colaborador.setCargo("Dev");
        colaborador.setStatusAtivo(true);
        colaborador.setDataAdmissao(Date.valueOf("2024-07-15"));
        colaborador.setDataDemissao(Date.valueOf("2025-07-15"));
        colaborador.setTelefone("(61) 99999-0000");

        colaboradorRepository.save(colaborador);
        Long id = colaborador.getId();

        mockMvc.perform(get("/colaborador/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Maicon Oliveira"));
    }

    @Test
    void deveRetornarColaboradoresInativos() throws Exception {
        mockMvc.perform(get("/colaborador/inativos?pagina=0&tamanho=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").exists());
    }

    @Test
    void deveRetornarNovasContratacoes() throws Exception {
        mockMvc.perform(get("/colaborador/novas-contratacoes?pagina=0&tamanho=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").exists());
    }

}