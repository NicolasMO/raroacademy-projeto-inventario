package br.com.raroacademy.projetofinal.controller.usuario;

import br.com.raroacademy.projetofinal.service.usuario.EmailServico;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/email")
public class EmailControlador {

    @Autowired
    private EmailServico emailServico;

    @PostMapping("/teste")
    public ResponseEntity<String> enviarEmailDeTeste(@RequestParam String destinatario) {
        String assunto = "Teste de envio de e-mail com Spring Boot";
        String corpo = """
                <h2>Olá!</h2>
                <p>Este é um <strong>teste de e-mail</strong> enviado pela aplicação da Raro Academy.</p>
                """;

        emailServico.enviarEmail(destinatario, assunto, corpo);
        return ResponseEntity.ok("E-mail enviado com sucesso para: " + destinatario);
    }
}
