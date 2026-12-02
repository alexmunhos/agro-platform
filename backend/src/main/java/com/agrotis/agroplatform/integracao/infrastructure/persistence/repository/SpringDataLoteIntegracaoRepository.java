package com.agrotis.agroplatform.integracao.infrastructure.persistence.repository;

import com.agrotis.agroplatform.integracao.infrastructure.persistence.entity.LoteIntegracaoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataLoteIntegracaoRepository extends JpaRepository<LoteIntegracaoJpaEntity, Long> {
}
