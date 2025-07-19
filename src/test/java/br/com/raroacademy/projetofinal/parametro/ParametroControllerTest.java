package br.com.raroacademy.projetofinal.parametro;

import br.com.raroacademy.projetofinal.dto.parametro.ParametroDTO;
import br.com.raroacademy.projetofinal.dto.parametro.TempoEnvioRegiaoDTO;
import br.com.raroacademy.projetofinal.model.equipamento.TipoEquipamento;
import br.com.raroacademy.projetofinal.repository.alocacao.AlocacaoRepository;
import br.com.raroacademy.projetofinal.repository.alocacao.EquipamentoAlocadoRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.EquipamentoRepository;
import br.com.raroacademy.projetofinal.repository.equipamento.TipoEquipamentoRepository;
import br.com.raroacademy.projetofinal.repository.parametro.ParametroRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class ParametroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ParametroRepository parametroRepository;

    @Autowired
    private TipoEquipamentoRepository tipoEquipamentoRepository;

    @Autowired
    private EquipamentoAlocadoRepository equipamentoAlocadoRepository;

    @Autowired
    private AlocacaoRepository alocacaoRepository;

    @Autowired
    private EquipamentoRepository equipamentoRepository;

    private TipoEquipamento tipoEquipamento;

    @BeforeEach
    void setup() {
        tipoEquipamento = tipoEquipamentoRepository.findAll().stream().findFirst().orElseGet(() -> {
            TipoEquipamento novo = new TipoEquipamento();
            novo.setNome("Notebook");
            return tipoEquipamentoRepository.save(novo);
        });
    }

    private ParametroDTO criarParametroDTO() {
        List<TempoEnvioRegiaoDTO> tempos = List.of(new TempoEnvioRegiaoDTO("Sudeste", 3));
        return new ParametroDTO(7, 14, 2.0, tempos, tipoEquipamento.getId());
    }

    @Test
    @WithMockUser
    void deveCriarParametroComDadosValidos() throws Exception {
        ParametroDTO dto = criarParametroDTO();

        mockMvc.perform(post("/parametros").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(dto))).andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void deveListarParametros() throws Exception {
        int quantidadeAntes = parametroRepository.findAll().size();

        ParametroDTO dto = criarParametroDTO();

        mockMvc.perform(post("/parametros")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/parametros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(quantidadeAntes + 1));
    }

    @Test
    @WithMockUser
    void deveAtualizarParametro() throws Exception {
        ParametroDTO dto = criarParametroDTO();
        mockMvc.perform(post("/parametros").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(dto))).andExpect(status().isOk());
        Long id = parametroRepository.findAll().getFirst().getId();

        List<TempoEnvioRegiaoDTO> tempos = List.of(new TempoEnvioRegiaoDTO("Sul", 5));
        ParametroDTO dtoAtualizado = new ParametroDTO(10, 20, 1.5, tempos, tipoEquipamento.getId());

        mockMvc.perform(put("/parametros/" + id).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(dtoAtualizado))).andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void deveDeletarParametro() throws Exception {
        ParametroDTO dto = criarParametroDTO();

        mockMvc.perform(post("/parametros")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        Long id = parametroRepository.findAll().getLast().getId();

        mockMvc.perform(delete("/parametros/" + id).with(csrf())).andExpect(status().isOk());
        mockMvc.perform(get("/parametros")).andExpect(status().isOk()).andExpect(jsonPath("$[?(@.id == %d)]".formatted(id)).doesNotExist());
    }

    @Test
    @WithMockUser
    void deveRetornar400AoAtualizarParametroInexistente() throws Exception {
        ParametroDTO dto = criarParametroDTO();

        mockMvc.perform(put("/parametros/999999").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(dto))).andExpect(status().isBadRequest());
    }


    @Test
    @WithMockUser
    void deveRetornar400AoDeletarParametroInexistente() throws Exception {
        mockMvc.perform(delete("/parametros/999999").with(csrf())).andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void deveRetornar404QuandoCriarParametroComTipoEquipamentoInvalido() throws Exception {
        List<TempoEnvioRegiaoDTO> tempos = List.of(new TempoEnvioRegiaoDTO("Sul", 4));
        ParametroDTO dto = new ParametroDTO(5, 10, 1.0, tempos, 999L);

        mockMvc.perform(post("/parametros").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(dto))).andExpect(status().isNotFound());
    }
}
