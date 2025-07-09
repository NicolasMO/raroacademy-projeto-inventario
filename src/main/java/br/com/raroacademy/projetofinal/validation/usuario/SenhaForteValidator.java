package br.com.raroacademy.projetofinal.validation.usuario;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class SenhaForteValidator implements ConstraintValidator<SenhaForte, String> {

    @Override
    public boolean isValid(String senha, ConstraintValidatorContext contexto) {
        if (senha == null) return false;

        boolean senhaValida = true;
        contexto.disableDefaultConstraintViolation();

        return senhaValida;
    }
}
