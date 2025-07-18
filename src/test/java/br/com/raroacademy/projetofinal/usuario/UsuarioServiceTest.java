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
        // Arrange
        var dto = new UsuarioRequisicaoDTO("Joice", "joice@email.com", "SenhaForte1");
        when(usuarioRepositorio.findByEmail(dto.email())).thenReturn(Optional.of(new Usuario()));

        // Act & Assert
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
}


