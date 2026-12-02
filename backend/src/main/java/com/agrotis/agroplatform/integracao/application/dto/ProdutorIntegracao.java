package com.agrotis.agroplatform.integracao.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ProdutorIntegracao(
        String id,
        String nome,
        String inscricaoFiscal,
        String endereco,
        Instant dataInicial,
        Instant dataFinal,
        String observacoes,
        BigDecimal valorProducao,
        BigDecimal percentualComissao,
        LaboratorioIntegracao laboratorio,
        List<PropriedadeIntegracao> propriedades
) {}
