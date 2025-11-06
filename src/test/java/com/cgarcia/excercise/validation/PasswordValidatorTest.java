package com.cgarcia.excercise.validation;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PasswordValidatorTest {

    private PasswordValidator validator;
    private ConstraintValidatorContext context;
    private ConstraintValidatorContext.ConstraintViolationBuilder builder;

    @BeforeEach
    void setup() {
        validator = new PasswordValidator();

        // Mock del context
        context = mock(ConstraintValidatorContext.class);
        builder = mock(ConstraintValidatorContext.ConstraintViolationBuilder.class);

        when(context.buildConstraintViolationWithTemplate(anyString())).thenReturn(builder);

        // Inyectamos el regex como en properties
        ReflectionTestUtils.setField(validator,
                "passwordRegex",
                "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)[A-Za-z\\d@$!%*?&]{8,}$");
    }

    // 1. Contraseña válida
    @Test
    void testValidPassword() {
        boolean result = validator.isValid("Password1", context);
        assertTrue(result);
        verify(context, never()).buildConstraintViolationWithTemplate(anyString());
    }

    // 2. Contraseña inválida (muy corta)
    @Test
    void testInvalidPasswordTooShort() {
        boolean result = validator.isValid("Ab1", context);

        assertFalse(result);
        verify(context).disableDefaultConstraintViolation();
        verify(context).buildConstraintViolationWithTemplate(
                "Contraseña inválida. Formato esperado: mínimo 8 caracteres, con al menos una mayúscula, una minúscula y un número"
        );
    }

    // 3. Contraseña inválida (sin mayúscula)
    @Test
    void testInvalidPasswordNoUppercase() {
        boolean result = validator.isValid("password1", context);

        assertFalse(result);
        verify(context).disableDefaultConstraintViolation();
    }

    // 4. Null o vacío → inválido
    @Test
    void testNullPassword() {
        boolean result = validator.isValid(null, context);

        assertFalse(result);
        verify(context).disableDefaultConstraintViolation();
    }

    @Test
    void testBlankPassword() {
        boolean result = validator.isValid("", context);

        assertFalse(result);
        verify(context).disableDefaultConstraintViolation();
    }
}
