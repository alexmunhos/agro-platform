package com.agrotis.agroplatform.cadastro.infrastructure.persistence.repository;

import com.agrotis.agroplatform.cadastro.infrastructure.persistence.entity.ProdutorJpaEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataProdutorRepository extends JpaRepository<ProdutorJpaEntity, Long> {

    @Override
    @EntityGraph(attributePaths = "laboratorio")
    Optional<ProdutorJpaEntity> findById(Long id);

    @Override
    @EntityGraph(attributePaths = "laboratorio")
    List<ProdutorJpaEntity> findAll();

    @EntityGraph(attributePaths = "laboratorio")
    Optional<ProdutorJpaEntity> findByInscricaoFiscal(String inscricaoFiscal);

    boolean existsByLaboratorioId(Long laboratorioId);
}
