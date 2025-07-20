package br.com.raroacademy.projetofinal.exception.colaborador;

public class EmailDuplicadoException extends RuntimeException {
    public EmailDuplicadoException(String email) {
        super("O E-mail já está sendo utilizado.");
    }
}
