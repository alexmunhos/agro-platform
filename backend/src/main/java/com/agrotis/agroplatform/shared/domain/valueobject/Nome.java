package com.agrotis.agroplatform.shared.domain.valueobject;

import com.agrotis.agroplatform.shared.domain.exception.DomainException;

public record Nome(String valor) {

    private static final int TAMANHO_MAXIMO = 150;

    public Nome {
        if (valor == null || valor.isBlank()) {
            throw new DomainException("Nome é obrigatório.");
        }
        valor = valor.trim();
        if (valor.length() > TAMANHO_MAXIMO) {
            throw new DomainException("Nome deve ter no máximo " + TAMANHO_MAXIMO + " caracteres.");
        }
    }
}
