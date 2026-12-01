package com.agrotis.agroplatform.cadastro.application.usecase;

import com.agrotis.agroplatform.cadastro.application.dto.*;
import com.agrotis.agroplatform.cadastro.domain.model.Laboratorio;
import com.agrotis.agroplatform.cadastro.domain.repository.LaboratorioRepository;
import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import com.agrotis.agroplatform.shared.domain.valueobject.Endereco;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LaboratorioUseCase {

    private final LaboratorioRepository repository;

    public LaboratorioUseCase(LaboratorioRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public LaboratorioResponse criar(LaboratorioRequest req) {
        Laboratorio lab = Laboratorio.criar(
                req.nome(),
                new InscricaoFiscal(req.inscricaoFiscal()),
                new Endereco(req.endereco())
        );
        return LaboratorioResponse.fromDomain(repository.save(lab));
    }

    @Transactional(readOnly = true)
    public List<LaboratorioResponse> listar() {
        return repository.findAll().stream().map(LaboratorioResponse::fromDomain).toList();
    }

    @Transactional(readOnly = true)
    public LaboratorioResponse buscarPorId(Long id) {
        Laboratorio lab = repository.findById(id)
                .orElseThrow(() -> new DomainException("Laboratório não encontrado: " + id));
        return LaboratorioResponse.fromDomain(lab);
    }

    @Transactional
    public LaboratorioResponse atualizar(Long id, LaboratorioRequest req) {
        Laboratorio lab = repository.findById(id)
                .orElseThrow(() -> new DomainException("Laboratório não encontrado: " + id));
        lab.atualizar(
                req.nome(),
                new InscricaoFiscal(req.inscricaoFiscal()),
                new Endereco(req.endereco())
        );
        return LaboratorioResponse.fromDomain(repository.save(lab));
    }

    @Transactional
    public void excluir(Long id) {
        if (!repository.existsById(id)) {
            throw new DomainException("Laboratório não encontrado: " + id);
        }
        repository.deleteById(id);
    }
}