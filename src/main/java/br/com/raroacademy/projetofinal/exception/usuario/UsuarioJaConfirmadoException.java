package br.com.raroacademy.projetofinal.exception.usuario;

public class UsuarioJaConfirmadoException extends RuntimeException {
    public UsuarioJaConfirmadoException(String mensagem) {
        super(mensagem);
    }
}
