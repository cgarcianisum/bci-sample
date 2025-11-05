package com.cgarcia.excercise.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class PasswordValidator implements ConstraintValidator<ValidPassword, String> {

    @Value("${app.validation.password-regex}")
    private String passwordRegex;

    private Pattern pattern;

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        if (password == null || password.isBlank()) {
            buildMessage(context);
            return false;
        }

        if (pattern == null && passwordRegex != null) {
            pattern = Pattern.compile(passwordRegex);
        }

        boolean valid = pattern != null && pattern.matcher(password).matches();
        if (!valid) {
            buildMessage(context);
        }

        return valid;
    }

    private void buildMessage(ConstraintValidatorContext context) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(
                "Contraseña inválida. Formato esperado: mínimo 8 caracteres, con al menos una mayúscula, una minúscula y un número"
        ).addConstraintViolation();
    }
}
