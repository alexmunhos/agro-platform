package com.agrotis.agroplatform.cadastro.infrastructure.persistence.repository;

import com.agrotis.agroplatform.cadastro.domain.model.Propriedade;
import com.agrotis.agroplatform.cadastro.domain.repository.PropriedadeRepository;
import com.agrotis.agroplatform.cadastro.infrastructure.persistence.mapper.CadastroMapper;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class PropriedadeRepositoryImpl implements PropriedadeRepository {

    private final SpringDataPropriedadeRepository jpaRepository;
    private final CadastroMapper mapper;

    @Override
    public Propriedade save(Propriedade propriedade) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(propriedade)));
    }

    @Override
    public Optional<Propriedade> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Propriedade> findByInscricaoFiscal(InscricaoFiscal inscricaoFiscal) {
        return jpaRepository.findByInscricaoFiscal(inscricaoFiscal.valor()).map(mapper::toDomain);
    }

    @Override
    public List<Propriedade> findAllById(List<Long> ids) {
        return jpaRepository.findAllById(ids).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Propriedade> findByProdutorId(Long produtorId) {
        return jpaRepository.findByProdutorId(produtorId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Propriedade> findAll() {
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
