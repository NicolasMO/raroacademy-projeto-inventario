package br.com.raroacademy.projetofinal.usuario;

import br.com.raroacademy.projetofinal.dto.usuario.UsuarioRequisicaoDTO;
import br.com.raroacademy.projetofinal.enums.TipoToken;
import br.com.raroacademy.projetofinal.exception.usuario.*;
import br.com.raroacademy.projetofinal.model.usuario.TokenUsuario;
import br.com.raroacademy.projetofinal.model.usuario.Usuario;
import br.com.raroacademy.projetofinal.repository.usuario.TokenUsuarioRepository;
import br.com.raroacademy.projetofinal.repository.usuario.UsuarioRepositorio;
import br.com.raroacademy.projetofinal.service.usuario.EmailServico;
import br.com.raroacademy.projetofinal.service.usuario.UsuarioServico;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.eq;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepositorio usuarioRepositorio;

    @Mock
    private TokenUsuarioRepository tokenUsuarioRepository;

    @Mock
    private EmailServico emailServico;

    @Mock
    private PasswordEncoder codificador;

    @InjectMocks
    private UsuarioServico usuarioService;

    @Test
    void deveLancarExcecaoQuandoEmailJaCadastrado() {

        var dto = new UsuarioRequisicaoDTO("João", "joao@email.com", "SenhaForte1");

        when(usuarioRepositorio.findByEmail(dto.email())).thenReturn(Optional.of(new Usuario()));

        assertThrows(EmailJaCadastradoException.class, () -> {
            usuarioService.criarDTO(dto);
        });
    }

    @Test
    void deveCriarUsuarioComSucesso() {
        var dto = new UsuarioRequisicaoDTO("Joice", "novo@email.com", "SenhaForte1");

        when(usuarioRepositorio.findByEmail(dto.email())).thenReturn(Optional.empty());
        when(usuarioRepositorio.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Usuario resultado = usuarioService.criarDTO(dto);

        assertEquals(dto.email(), resultado.getEmail());
        assertFalse(resultado.isAtivo());
        verify(tokenUsuarioRepository).save(any(TokenUsuario.class));
        verify(emailServico).enviarEmail(eq(dto.email()), anyString(), contains("Confirmação de Cadastro"));
    }

    @Test
    void deveEnviarEmailRecuperacaoSenha() {
        Usuario usuario = new Usuario();
        usuario.setEmail("joice@email.com");
        usuario.setNome("Joice");
        usuario.setSenha("senhaCodificada");

        when(usuarioRepositorio.findByEmail("joice@email.com")).thenReturn(Optional.of(usuario));

        usuarioService.solicitarRecuperacaoSenha("joice@email.com");

        verify(emailServico).enviarEmail(
                eq("joice@email.com"),
                eq("Recupere sua senha"),
                anyString()
        );
    }

    @Test
    void deveConfirmarCadastroComTokenValido() {
        Usuario usuario = new Usuario();
        usuario.setAtivo(false);

        TokenUsuario token = new TokenUsuario("token123", LocalDateTime.now().plusHours(1), TipoToken.CONFIRMACAO_CADASTRO, usuario);
        token.setUtilizado(false);

        when(tokenUsuarioRepository.findByToken("token123")).thenReturn(Optional.of(token));

        usuarioService.confirmarCadastro("token123");

        assertTrue(usuario.isAtivo());
        assertTrue(token.isUtilizado());
        verify(usuarioRepositorio).save(usuario);
        verify(tokenUsuarioRepository).save(token);
    }

    @Test
    void deveLancarExcecaoQuandoNovaSenhaIgualASenhaAtual() {

        Usuario usuario = new Usuario();
        usuario.setSenha("senhaAntigaCriptografada");

        TokenUsuario token = new TokenUsuario("token123", LocalDateTime.now().plusHours(1), TipoToken.RECUPERACAO_SENHA, usuario);
        token.setUtilizado(false);

        when(tokenUsuarioRepository.findByToken("token123")).thenReturn(Optional.of(token));
        when(codificador.matches("NovaSenha123", "senhaAntigaCriptografada")).thenReturn(true);

        assertThrows(SenhaRepetidaException.class, () -> {
            usuarioService.redefinirSenha("token123", "NovaSenha123");
        });

        verify(usuarioRepositorio, never()).save(any());
        verify(tokenUsuarioRepository, never()).save(any());
    }

    @Test
    void deveRedefinirSenhaComSucesso() {
        Usuario usuario = new Usuario();
        usuario.setSenha("senhaAntigaCriptografada");

        TokenUsuario token = new TokenUsuario("token123", LocalDateTime.now().plusHours(1), TipoToken.RECUPERACAO_SENHA, usuario);
        token.setUtilizado(false);

        when(tokenUsuarioRepository.findByToken("token123")).thenReturn(Optional.of(token));
        when(codificador.matches("NovaSenha123", usuario.getSenha())).thenReturn(false);
        when(codificador.encode("NovaSenha123")).thenReturn("novaSenhaCriptografada");

        usuarioService.redefinirSenha("token123", "NovaSenha123");

        assertTrue(token.isUtilizado());
        assertEquals("novaSenhaCriptografada", usuario.getSenha());
        verify(usuarioRepositorio).save(usuario);
        verify(tokenUsuarioRepository).save(token);
    }

    @Test
    void deveListarTodosUsuarios() {
        Usuario usuario1 = new Usuario();
        usuario1.setNome("João");

        Usuario usuario2 = new Usuario();
        usuario2.setNome("Maria");

        when(usuarioRepositorio.findAll()).thenReturn(List.of(usuario1, usuario2));

        List<Usuario> resultado = usuarioService.listarTodos();

        assertEquals(2, resultado.size());
        assertEquals("João", resultado.get(0).getNome());
        assertEquals("Maria", resultado.get(1).getNome());
        verify(usuarioRepositorio).findAll();
    }

    @Test
    void deveAtualizarUsuarioComSucesso() {
        Long id = 1L;
        Usuario usuarioExistente = new Usuario();
        usuarioExistente.setId(id);
        usuarioExistente.setNome("Antigo");
        usuarioExistente.setEmail("antigo@email.com");
        usuarioExistente.setSenha("senhaAntiga");

        UsuarioRequisicaoDTO dto = new UsuarioRequisicaoDTO("Novo Nome", "novo@email.com", "NovaSenha123");

        when(usuarioRepositorio.findById(id)).thenReturn(Optional.of(usuarioExistente));
        when(codificador.encode(dto.senha())).thenReturn("novaSenhaCodificada");
        when(usuarioRepositorio.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Usuario atualizado = usuarioService.atualizar(id, dto);

        assertEquals("Novo Nome", atualizado.getNome());
        assertEquals("novo@email.com", atualizado.getEmail());
        assertEquals("novaSenhaCodificada", atualizado.getSenha());

        verify(usuarioRepositorio).findById(id);
        verify(usuarioRepositorio).save(usuarioExistente);
    }

    @Test
    void deveDeletarUsuarioComSucesso() {
        Long id = 1L;

        when(usuarioRepositorio.existsById(id)).thenReturn(true);

        usuarioService.deletar(id);

        verify(usuarioRepositorio).deleteById(id);
    }

    @Test
    void deveLancarExcecaoAoDeletarUsuarioInexistente() {
        Long id = 999L;

        when(usuarioRepositorio.existsById(id)).thenReturn(false);

        assertThrows(UsuarioNaoEncontradoException.class, () -> {
            usuarioService.deletar(id);
        });

        verify(usuarioRepositorio, never()).deleteById(id);
    }

    @Test
    void deveBuscarUsuarioPorIdComSucesso() {
        Long id = 1L;
        Usuario usuario = new Usuario();
        usuario.setId(id);

        when(usuarioRepositorio.findById(id)).thenReturn(Optional.of(usuario));

        Usuario resultado = usuarioService.buscarPorId(id);

        assertNotNull(resultado);
        assertEquals(id, resultado.getId());
    }

    @Test
    void deveLancarExcecaoQuandoUsuarioNaoEncontradoPorId() {
        Long id = 999L;

        when(usuarioRepositorio.findById(id)).thenReturn(Optional.empty());

        assertThrows(UsuarioNaoEncontradoException.class, () -> {
            usuarioService.buscarPorId(id);
        });
    }

    @Test
    void deveLancarExcecaoAoAtualizarUsuarioInexistente() {
        Long id = 999L;
        var dto = new UsuarioRequisicaoDTO("Nome", "email@email.com", "Senha123");

        when(usuarioRepositorio.findById(id)).thenReturn(Optional.empty());

        assertThrows(UsuarioNaoEncontradoException.class, () -> {
            usuarioService.atualizar(id, dto);
        });
    }

    @Test
    void deveLancarExcecaoQuandoTokenExpiradoOuUtilizado() {
        Usuario usuario = new Usuario();
        TokenUsuario token = new TokenUsuario("token123", LocalDateTime.now().minusHours(1), TipoToken.CONFIRMACAO_CADASTRO, usuario);
        token.setUtilizado(false);

        when(tokenUsuarioRepository.findByToken("token123")).thenReturn(Optional.of(token));

        assertThrows(TokenExpiradoOuUtilizadoException.class, () -> {
            usuarioService.confirmarCadastro("token123");
        });
    }

    @Test
    void deveLancarExcecaoQuandoTokenNaoEncontradoNaConfirmacao() {
        when(tokenUsuarioRepository.findByToken("invalido")).thenReturn(Optional.empty());

        assertThrows(TokenInvalidoException.class, () -> {
            usuarioService.confirmarCadastro("invalido");
        });
    }

    @Test
    void deveLancarExcecaoQuandoTipoTokenInvalidoParaConfirmacao() {
        Usuario usuario = new Usuario();
        TokenUsuario token = new TokenUsuario("token123", LocalDateTime.now().plusHours(1), TipoToken.RECUPERACAO_SENHA, usuario);
        token.setUtilizado(false);

        when(tokenUsuarioRepository.findByToken("token123")).thenReturn(Optional.of(token));

        assertThrows(RuntimeException.class, () -> {
            usuarioService.confirmarCadastro("token123");
        });
    }

    @Test
    void deveLancarExcecaoQuandoTokenExpiradoAoConfirmarCadastro() {
        Usuario usuario = new Usuario();
        TokenUsuario token = new TokenUsuario(
                "tokenExpirado",
                LocalDateTime.now().minusHours(1),
                TipoToken.CONFIRMACAO_CADASTRO,
                usuario
        );
        token.setUtilizado(false);

        when(tokenUsuarioRepository.findByToken("tokenExpirado")).thenReturn(Optional.of(token));

        assertThrows(RuntimeException.class, () -> {
            usuarioService.confirmarCadastro("tokenExpirado");
        });

        verify(usuarioRepositorio, never()).save(any());
        verify(tokenUsuarioRepository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoQuandoTokenJaUtilizado() {
        Usuario usuario = new Usuario();
        TokenUsuario token = new TokenUsuario("token123", LocalDateTime.now().plusHours(1), TipoToken.CONFIRMACAO_CADASTRO, usuario);
        token.setUtilizado(true);

        when(tokenUsuarioRepository.findByToken("token123")).thenReturn(Optional.of(token));

        assertThrows(RuntimeException.class, () -> {
            usuarioService.confirmarCadastro("token123");
        });

        verify(usuarioRepositorio, never()).save(any());
    }

    @Test
    void deveLancarExcecaoQuandoTokenNaoEncontrado() {
        when(tokenUsuarioRepository.findByToken("tokenInexistente")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            usuarioService.confirmarCadastro("tokenInexistente");
        });

        verify(usuarioRepositorio, never()).save(any());
    }

    @Test
    void deveLancarExcecaoQuandoTipoTokenInvalidoParaRedefinicao() {
        Usuario usuario = new Usuario();
        usuario.setSenha("senhaAntigaCriptografada");

        TokenUsuario token = new TokenUsuario(
                "token123",
                LocalDateTime.now().plusHours(1),
                TipoToken.CONFIRMACAO_CADASTRO,
                usuario
        );
        token.setUtilizado(false);

        when(tokenUsuarioRepository.findByToken("token123")).thenReturn(Optional.of(token));

        assertThrows(RuntimeException.class, () -> {
            usuarioService.redefinirSenha("token123", "NovaSenha123");
        });

        verify(usuarioRepositorio, never()).save(any());
        verify(tokenUsuarioRepository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoQuandoTokenRedefinicaoNaoExiste() {
        String tokenInvalido = "tokenInvalido";

        when(tokenUsuarioRepository.findByToken(tokenInvalido)).thenReturn(Optional.empty());

        assertThrows(TokenInvalidoException.class, () -> {
            usuarioService.redefinirSenha(tokenInvalido, "NovaSenha123");
        });

        verify(usuarioRepositorio, never()).save(any());
        verify(tokenUsuarioRepository, never()).save(any());
    }
}


