package com.agrotis.agroplatform.integracao.application.dto;

import java.math.BigDecimal;

public record PropriedadeIntegracao(
        String id,
        String nome,
        String inscricaoFiscal,
        String endereco,
        BigDecimal areaHectares
) {}
