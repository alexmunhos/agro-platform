package com.agrotis.agroplatform.integracao.domain.repository;

import com.agrotis.agroplatform.integracao.domain.model.LoteIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.LoteResumo;
import java.util.List;
import java.util.Optional;

public interface LoteIntegracaoRepository {
    LoteIntegracao save(LoteIntegracao lote);
    Optional<LoteIntegracao> findById(Long id);
    List<LoteResumo> listarResumos();
}
