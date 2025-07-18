package br.com.raroacademy.projetofinal.usuario;

import br.com.raroacademy.projetofinal.repository.usuario.TokenUsuarioRepository;
import br.com.raroacademy.projetofinal.repository.usuario.UsuarioRepositorio;
import br.com.raroacademy.projetofinal.service.usuario.EmailServico;
import br.com.raroacademy.projetofinal.service.usuario.UsuarioServico;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;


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

}


