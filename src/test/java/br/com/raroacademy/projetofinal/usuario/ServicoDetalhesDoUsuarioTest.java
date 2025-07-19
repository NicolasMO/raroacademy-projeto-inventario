package br.com.raroacademy.projetofinal.usuario;

import br.com.raroacademy.projetofinal.config.usuario.ServicoDetalhesDoUsuario;
import br.com.raroacademy.projetofinal.model.usuario.Usuario;
import br.com.raroacademy.projetofinal.repository.usuario.UsuarioRepositorio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicoDetalhesDoUsuarioTest {

    @Mock
    private UsuarioRepositorio usuarioRepositorio;

    @InjectMocks
    private ServicoDetalhesDoUsuario servicoDetalhesDoUsuario;

    @Test
    void deveRetornarUserDetailsQuandoEmailExistir() {
        Usuario usuario = new Usuario();
        usuario.setEmail("teste@email.com");
        usuario.setSenha("senhaCriptografada");

        when(usuarioRepositorio.findByEmail("teste@email.com")).thenReturn(Optional.of(usuario));

        UserDetails userDetails = servicoDetalhesDoUsuario.loadUserByUsername("teste@email.com");

        assertEquals("teste@email.com", userDetails.getUsername());
        assertEquals("senhaCriptografada", userDetails.getPassword());
        assertTrue(userDetails.getAuthorities().stream().anyMatch(auth -> auth.getAuthority().equals("ROLE_USUARIO")));
    }

    @Test
    void deveLancarUsernameNotFoundExceptionQuandoUsuarioNaoForEncontrado() {
        String emailInexistente = "naoexiste@email.com";
        when(usuarioRepositorio.findByEmail(emailInexistente)).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> servicoDetalhesDoUsuario.loadUserByUsername(emailInexistente)
        );

        assertEquals("Usuário com e-mail '" + emailInexistente + "' não encontrado.", exception.getMessage());
    }
}