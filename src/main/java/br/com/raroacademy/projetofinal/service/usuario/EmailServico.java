package br.com.raroacademy.projetofinal.service.usuario;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServico {

    private final JavaMailSender mailSender;

    public EmailServico(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }
}
