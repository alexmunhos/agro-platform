package com.agrotis.agroplatform.shared.domain.valueobject;

import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import java.util.Objects;

public record InscricaoFiscal(String valor) {

    public enum Tipo {
        CPF, CNPJ
    }

    private static final int[] PESOS_CPF_1 = {10, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_CPF_2 = {11, 10, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_CNPJ_1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_CNPJ_2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    public InscricaoFiscal {
        if (valor == null || valor.isBlank()) {
            throw new DomainException("Inscrição fiscal é obrigatória.");
        }

        String digitos = valor.replaceAll("\\D", "");

        if (digitos.length() != 11 && digitos.length() != 14) {
            throw new DomainException("Inscrição fiscal deve conter 11 (CPF) ou 14 (CNPJ) dígitos.");
        }

        if (todosDigitosIguais(digitos)) {
            throw new DomainException("Inscrição fiscal inválida: dígitos repetidos.");
        }

        boolean valido = digitos.length() == 11
                ? cpfValido(digitos)
                : cnpjValido(digitos);

        if (!valido) {
            throw new DomainException("Inscrição fiscal inválida: dígito verificador incorreto.");
        }

        valor = digitos;
    }

    public Tipo tipo() {
        return valor.length() == 11 ? Tipo.CPF : Tipo.CNPJ;
    }

    public String formatado() {
        if (tipo() == Tipo.CPF) {
            return valor.replaceFirst("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
        }
        return valor.replaceFirst("(\\d{2})(\\d{3})(\\d{3})(\\d{4})(\\d{2})", "$1.$2.$3/$4-$5");
    }

    private static boolean todosDigitosIguais(String digitos) {
        char primeiro = digitos.charAt(0);
        for (int i = 1; i < digitos.length(); i++) {
            if (digitos.charAt(i) != primeiro) {
                return false;
            }
        }
        return true;
    }

    private static boolean cpfValido(String cpf) {
        int d1 = calcularDigito(cpf.substring(0, 9), PESOS_CPF_1);
        int d2 = calcularDigito(cpf.substring(0, 9) + d1, PESOS_CPF_2);
        return cpf.charAt(9) - '0' == d1 && cpf.charAt(10) - '0' == d2;
    }

    private static boolean cnpjValido(String cnpj) {
        int d1 = calcularDigito(cnpj.substring(0, 12), PESOS_CNPJ_1);
        int d2 = calcularDigito(cnpj.substring(0, 12) + d1, PESOS_CNPJ_2);
        return cnpj.charAt(12) - '0' == d1 && cnpj.charAt(13) - '0' == d2;
    }

    private static int calcularDigito(String base, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += (base.charAt(i) - '0') * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof InscricaoFiscal that)) return false;
        return Objects.equals(valor, that.valor);
    }

    @Override
    public int hashCode() {
        return Objects.hash(valor);
    }
}