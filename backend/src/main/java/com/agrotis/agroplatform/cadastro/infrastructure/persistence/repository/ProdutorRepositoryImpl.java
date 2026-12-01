package com.agrotis.agroplatform.cadastro.infrastructure.persistence.repository;

import com.agrotis.agroplatform.cadastro.domain.model.Produtor;
import com.agrotis.agroplatform.cadastro.domain.repository.ProdutorRepository;
import com.agrotis.agroplatform.cadastro.infrastructure.persistence.mapper.CadastroMapper;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class ProdutorRepositoryImpl implements ProdutorRepository {

    private final SpringDataProdutorRepository jpaRepository;
    private final CadastroMapper mapper;

    public ProdutorRepositoryImpl(SpringDataProdutorRepository jpaRepository, CadastroMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Produtor save(Produtor produtor) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(produtor)));
    }

    @Override
    public Optional<Produtor> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Produtor> findByInscricaoFiscal(InscricaoFiscal inscricaoFiscal) {
        return jpaRepository.findByInscricaoFiscal(inscricaoFiscal.valor()).map(mapper::toDomain);
    }

    @Override
    public List<Produtor> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }
}