package br.com.raroacademy.projetofinal.usuario;

import br.com.raroacademy.projetofinal.validation.usuario.SenhaForteValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SenhaForteValidatorTest {

    private SenhaForteValidator validator;
    private ConstraintValidatorContext context;

    @BeforeEach
    void setUp() {
        validator = new SenhaForteValidator();
        context = mock(ConstraintValidatorContext.class);

        ConstraintValidatorContext.ConstraintViolationBuilder builder =
                mock(ConstraintValidatorContext.ConstraintViolationBuilder.class);

        when(context.buildConstraintViolationWithTemplate(anyString())).thenReturn(builder);
        when(builder.addConstraintViolation()).thenReturn(context);
    }

    @Test
    void deveRetornarFalsoQuandoSenhaForNula() {
        assertFalse(validator.isValid(null, context));
    }

    @Test
    void deveRetornarFalsoQuandoSenhaForMuitoCurta() {
        assertFalse(validator.isValid("Ab1", context));
    }

    @Test
    void deveRetornarFalsoQuandoSenhaForMuitoLonga() {
        String longa = "A1".repeat(130);
        assertFalse(validator.isValid(longa, context));
    }

    @Test
    void deveRetornarFalsoQuandoSenhaNaoTemMaiuscula() {
        assertFalse(validator.isValid("senha123", context));
    }

    @Test
    void deveRetornarFalsoQuandoSenhaNaoTemNumero() {
        assertFalse(validator.isValid("SenhaForte", context));
    }

    @Test
    void deveRetornarVerdadeiroQuandoSenhaForValida() {
        assertTrue(validator.isValid("SenhaForte1", context));
    }
}
