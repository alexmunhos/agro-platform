package com.agrotis.agroplatform.cadastro.application.usecase;

import com.agrotis.agroplatform.cadastro.application.dto.*;
import com.agrotis.agroplatform.cadastro.domain.model.Propriedade;
import com.agrotis.agroplatform.cadastro.domain.repository.PropriedadeRepository;
import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import com.agrotis.agroplatform.shared.domain.valueobject.Endereco;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PropriedadeUseCase {

    private final PropriedadeRepository repository;

    public PropriedadeUseCase(PropriedadeRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public PropriedadeResponse criar(PropriedadeRequest req) {
        Propriedade prop = Propriedade.criar(
                req.nome(),
                new InscricaoFiscal(req.inscricaoFiscal()),
                new Endereco(req.endereco())
        );
        return PropriedadeResponse.fromDomain(repository.save(prop));
    }

    @Transactional(readOnly = true)
    public List<PropriedadeResponse> listar() {
        return repository.findAll().stream().map(PropriedadeResponse::fromDomain).toList();
    }

    @Transactional(readOnly = true)
    public PropriedadeResponse buscarPorId(Long id) {
        Propriedade prop = repository.findById(id)
                .orElseThrow(() -> new DomainException("Propriedade não encontrada: " + id));
        return PropriedadeResponse.fromDomain(prop);
    }

    @Transactional
    public PropriedadeResponse atualizar(Long id, PropriedadeRequest req) {
        Propriedade prop = repository.findById(id)
                .orElseThrow(() -> new DomainException("Propriedade não encontrada: " + id));
        prop.atualizar(
                req.nome(),
                new InscricaoFiscal(req.inscricaoFiscal()),
                new Endereco(req.endereco())
        );
        return PropriedadeResponse.fromDomain(repository.save(prop));
    }

    @Transactional
    public void excluir(Long id) {
        if (!repository.existsById(id)) {
            throw new DomainException("Propriedade não encontrada: " + id);
        }
        repository.deleteById(id);
    }
}