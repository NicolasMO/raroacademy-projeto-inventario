package br.com.raroacademy.projetofinal.usuario;

import br.com.raroacademy.projetofinal.config.usuario.ServicoDetalhesDoUsuario;
import br.com.raroacademy.projetofinal.repository.usuario.UsuarioRepositorio;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ServicoDetalhesDoUsuarioTest {

    @Mock
    private UsuarioRepositorio usuarioRepositorio;

    @InjectMocks
    private ServicoDetalhesDoUsuario servicoDetalhesDoUsuario;

}
