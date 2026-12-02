package com.agrotis.agroplatform.integracao.infrastructure.persistence.repository;

import com.agrotis.agroplatform.integracao.domain.model.VinculoExterno;
import com.agrotis.agroplatform.integracao.domain.repository.VinculoExternoRepository;
import com.agrotis.agroplatform.integracao.infrastructure.persistence.mapper.IntegracaoMapper;
import com.agrotis.agroplatform.shared.domain.TipoEntidade;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class VinculoExternoRepositoryImpl implements VinculoExternoRepository {

    private final SpringDataVinculoExternoRepository jpaRepository;
    private final IntegracaoMapper mapper;

    @Override
    public VinculoExterno save(VinculoExterno vinculo) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(vinculo)));
    }

    @Override
    public Optional<VinculoExterno> buscar(String sistemaOrigem, TipoEntidade tipoEntidade, String externalId) {
        return jpaRepository.findBySistemaOrigemAndTipoEntidadeAndExternalId(sistemaOrigem, tipoEntidade, externalId)
                .map(mapper::toDomain);
    }
}
