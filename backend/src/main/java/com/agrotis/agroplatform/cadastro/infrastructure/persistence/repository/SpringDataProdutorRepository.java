package com.agrotis.agroplatform.cadastro.infrastructure.persistence.repository;

import com.agrotis.agroplatform.cadastro.infrastructure.persistence.entity.ProdutorJpaEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataProdutorRepository extends JpaRepository<ProdutorJpaEntity, Long> {
    Optional<ProdutorJpaEntity> findByInscricaoFiscal(String inscricaoFiscal);
}