package br.com.raroacademy.projetofinal.exception.colaborador;

public class CpfDuplicadoException extends RuntimeException {
    public CpfDuplicadoException(String cpf) {
        super("O CPF já está sendo utilizado.");
    }
}

