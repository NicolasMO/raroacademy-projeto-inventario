package br.com.raroacademy.projetofinal.usuario;

import br.com.raroacademy.projetofinal.dto.response.ApiErroResposta;
import br.com.raroacademy.projetofinal.exception.usuario.TokenInvalidoException;
import br.com.raroacademy.projetofinal.model.usuario.Usuario;
import br.com.raroacademy.projetofinal.repository.usuario.UsuarioRepositorio;
import br.com.raroacademy.projetofinal.security.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RotaProtegidaTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Autowired
    private ObjectMapper objectMapper;

    private String tokenValido;

    @BeforeEach
    void setUp() {
        Usuario usuario = new Usuario();
        usuario.setEmail("usuario@teste.com");
        usuario.setSenha("123456");

        usuarioRepositorio.deleteAll();
        usuarioRepositorio.save(usuario);

        tokenValido = jwtService.gerarToken(usuario.getEmail());
    }

    @Test
    void deveRetornar401SemJwt() throws Exception {
        mockMvc.perform(get("/autenticacao/logout")).andExpect(status().isUnauthorized());
    }

    @Test
    void devePermitirAcessoComJwtValido() throws Exception {
        mockMvc.perform(post("/autenticacao/logout").header("Authorization", "Bearer " + tokenValido)).andExpect(status().isOk());
    }

    @Test
    void deveLancarExcecaoQuandoTokenForInvalido() {
        String tokenInvalido = "token.falso.invalido";

        TokenInvalidoException exception = assertThrows(
                TokenInvalidoException.class,
                () -> jwtService.validarToken(tokenInvalido)
        );

        assertEquals("Token JWT inválido ou malformado.", exception.getMessage());
    }

    @Test
    void deveRetornar401ComMensagemClaraQuandoTokenForInvalido() throws Exception {
        String tokenInvalido = "Bearer token.falso.invalido";

        mockMvc.perform(get("/autenticacao/logout")
                        .header("Authorization", tokenInvalido))
                .andExpect(status().isUnauthorized())
                .andExpect(result -> {
                    String json = result.getResponse().getContentAsString();
                    ApiErroResposta erro = objectMapper.readValue(json, ApiErroResposta.class);
                    assertEquals(401, erro.getStatus());
                    assertEquals("Token inválido", erro.getErro());
                    assertEquals("Token JWT inválido ou malformado.", erro.getDetalhes().get(0));
                });
    }
}
