package br.com.raroacademy.projetofinal.exception.usuario;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ManipuladorExcecoes {

    @ExceptionHandler(br.com.raroacademy.projetofinal.exception.usuario.UsuarioNaoEncontradoException.class)
    public ResponseEntity<String> tratarUsuarioNaoEncontrado(br.com.raroacademy.projetofinal.exception.usuario.UsuarioNaoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(br.com.raroacademy.projetofinal.exception.usuario.EmailJaCadastradoException.class)
    public ResponseEntity<String> tratarEmailJaCadastrado(br.com.raroacademy.projetofinal.exception.usuario.EmailJaCadastradoException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> tratarOutrasExcecoes(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erro interno: " + ex.getMessage());
    }
}