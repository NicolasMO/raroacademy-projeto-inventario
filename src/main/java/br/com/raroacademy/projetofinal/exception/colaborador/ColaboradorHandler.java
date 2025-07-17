package br.com.raroacademy.projetofinal.exception.colaborador;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@ComponentScan
@RestControllerAdvice(basePackages = "br.com.raroacademy.projetofinal")
public class ColaboradorHandler {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleViolacaoUnica(DataIntegrityViolationException ex) {
        String mensagemErro = extrairMensagemDeDuplicidade(ex);
        String detalheBruto = Optional.ofNullable(ex.getRootCause()).map(Throwable::getMessage).orElse("");

        Map<String, Object> corpo = Map.of(
                "status", 400,
                "erro", "Violação de regra de integridade",
                "mensagem", mensagemErro,
                "detalhes", List.of(detalheBruto),
                "timestamp", LocalDateTime.now()
        );

        return ResponseEntity.badRequest().body(corpo);
    }




    // 💣 Erros genéricos não capturados
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleErroGenerico(Exception ex) {
        Throwable causa = ex.getCause();
        if (causa instanceof DataIntegrityViolationException) {
            return handleViolacaoUnica((DataIntegrityViolationException) causa);
        }

        Map<String, Object> corpo = Map.of(
                "status", 500,
                "erro", "Erro interno",
                "mensagem", ex.getMessage(),
                "timestamp", LocalDateTime.now()
        );

        return ResponseEntity.status(500).body(corpo);
    }

    // 🧠 Método auxiliar para extrair mensagens específicas de violação
    private String extrairMensagemDeDuplicidade(DataIntegrityViolationException ex) {
        String mensagemRaiz = Optional.ofNullable(ex.getRootCause())
                .map(Throwable::getMessage)
                .orElse("")
                .toLowerCase();

        if (mensagemRaiz.contains("colaborador_email_key")) return "Este e-mail já está em uso.";
        if (mensagemRaiz.contains("colaborador_cpf_key")) return "Este CPF já está cadastrado.";
        if (mensagemRaiz.contains("constraint") || mensagemRaiz.contains("duplicate")) return "Violação de dados: valor duplicado.";

        return "Erro de integridade referencial. Verifique os dados enviados.";
    }
    @ExceptionHandler(org.springframework.transaction.TransactionSystemException.class)
    public ResponseEntity<Map<String, Object>> handleTransacao(TransactionSystemException ex) {
        Throwable causa = ex.getCause();
        if (causa instanceof DataIntegrityViolationException) {
            return handleViolacaoUnica((DataIntegrityViolationException) causa);
        }

        Map<String, Object> corpo = Map.of(
                "status", 500,
                "erro", "Erro interno",
                "mensagem", causa != null ? causa.getMessage() : ex.getMessage(),
                "timestamp", LocalDateTime.now()
        );

        return ResponseEntity.status(500).body(corpo);
    }
}