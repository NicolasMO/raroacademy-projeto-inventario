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

    @Test
    void deveEnviarEmailComSucesso() {
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        emailServico.enviarEmail("destinatario@email.com", "Assunto", "<h1>Corpo</h1>");

        verify(mailSender).send(mimeMessage);
    }
}
