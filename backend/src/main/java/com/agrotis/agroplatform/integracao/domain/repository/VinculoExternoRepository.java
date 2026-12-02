package com.agrotis.agroplatform.integracao.domain.repository;

import com.agrotis.agroplatform.integracao.domain.model.VinculoExterno;
import com.agrotis.agroplatform.shared.domain.TipoEntidade;
import java.util.Optional;

public interface VinculoExternoRepository {
    VinculoExterno save(VinculoExterno vinculo);
    Optional<VinculoExterno> buscar(String sistemaOrigem, TipoEntidade tipoEntidade, String externalId);
}
