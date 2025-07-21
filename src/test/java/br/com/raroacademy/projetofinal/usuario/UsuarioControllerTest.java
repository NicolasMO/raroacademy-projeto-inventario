package br.com.raroacademy.projetofinal.usuario;

import br.com.raroacademy.projetofinal.dto.usuario.LoginRequisicaoDTO;
import br.com.raroacademy.projetofinal.dto.usuario.UsuarioRequisicaoDTO;
import br.com.raroacademy.projetofinal.enums.TipoToken;
import br.com.raroacademy.projetofinal.model.usuario.TokenUsuario;
import br.com.raroacademy.projetofinal.model.usuario.Usuario;
import br.com.raroacademy.projetofinal.repository.usuario.TokenUsuarioRepository;
import br.com.raroacademy.projetofinal.repository.usuario.UsuarioRepository;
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

import java.time.LocalDateTime;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TokenUsuarioRepository tokenUsuarioRepository;

    @BeforeEach
    void limparBanco() {
        usuarioRepository.deleteAll();
    }

    @Test
    void deveRetornarTokenQuandoLoginForValido() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("joao@email.com");
        usuario.setSenha(passwordEncoder.encode("SenhaForte1"));
        usuario.setAtivo(true);
        usuarioRepository.save(usuario);

        LoginRequisicaoDTO dados = new LoginRequisicaoDTO("joao@email.com", "SenhaForte1");

        mockMvc.perform(post("/autenticacao/login")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(dados)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.tokenJwt").exists());
    }

    @Test
    void deveRetornar401QuandoSenhaIncorreta() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("joao@email.com");
        usuario.setSenha(passwordEncoder.encode("SenhaCorreta"));
        usuario.setAtivo(true);
        usuarioRepository.save(usuario);

        LoginRequisicaoDTO dados = new LoginRequisicaoDTO("joao@email.com", "senhaErrada");

        mockMvc.perform(post("/autenticacao/login")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(dados)))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRetornar403QuandoUsuarioNaoConfirmado() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("joao@email.com");
        usuario.setSenha(passwordEncoder.encode("SenhaForte1"));
        usuario.setAtivo(false);
        usuarioRepository.save(usuario);

        LoginRequisicaoDTO dados = new LoginRequisicaoDTO("joao@email.com", "SenhaForte1");

        mockMvc.perform(post("/autenticacao/login")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(dados)))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.tokenJwt").value("Conta ainda não confirmada."));
    }

    @Test
    void deveRetornar400QuandoSenhaForFraca() throws Exception {
        UsuarioRequisicaoDTO dto = new UsuarioRequisicaoDTO("Ana", "ana@email.com", "123");

        mockMvc.perform(post("/usuarios").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(dto))).andExpect(status().isBadRequest());
    }

    @Test
    void deveEnviarEmailRecuperacaoSenhaComEmailValido() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("maria@email.com");
        usuario.setNome("Maria");
        usuario.setSenha(passwordEncoder.encode("SenhaForte1"));
        usuario.setAtivo(true);
        usuarioRepository.save(usuario);

        String json = """
            {"email": "maria@email.com"}
        """;

        mockMvc.perform(post("/usuarios/esqueci-senha").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isOk());
    }

    @Test
    void deveRetornar404QuandoEmailNaoExistirNaRecuperacao() throws Exception {
        String json = """
            {"email": "naoexiste@email.com"}
        """;

        mockMvc.perform(post("/usuarios/esqueci-senha").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void deveAtualizarUsuarioComDadosValidos() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("atualizar@email.com");
        usuario.setNome("Antigo");
        usuario.setSenha(passwordEncoder.encode("SenhaForte1"));
        usuario.setAtivo(true);
        usuario = usuarioRepository.save(usuario);

        String json = """
        {
            "nome": "Atualizado",
            "email": "atualizar@email.com",
            "senha": "SenhaForte1"
        }
        """;

        mockMvc.perform(put("/usuarios/" + usuario.getId())
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Atualizado"));
    }

    @Test
    void deveListarTodosUsuarios() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("listar@email.com");
        usuario.setNome("Listar");
        usuario.setSenha(passwordEncoder.encode("SenhaForte1"));
        usuario.setAtivo(true);
        usuarioRepository.save(usuario);

        mockMvc.perform(get("/usuarios")).andExpect(status().isOk()).andExpect(jsonPath("$[0].email").value("listar@email.com"));
    }

    @Test
    void deveRetornar400QuandoCamposObrigatoriosFaltarem() throws Exception {
        String json = "{}";

        mockMvc.perform(post("/usuarios").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void deveDeletarUsuarioEBuscarDepoisRetorna404() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("deletar@email.com");
        usuario.setNome("ParaDeletar");
        usuario.setSenha(passwordEncoder.encode("SenhaForte1"));
        usuario.setAtivo(true);
        usuarioRepository.save(usuario);

        mockMvc.perform(delete("/usuarios/" + usuario.getId()).with(csrf())).andExpect(status().isOk());
        mockMvc.perform(get("/usuarios/" + usuario.getId())).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void deveBuscarUsuarioPorIdComSucesso() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("buscar@email.com");
        usuario.setNome("Buscar Teste");
        usuario.setSenha(passwordEncoder.encode("SenhaForte1"));
        usuario.setAtivo(true);
        usuario = usuarioRepository.save(usuario);

        mockMvc.perform(get("/usuarios/" + usuario.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("buscar@email.com"))
            .andExpect(jsonPath("$.nome").value("Buscar Teste"));
    }

    @Test
    @WithMockUser
    void deveRedefinirSenhaComTokenValido() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("senha@email.com");
        usuario.setNome("Redefinir");
        usuario.setSenha(passwordEncoder.encode("SenhaAntiga1"));
        usuario.setAtivo(true);
        usuario = usuarioRepository.save(usuario);

        TokenUsuario token = new TokenUsuario();
        token.setUsuario(usuario);
        token.setToken("token-redefinir");
        token.setTipo(TipoToken.RECUPERACAO_SENHA);
        token.setUtilizado(false);
        token.setDataExpiracao(LocalDateTime.now().plusHours(1));
        tokenUsuarioRepository.save(token);

        String json = """
            {
                "token": "token-redefinir",
                "novaSenha": "SenhaNova1"
            }
        """;

        mockMvc.perform(post("/usuarios/redefinir-senha")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andExpect(status().isOk())
            .andExpect(content().string("Senha redefinida com sucesso."));
    }

    @Test
    @WithMockUser
    void deveRetornar400QuandoTokenDeConfirmacaoForInvalido() throws Exception {
        mockMvc.perform(get("/usuarios/confirmar")
            .param("token", "token-invalido"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detalhes").value("Token inválido"));
    }

    @Test
    @WithMockUser
    void deveRetornar400QuandoTokenJaUtilizado() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("usado@email.com");
        usuario.setNome("Token Usado");
        usuario.setSenha(passwordEncoder.encode("SenhaForte1"));
        usuario.setAtivo(false);
        usuario = usuarioRepository.save(usuario);

        TokenUsuario token = new TokenUsuario();
        token.setUsuario(usuario);
        token.setToken("token-usado");
        token.setTipo(TipoToken.CONFIRMACAO_CADASTRO);
        token.setUtilizado(true);
        token.setDataExpiracao(LocalDateTime.now().plusHours(1));
        tokenUsuarioRepository.save(token);

        mockMvc.perform(get("/usuarios/confirmar")
            .param("token", "token-usado"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detalhes").value("Token expirado ou já utilizado"));
    }

    @Test
    @WithMockUser
    void deveRetornar400QuandoTokenDeConfirmacaoEstiverExpirado() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("expirado@email.com");
        usuario.setNome("Expira");
        usuario.setSenha(passwordEncoder.encode("SenhaForte1"));
        usuario.setAtivo(false);
        usuario = usuarioRepository.save(usuario);

        TokenUsuario token = new TokenUsuario();
        token.setUsuario(usuario);
        token.setToken("token-expirado");
        token.setTipo(TipoToken.CONFIRMACAO_CADASTRO);
        token.setUtilizado(false);
        token.setDataExpiracao(LocalDateTime.now().minusMinutes(1));
        tokenUsuarioRepository.save(token);

        mockMvc.perform(get("/usuarios/confirmar")
            .param("token", "token-expirado"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detalhes").value("Token expirado ou já utilizado"));
    }

    @Test
    @WithMockUser
    void deveRetornar404AoAtualizarUsuarioInexistente() throws Exception {
        String json = """
        {
            "nome": "Novo Nome",
            "email": "naoexiste@email.com",
            "senha": "SenhaForte1"
        }
        """;

        mockMvc.perform(put("/usuarios/999999")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void deveRetornar400QuandoTokenRedefinicaoEstiverExpirado() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("expirado@email.com");
        usuario.setNome("Expirado");
        usuario.setSenha(passwordEncoder.encode("SenhaForte1"));
        usuario.setAtivo(true);
        usuario = usuarioRepository.save(usuario);

        TokenUsuario token = new TokenUsuario();
        token.setUsuario(usuario);
        token.setToken("token-expirado");
        token.setTipo(TipoToken.RECUPERACAO_SENHA);
        token.setUtilizado(false);
        token.setDataExpiracao(LocalDateTime.now().minusHours(1));
        tokenUsuarioRepository.save(token);

        String json = """
        {
            "token": "token-expirado",
            "novaSenha": "SenhaNova1"
        }
        """;

        mockMvc.perform(post("/usuarios/redefinir-senha")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detalhes").value("Token expirado ou já utilizado"));
    }

    @Test
    @WithMockUser
    void deveRetornar404AoTentarDeletarUsuarioInexistente() throws Exception {
        mockMvc.perform(delete("/usuarios/999999").with(csrf())).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void deveRetornar400QuandoCamposRedefinirSenhaEstiveremInvalidos() throws Exception {
        String json = "{}";

        mockMvc.perform(post("/usuarios/redefinir-senha")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andExpect(status().isBadRequest());
    }

    @Test
    void deveCriarUsuarioComDadosValidos() throws Exception {
        String json = """
        {
            "nome": "Novo Usuário",
            "email": "novo@email.com",
            "senha": "SenhaForte1"
        }
        """;

        mockMvc.perform(post("/usuarios")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.email").value("novo@email.com"))
            .andExpect(jsonPath("$.nome").value("Novo Usuário"));
    }

    @Test
    void deveListarMultiplosUsuarios() throws Exception {
        Usuario usuario1 = new Usuario();
        usuario1.setNome("Usuario Um");
        usuario1.setEmail("um@email.com");
        usuario1.setSenha(passwordEncoder.encode("SenhaForte1"));
        usuario1.setAtivo(true);

        Usuario usuario2 = new Usuario();
        usuario2.setNome("Usuario Dois");
        usuario2.setEmail("dois@email.com");
        usuario2.setSenha(passwordEncoder.encode("SenhaForte2"));
        usuario2.setAtivo(true);

        usuarioRepository.save(usuario1);
        usuarioRepository.save(usuario2);

        mockMvc.perform(get("/usuarios")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @WithMockUser
    void deveRetornar400QuandoTokenConfirmacaoNaoExistir() throws Exception {
        mockMvc.perform(get("/usuarios/confirmar")
                        .param("token", "inexistente"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes").value("Token inválido"));
    }

    @Test
    @WithMockUser
    void deveRetornar400AoAtualizarComDadosInvalidos() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("teste@email.com");
        usuario.setNome("Teste");
        usuario.setSenha(passwordEncoder.encode("SenhaForte1"));
        usuario.setAtivo(true);
        usuario = usuarioRepository.save(usuario);

        String json = """
            {
                "nome": "",
                "email": "emailinvalido",
                "senha": "123"
            }
        """;

        mockMvc.perform(put("/usuarios/" + usuario.getId())
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoHouverUsuarios() throws Exception {
        mockMvc.perform(get("/usuarios")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void deveRetornar400QuandoEmailForInvalido() throws Exception {
        UsuarioRequisicaoDTO dto = new UsuarioRequisicaoDTO("Ana", "email-invalido", "SenhaForte1");

        mockMvc.perform(post("/usuarios")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void deveRetornar404AoBuscarUsuarioInexistente() throws Exception {
        mockMvc.perform(get("/usuarios/999999")).andExpect(status().isNotFound());
    }

    @Test
    void deveRetornar401AoDeletarUsuarioSemAutenticacao() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("semAuth@email.com");
        usuario.setNome("Teste");
        usuario.setSenha(passwordEncoder.encode("SenhaForte1"));
        usuario.setAtivo(true);
        usuario = usuarioRepository.save(usuario);

        mockMvc.perform(delete("/usuarios/" + usuario.getId()).with(csrf())).andExpect(status().isUnauthorized());
    }

    @Test
    void deveRetornar401AoAtualizarUsuarioSemAutenticacao() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("semAuthAtualiza@email.com");
        usuario.setNome("SemAuth");
        usuario.setSenha(passwordEncoder.encode("SenhaForte1"));
        usuario.setAtivo(true);
        usuario = usuarioRepository.save(usuario);

        String json = """
        {
            "nome": "Novo Nome",
            "email": "semAuthAtualiza@email.com",
            "senha": "SenhaForte1"
        }
        """;

        mockMvc.perform(put("/usuarios/" + usuario.getId())
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void deveConfirmarCadastroComTokenValido() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("confirmar@email.com");
        usuario.setNome("Confirmar");
        usuario.setSenha(passwordEncoder.encode("SenhaForte1"));
        usuario.setAtivo(false);
        usuario = usuarioRepository.save(usuario);

        TokenUsuario token = new TokenUsuario();
        token.setUsuario(usuario);
        token.setToken("token-confirmar");
        token.setTipo(TipoToken.CONFIRMACAO_CADASTRO);
        token.setUtilizado(false);
        token.setDataExpiracao(LocalDateTime.now().plusHours(1));
        tokenUsuarioRepository.save(token);

        mockMvc.perform(get("/usuarios/confirmar")
            .param("token", "token-confirmar"))
            .andExpect(status().isOk())
            .andExpect(content().string("Cadastro confirmado com sucesso."));
    }

    @Test
    void deveRetornar400QuandoEmailJaEstiverCadastrado() throws Exception {
        Usuario usuarioExistente = new Usuario();
        usuarioExistente.setNome("João");
        usuarioExistente.setEmail("joao@email.com");
        usuarioExistente.setSenha(passwordEncoder.encode("SenhaForte1"));
        usuarioExistente.setAtivo(true);
        usuarioRepository.save(usuarioExistente);

        UsuarioRequisicaoDTO dto = new UsuarioRequisicaoDTO("Outro João", "joao@email.com", "SenhaForte1");

        mockMvc.perform(post("/usuarios")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.erro").value("Email já cadastrado"))
            .andExpect(jsonPath("$.detalhes").value("Informe um e-mail diferente"));
    }

    @Test
    @WithMockUser
    void deveRetornar400QuandoSenhaRepetidaNaRedefinicao() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("repetida@email.com");
        usuario.setNome("Senha Repetida");
        usuario.setSenha(passwordEncoder.encode("SenhaForte1"));
        usuario.setAtivo(true);
        usuario = usuarioRepository.save(usuario);

        TokenUsuario token = new TokenUsuario();
        token.setUsuario(usuario);
        token.setToken("token-repetida");
        token.setTipo(TipoToken.RECUPERACAO_SENHA);
        token.setUtilizado(false);
        token.setDataExpiracao(LocalDateTime.now().plusHours(1));
        tokenUsuarioRepository.save(token);

        String json = """
            {
                "token": "token-repetida",
                "novaSenha": "SenhaForte1"
            }
        """;

        mockMvc.perform(post("/usuarios/redefinir-senha")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.erro").value("Senha inválida"))
            .andExpect(jsonPath("$.detalhes").value("Escolha uma senha diferente da anterior."));
    }

    @Test
    void deveReenviarConfirmacaoQuandoUsuarioNaoConfirmado() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("naoconfirmado@email.com");
        usuario.setNome("Usuário Não Confirmado");
        usuario.setSenha(passwordEncoder.encode("SenhaForte1"));
        usuario.setAtivo(false);
        usuarioRepository.save(usuario);

        String json = """
        {
            "email": "naoconfirmado@email.com"
        }
    """;

        mockMvc.perform(post("/usuarios/reenvio-confirmacao")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(content().string("Novo e-mail de confirmação enviado com sucesso."));
    }

    @Test
    void deveRetornar400QuandoUsuarioJaEstiverConfirmado() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("confirmado@email.com");
        usuario.setNome("Usuário Confirmado");
        usuario.setSenha(passwordEncoder.encode("SenhaForte1"));
        usuario.setAtivo(true);
        usuarioRepository.save(usuario);

        String json = """
        {
            "email": "confirmado@email.com"
        }
    """;

        mockMvc.perform(post("/usuarios/reenvio-confirmacao")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes").value("Este usuário já está com o cadastro confirmado."));
    }
}
