package com.api.mecanica.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class PlacaValidator implements ConstraintValidator<Placa, String> {

    private static final Pattern PLACA = Pattern.compile("[A-Z]{3}\\d[A-Z0-9]\\d{2}");

    public static String normalizar(String placa) {
        return placa == null ? null : placa.replaceAll("[\\s-]", "").toUpperCase();
    }

    public static boolean valida(String placa) {
        String p = normalizar(placa);
        return p != null && PLACA.matcher(p).matches();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || value.isBlank() || valida(value);
    }
}
