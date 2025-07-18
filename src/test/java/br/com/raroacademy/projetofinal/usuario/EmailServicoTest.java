package br.com.raroacademy.projetofinal.usuario;

import br.com.raroacademy.projetofinal.service.usuario.EmailServico;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServicoTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailServico emailServico;
    
}
