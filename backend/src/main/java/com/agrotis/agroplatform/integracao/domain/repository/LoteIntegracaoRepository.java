package com.agrotis.agroplatform.integracao.domain.repository;

import com.agrotis.agroplatform.integracao.domain.model.LoteIntegracao;
import java.util.Optional;

public interface LoteIntegracaoRepository {
    LoteIntegracao save(LoteIntegracao lote);
    Optional<LoteIntegracao> findById(Long id);
}
