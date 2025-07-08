package br.com.raroacademy.projetofinal.exception.usuario;

import br.com.raroacademy.projetofinal.dto.erro.ApiErroResposta;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Collections;

@RestControllerAdvice
public class ManipuladorExcecoes {

    @ExceptionHandler(UsuarioNaoEncontradoException.class)
    public ResponseEntity<ApiErroResposta> tratarUsuarioNaoEncontrado(UsuarioNaoEncontradoException ex) {
        ApiErroResposta resposta = new ApiErroResposta(
                HttpStatus.NOT_FOUND.value(),
                "Usuário não encontrado",
                ex.getMessage(),
                null
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(resposta);
    }

        @ExceptionHandler(EmailJaCadastradoException.class)
        public ResponseEntity<ApiErroResposta> tratarEmailJaCadastrado(EmailJaCadastradoException ex) {
            ApiErroResposta resposta = new ApiErroResposta(
                    HttpStatus.BAD_REQUEST.value(),
                    "Email já cadastrado",
                    ex.getMessage(),
                    Collections.singletonList("Informe um e-mail diferente")
            );
            return ResponseEntity.badRequest().body(resposta);
        }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> tratarOutrasExcecoes(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erro interno: " + ex.getMessage());
    }
}