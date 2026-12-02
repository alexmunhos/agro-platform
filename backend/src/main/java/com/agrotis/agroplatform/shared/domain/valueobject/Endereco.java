package com.agrotis.agroplatform.shared.domain.valueobject;

import com.agrotis.agroplatform.shared.domain.exception.DomainException;

public record Endereco(String logradouro) {

    private static final int TAMANHO_MAXIMO = 255;

    public Endereco {
        if (logradouro == null || logradouro.isBlank()) {
            throw new DomainException("Endereço é obrigatório.");
        }
        logradouro = logradouro.trim();
        if (logradouro.length() > TAMANHO_MAXIMO) {
            throw new DomainException("Endereço deve ter no máximo " + TAMANHO_MAXIMO + " caracteres.");
        }
    }
}
