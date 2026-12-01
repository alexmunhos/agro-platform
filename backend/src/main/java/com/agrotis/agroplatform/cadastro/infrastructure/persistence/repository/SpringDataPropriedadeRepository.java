package com.agrotis.agroplatform.cadastro.infrastructure.persistence.repository;

import com.agrotis.agroplatform.cadastro.infrastructure.persistence.entity.PropriedadeJpaEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataPropriedadeRepository extends JpaRepository<PropriedadeJpaEntity, Long> {
    Optional<PropriedadeJpaEntity> findByInscricaoFiscal(String inscricaoFiscal);
}