package com.agrotis.agroplatform.financeiro.application;

import com.agrotis.agroplatform.financeiro.domain.Taxas;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "financeiro")
public record FinanceiroProperties(Taxas propriedade, Taxas laboratorio) {}
