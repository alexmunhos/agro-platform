package com.agrotis.agroplatform.integracao.domain.repository;

import com.agrotis.agroplatform.integracao.domain.model.MensagemIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.StatusMensagem;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface MensagemIntegracaoRepository {
    MensagemIntegracao save(MensagemIntegracao mensagem);
    Optional<MensagemIntegracao> findById(Long id);
    Optional<MensagemIntegracao> buscarProximaPendente(Instant agora);
    List<MensagemIntegracao> findByLoteId(Long loteId);
    List<MensagemIntegracao> findByStatus(StatusMensagem status);
    List<MensagemIntegracao> findByLoteIdAndStatus(Long loteId, StatusMensagem status);
}
