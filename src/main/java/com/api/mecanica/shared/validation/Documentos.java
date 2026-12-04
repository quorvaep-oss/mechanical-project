package com.api.mecanica.shared.validation;

import java.util.regex.Pattern;

/**
 * Validação e normalização de CPF e CNPJ.
 * Suporta o CNPJ alfanumérico (Receita Federal, a partir de julho/2026):
 * 12 caracteres [A-Z0-9] + 2 dígitos verificadores numéricos.
 */
public final class Documentos {

    private static final Pattern CPF = Pattern.compile("\\d{11}");
    private static final Pattern CNPJ = Pattern.compile("[A-Z0-9]{12}\\d{2}");

    private Documentos() {
    }

    /** Remove pontuação e espaços e coloca em maiúsculas. */
    public static String normalizar(String documento) {
        if (documento == null) {
            return null;
        }
        return documento.replaceAll("[.\\-/\\s]", "").toUpperCase();
    }

    public static boolean isCpf(String normalizado) {
        return normalizado != null && normalizado.length() == 11;
    }

    public static boolean isCnpj(String normalizado) {
        return normalizado != null && normalizado.length() == 14;
    }

    public static boolean valido(String documento) {
        String doc = normalizar(documento);
        return cpfValido(doc) || cnpjValido(doc);
    }

    public static boolean cpfValido(String documento) {
        String cpf = normalizar(documento);
        if (cpf == null || !CPF.matcher(cpf).matches() || todosIguais(cpf)) {
            return false;
        }
        int dv1 = digitoCpf(cpf, 9);
        int dv2 = digitoCpf(cpf, 10);
        return dv1 == cpf.charAt(9) - '0' && dv2 == cpf.charAt(10) - '0';
    }

    public static boolean cnpjValido(String documento) {
        String cnpj = normalizar(documento);
        if (cnpj == null || !CNPJ.matcher(cnpj).matches() || todosIguais(cnpj)) {
            return false;
        }
        int dv1 = digitoCnpj(cnpj, 12);
        int dv2 = digitoCnpj(cnpj, 13);
        return dv1 == cnpj.charAt(12) - '0' && dv2 == cnpj.charAt(13) - '0';
    }

    private static int digitoCpf(String cpf, int tamanho) {
        int soma = 0;
        for (int i = 0; i < tamanho; i++) {
            soma += (cpf.charAt(i) - '0') * (tamanho + 1 - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }

    /** No CNPJ alfanumérico cada caractere vale (código ASCII - 48): '0'..'9' = 0..9, 'A' = 17... */
    private static int digitoCnpj(String cnpj, int tamanho) {
        int soma = 0;
        int peso = tamanho - 7; // 5 para o 1º dígito, 6 para o 2º
        for (int i = 0; i < tamanho; i++) {
            soma += (cnpj.charAt(i) - '0') * peso;
            peso = peso == 2 ? 9 : peso - 1;
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    private static boolean todosIguais(String valor) {
        return valor.chars().distinct().count() == 1;
    }
}
