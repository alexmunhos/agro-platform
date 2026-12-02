package com.agrotis.agroplatform.cadastro.domain.repository;

import com.agrotis.agroplatform.cadastro.domain.model.Produtor;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import java.util.List;
import java.util.Optional;

public interface ProdutorRepository {
    Produtor save(Produtor produtor);
    Optional<Produtor> findById(Long id);
    Optional<Produtor> findByInscricaoFiscal(InscricaoFiscal inscricaoFiscal);
    List<Produtor> findAll();
    void deleteById(Long id);
    boolean existsById(Long id);
    boolean existsByLaboratorioId(Long laboratorioId);
}