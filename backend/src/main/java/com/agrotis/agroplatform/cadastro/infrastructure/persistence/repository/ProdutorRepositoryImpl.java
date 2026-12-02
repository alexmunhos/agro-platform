package com.agrotis.agroplatform.cadastro.infrastructure.persistence.repository;

import com.agrotis.agroplatform.cadastro.domain.model.Produtor;
import com.agrotis.agroplatform.cadastro.domain.repository.ProdutorRepository;
import com.agrotis.agroplatform.cadastro.infrastructure.persistence.entity.ProdutorJpaEntity;
import com.agrotis.agroplatform.cadastro.infrastructure.persistence.entity.PropriedadeJpaEntity;
import com.agrotis.agroplatform.cadastro.infrastructure.persistence.mapper.CadastroMapper;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ProdutorRepositoryImpl implements ProdutorRepository {

    private final SpringDataProdutorRepository jpaRepository;
    private final SpringDataPropriedadeRepository propriedadeJpaRepository;
    private final CadastroMapper mapper;

    @Override
    public Produtor save(Produtor produtor) {
        ProdutorJpaEntity salvo = jpaRepository.save(mapper.toEntity(produtor));
        return toDomain(salvo);
    }

    @Override
    public Optional<Produtor> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Produtor> findByInscricaoFiscal(InscricaoFiscal inscricaoFiscal) {
        return jpaRepository.findByInscricaoFiscal(inscricaoFiscal.valor()).map(this::toDomain);
    }

    @Override
    public List<Produtor> findAll() {
        List<ProdutorJpaEntity> produtores = jpaRepository.findAll();
        List<Long> ids = produtores.stream().map(ProdutorJpaEntity::getId).toList();

        Map<Long, List<PropriedadeJpaEntity>> propriedadesPorProdutor = propriedadeJpaRepository
                .findByProdutorIdIn(ids).stream()
                .collect(Collectors.groupingBy(PropriedadeJpaEntity::getProdutorId));

        return produtores.stream()
                .map(p -> mapper.toDomain(p, propriedadesPorProdutor.getOrDefault(p.getId(), List.of())))
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public boolean existsByLaboratorioId(Long laboratorioId) {
        return jpaRepository.existsByLaboratorioId(laboratorioId);
    }

    private Produtor toDomain(ProdutorJpaEntity entity) {
        return mapper.toDomain(entity, propriedadeJpaRepository.findByProdutorId(entity.getId()));
    }
}
