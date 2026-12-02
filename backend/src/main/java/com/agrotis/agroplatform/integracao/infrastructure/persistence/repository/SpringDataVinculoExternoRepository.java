package com.agrotis.agroplatform.integracao.infrastructure.persistence.repository;

import com.agrotis.agroplatform.integracao.infrastructure.persistence.entity.VinculoExternoJpaEntity;
import com.agrotis.agroplatform.shared.domain.TipoEntidade;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataVinculoExternoRepository extends JpaRepository<VinculoExternoJpaEntity, Long> {

    Optional<VinculoExternoJpaEntity> findBySistemaOrigemAndTipoEntidadeAndExternalId(
            String sistemaOrigem, TipoEntidade tipoEntidade, String externalId);
}
