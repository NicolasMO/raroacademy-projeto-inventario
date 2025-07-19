package br.com.raroacademy.projetofinal.usuario;

import br.com.raroacademy.projetofinal.dto.usuario.LoginRequisicaoDTO;
import br.com.raroacademy.projetofinal.model.usuario.Usuario;
import br.com.raroacademy.projetofinal.repository.usuario.UsuarioRepositorio;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class AutenticacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void limparBanco() {
        usuarioRepositorio.deleteAll();
    }

    @Test
    void deveRetornar200QuandoLoginForValido() throws Exception {

        Usuario usuario = new Usuario();
        usuario.setNome("Joice");
        usuario.setEmail("joice@email.com");
        usuario.setSenha(passwordEncoder.encode("SenhaForte1"));
        usuario.setAtivo(true);
        usuarioRepositorio.save(usuario);

        LoginRequisicaoDTO login = new LoginRequisicaoDTO("joice@email.com", "SenhaForte1");

        mockMvc.perform(post("/autenticacao/login").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(login))).andExpect(status().isOk());
    }

    @Test
    void deveRetornar401QuandoSenhaEstiverIncorreta() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setNome("Joice");
        usuario.setEmail("joice@email.com");
        usuario.setSenha(passwordEncoder.encode("SenhaCorreta"));
        usuario.setAtivo(true);
        usuarioRepositorio.save(usuario);

        LoginRequisicaoDTO login = new LoginRequisicaoDTO("joice@email.com", "SenhaErrada");

        mockMvc.perform(post("/autenticacao/login").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(login))).andExpect(status().isUnauthorized());
    }

    @Test
    void deveRetornar401QuandoEmailNaoExistir() throws Exception {
        LoginRequisicaoDTO login = new LoginRequisicaoDTO("inexistente@email.com", "SenhaForte1");

        mockMvc.perform(post("/autenticacao/login").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(login))).andExpect(status().isUnauthorized());
    }

    @Test
    void deveRetornar403QuandoUsuarioNaoConfirmado() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setNome("Joice");
        usuario.setEmail("joice@email.com");
        usuario.setSenha(passwordEncoder.encode("SenhaForte1"));
        usuario.setAtivo(false);
        usuarioRepositorio.save(usuario);

        LoginRequisicaoDTO login = new LoginRequisicaoDTO("joice@email.com", "SenhaForte1");

        mockMvc.perform(post("/autenticacao/login").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(login))).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser
    void deveRealizarLogoutComSucesso() throws Exception {
        mockMvc.perform(post("/autenticacao/logout")).andExpect(status().isOk());
    }
}
