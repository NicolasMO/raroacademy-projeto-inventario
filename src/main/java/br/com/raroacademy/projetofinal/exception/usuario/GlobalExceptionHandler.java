package br.com.raroacademy.projetofinal.exception.usuario;

import br.com.raroacademy.projetofinal.dto.response.ApiErroResposta;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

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

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErroResposta> tratarValidacoes(MethodArgumentNotValidException ex) {
        List<String> erros = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.toList());

        ApiErroResposta resposta = new ApiErroResposta(
                HttpStatus.BAD_REQUEST.value(),
                "Erro de validação",
                "Campos inválidos detectados",
                erros
        );

        return ResponseEntity.badRequest().body(resposta);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErroResposta> tratarErrosGerais(Exception ex) {
        ApiErroResposta resposta = new ApiErroResposta(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Erro interno",
                "Ocorreu um erro inesperado",
                Collections.singletonList(ex.getMessage())
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(resposta);
    }
}