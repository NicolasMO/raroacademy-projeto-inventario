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
        return ResponseEntity.ok("E-mail enviado com sucesso para: " + destinatario);
    }
}
