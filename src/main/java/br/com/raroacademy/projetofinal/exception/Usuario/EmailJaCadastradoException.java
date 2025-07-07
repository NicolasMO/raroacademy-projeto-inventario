package br.com.raroacademy.projetofinal.exception.Usuario;


public class EmailJaCadastradoException extends RuntimeException {
    public EmailJaCadastradoException(String mensagem) {
        super(mensagem);
    }
}
