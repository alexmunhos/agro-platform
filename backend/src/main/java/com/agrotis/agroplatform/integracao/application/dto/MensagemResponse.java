package com.agrotis.agroplatform.integracao.application.dto;

import com.agrotis.agroplatform.integracao.domain.model.MensagemIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.ResultadoProcessamento;
import com.agrotis.agroplatform.integracao.domain.model.StatusMensagem;
import java.time.Instant;

public record MensagemResponse(
        Long id,
        Long loteId,
        String externalId,
        StatusMensagem status,
        ResultadoProcessamento resultado,
        int tentativas,
        String ultimoErro,
        Instant proximaTentativa,
        Instant processadoEm,
        String payload
) {
    public static MensagemResponse fromDomain(MensagemIntegracao m) {
        return new MensagemResponse(m.getId(), m.getLoteId(), m.getExternalId(), m.getStatus(), m.getResultado(),
                m.getTentativas(), m.getUltimoErro(), m.getProximaTentativa(), m.getProcessadoEm(), m.getPayload());
    }
}
