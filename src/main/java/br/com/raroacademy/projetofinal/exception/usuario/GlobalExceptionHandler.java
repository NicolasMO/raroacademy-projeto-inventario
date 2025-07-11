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
                .map(e -> e.getDefaultMessage())
                .collect(Collectors.toList());

        ApiErroResposta resposta = new ApiErroResposta(
                HttpStatus.BAD_REQUEST.value(),
                "Requisição inválida",
                "Ocorreram erros nos dados enviados",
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

    @ExceptionHandler(TokenInvalidoException.class)
    public ResponseEntity<ApiErroResposta> tratarTokenInvalido(TokenInvalidoException ex) {
        ApiErroResposta resposta = new ApiErroResposta(
                HttpStatus.BAD_REQUEST.value(),
                "Token inválido",
                ex.getMessage(),
                null
        );
        return ResponseEntity.badRequest().body(resposta);
    }

    @ExceptionHandler(TokenExpiradoOuUtilizadoException.class)
    public ResponseEntity<ApiErroResposta> tratarTokenExpirado(TokenExpiradoOuUtilizadoException ex) {
        ApiErroResposta resposta = new ApiErroResposta(
                HttpStatus.BAD_REQUEST.value(),
                "Token expirado ou já utilizado",
                ex.getMessage(),
                null
        );
        return ResponseEntity.badRequest().body(resposta);
    }

    @ExceptionHandler(SenhaRepetidaException.class)
    public ResponseEntity<ApiErroResposta> tratarSenhaRepetida(SenhaRepetidaException ex) {
        ApiErroResposta resposta = new ApiErroResposta(
                HttpStatus.BAD_REQUEST.value(),
                "Senha inválida",
                ex.getMessage(),
                List.of("Escolha uma senha diferente da anterior.")
        );
        return ResponseEntity.badRequest().body(resposta);
    }

}