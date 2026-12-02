package com.agrotis.agroplatform.integracao.domain.repository;

import com.agrotis.agroplatform.integracao.domain.model.MensagemIntegracao;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface MensagemIntegracaoRepository {
    MensagemIntegracao save(MensagemIntegracao mensagem);
    Optional<MensagemIntegracao> buscarProximaPendente(Instant agora);
    List<MensagemIntegracao> findByLoteId(Long loteId);
}
