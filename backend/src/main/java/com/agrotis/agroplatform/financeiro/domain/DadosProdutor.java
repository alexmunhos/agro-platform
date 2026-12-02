package com.agrotis.agroplatform.financeiro.domain;

import java.math.BigDecimal;

public record DadosProdutor(Long id, BigDecimal valorProducao, BigDecimal percentualComissao) {}
