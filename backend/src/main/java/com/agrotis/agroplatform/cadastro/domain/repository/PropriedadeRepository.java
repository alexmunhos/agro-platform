package com.agrotis.agroplatform.cadastro.domain.repository;

import com.agrotis.agroplatform.cadastro.domain.model.Propriedade;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import java.util.List;
import java.util.Optional;

public interface PropriedadeRepository {
    Propriedade save(Propriedade propriedade);
    Optional<Propriedade> findById(Long id);
    Optional<Propriedade> findByInscricaoFiscal(InscricaoFiscal inscricaoFiscal);
    List<Propriedade> findAllById(List<Long> ids);
    List<Propriedade> findByProdutorId(Long produtorId);
    List<Propriedade> findAll();
    void deleteById(Long id);
    boolean existsById(Long id);
}