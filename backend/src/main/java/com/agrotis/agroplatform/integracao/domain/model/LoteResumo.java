package com.agrotis.agroplatform.integracao.domain.model;

import com.agrotis.agroplatform.shared.domain.TipoEntidade;
import java.time.Instant;

public record LoteResumo(
        Long id,
        String sistemaOrigem,
        TipoEntidade tipoEntidade,
        Instant recebidoEm,
        Long total,
        Long pendentes,
        Long processadas,
        Long dlq
) {}
