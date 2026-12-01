package com.agrotis.agroplatform.cadastro.infrastructure.persistence.repository;

import com.agrotis.agroplatform.cadastro.infrastructure.persistence.entity.LaboratorioJpaEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataLaboratorioRepository extends JpaRepository<LaboratorioJpaEntity, Long> {
    Optional<LaboratorioJpaEntity> findByInscricaoFiscal(String inscricaoFiscal);
}