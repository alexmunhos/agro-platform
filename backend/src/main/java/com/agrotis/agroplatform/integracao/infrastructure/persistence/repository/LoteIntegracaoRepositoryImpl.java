package com.agrotis.agroplatform.integracao.infrastructure.persistence.repository;

import com.agrotis.agroplatform.integracao.domain.model.LoteIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.LoteResumo;
import com.agrotis.agroplatform.integracao.domain.repository.LoteIntegracaoRepository;
import com.agrotis.agroplatform.integracao.infrastructure.persistence.mapper.IntegracaoMapper;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class LoteIntegracaoRepositoryImpl implements LoteIntegracaoRepository {

    private final SpringDataLoteIntegracaoRepository jpaRepository;
    private final IntegracaoMapper mapper;

    @Override
    public LoteIntegracao save(LoteIntegracao lote) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(lote)));
    }

    @Override
    public Optional<LoteIntegracao> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<LoteResumo> listarResumos() {
        return jpaRepository.listarResumos();
    }
}
