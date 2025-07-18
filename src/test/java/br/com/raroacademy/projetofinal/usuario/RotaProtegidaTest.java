package br.com.raroacademy.projetofinal.usuario;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RotaProtegidaTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveRetornar401SemJwt() throws Exception {
        mockMvc.perform(get("/autenticacao/logout"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveNegarAcessoComJwtInvalido() throws Exception {
        String tokenInvalido = "Bearer token.que.nao.eh.valido";

        mockMvc.perform(get("/usuarios")
                        .header("Authorization", tokenInvalido))
                .andExpect(status().isUnauthorized());
    }
}
