package com.agrotis.agroplatform.analitico.application.dto;

import java.math.BigDecimal;

public record LaboratorioConsolidadoResponse(
        Long id,
        String nome,
        Long totalProdutores,
        BigDecimal valorFinanceiroConsolidado
) {}
