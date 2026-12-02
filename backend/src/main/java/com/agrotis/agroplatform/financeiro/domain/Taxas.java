package com.agrotis.agroplatform.financeiro.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Taxas(BigDecimal taxaOperacional, BigDecimal taxaTerritorialPorHectare) {

    public BigDecimal aplicar(BigDecimal areaHectares) {
        return taxaOperacional
                .add(areaHectares.multiply(taxaTerritorialPorHectare))
                .setScale(2, RoundingMode.HALF_EVEN);
    }
}
