package com.agrotis.agroplatform.shared.domain.valueobject;

import com.agrotis.agroplatform.shared.domain.exception.DomainException;

public record Endereco(String logradouro) {

    public Endereco {
        if (logradouro == null || logradouro.isBlank()) {
            throw new DomainException("Endereço é obrigatório.");
        }
        logradouro = logradouro.trim();
    }
}