package com.agrotis.agroplatform.integracao.application.dto;

import com.agrotis.agroplatform.integracao.domain.model.LoteIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.MensagemIntegracao;
import com.agrotis.agroplatform.shared.domain.TipoEntidade;
import java.time.Instant;
import java.util.List;

public record LoteResponse(
        Long id,
        String sistemaOrigem,
        TipoEntidade tipoEntidade,
        Instant recebidoEm,
        List<MensagemResponse> mensagens
) {
    public static LoteResponse fromDomain(LoteIntegracao lote, List<MensagemIntegracao> mensagens) {
        return new LoteResponse(lote.getId(), lote.getSistemaOrigem(), lote.getTipoEntidade(), lote.getRecebidoEm(),
                mensagens.stream().map(MensagemResponse::fromDomain).toList());
    }
}
