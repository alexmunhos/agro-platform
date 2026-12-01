package com.agrotis.agroplatform.cadastro.domain.repository;

import com.agrotis.agroplatform.cadastro.domain.model.Laboratorio;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import java.util.List;
import java.util.Optional;

public interface LaboratorioRepository {
    Laboratorio save(Laboratorio laboratorio);
    Optional<Laboratorio> findById(Long id);
    Optional<Laboratorio> findByInscricaoFiscal(InscricaoFiscal inscricaoFiscal);
    List<Laboratorio> findAll();
    void deleteById(Long id);
    boolean existsById(Long id);
}