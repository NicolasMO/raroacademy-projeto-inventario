package br.com.raroacademy.projetofinal.usuario;

import br.com.raroacademy.projetofinal.service.usuario.EmailService;
import jakarta.mail.MessagingException;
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
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailService emailService;

    @Test
    void deveEnviarEmailComSucesso() {
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        emailService.enviarEmail("destinatario@email.com", "Assunto", "<h1>Corpo</h1>");

        verify(mailSender).send(mimeMessage);
    }

    @Test
    void deveLancarExcecaoQuandoEmailFalha() {
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        doThrow(new RuntimeException("Erro simulado")).when(mailSender).send(any(MimeMessage.class));

        assertThrows(RuntimeException.class, () -> {
            emailService.enviarEmail("test@email.com", "Assunto", "<p>Corpo</p>");
        });
    }

    @Test
    void deveLancarRuntimeExceptionQuandoMensagemNaoPodeSerMontada() {
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        doAnswer(invocation -> {
            throw new MessagingException("Simulando erro de email");
        }).when(mailSender).send(any(MimeMessage.class));

        assertThrows(RuntimeException.class, () -> {
            emailService.enviarEmail("erro@email.com", "Erro", "<p>fail</p>");
        });
    }
}
