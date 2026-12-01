package com.agrotis.agroplatform.cadastro.application.usecase;

import com.agrotis.agroplatform.cadastro.application.dto.*;
import com.agrotis.agroplatform.cadastro.domain.model.Laboratorio;
import com.agrotis.agroplatform.cadastro.domain.model.Produtor;
import com.agrotis.agroplatform.cadastro.domain.model.Propriedade;
import com.agrotis.agroplatform.cadastro.domain.repository.LaboratorioRepository;
import com.agrotis.agroplatform.cadastro.domain.repository.ProdutorRepository;
import com.agrotis.agroplatform.cadastro.domain.repository.PropriedadeRepository;
import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import com.agrotis.agroplatform.shared.domain.valueobject.Endereco;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProdutorUseCase {

    private final ProdutorRepository produtorRepository;
    private final LaboratorioRepository laboratorioRepository;
    private final PropriedadeRepository propriedadeRepository;

    public ProdutorUseCase(ProdutorRepository produtorRepository,
                           LaboratorioRepository laboratorioRepository,
                           PropriedadeRepository propriedadeRepository) {
        this.produtorRepository = produtorRepository;
        this.laboratorioRepository = laboratorioRepository;
        this.propriedadeRepository = propriedadeRepository;
    }

    @Transactional
    public ProdutorResponse criar(ProdutorRequest req) {
        Laboratorio lab = buscarLaboratorio(req.laboratorioId());
        List<Propriedade> props = buscarPropriedades(req.propriedadeIds());

        Produtor produtor = Produtor.criar(
                req.nome(),
                new InscricaoFiscal(req.inscricaoFiscal()),
                new Endereco(req.endereco()),
                req.dataInicial(),
                req.dataFinal(),
                req.observacoes(),
                lab,
                props
        );

        Produtor salvo = produtorRepository.save(produtor);
        vincularPropriedadesAoProdutor(salvo.getId(), props);
        return buscarPorId(salvo.getId());
    }

    @Transactional(readOnly = true)
    public List<ProdutorResponse> listar() {
        return produtorRepository.findAll().stream().map(ProdutorResponse::fromDomain).toList();
    }

    @Transactional(readOnly = true)
    public ProdutorResponse buscarPorId(Long id) {
        Produtor produtor = produtorRepository.findById(id)
                .orElseThrow(() -> new DomainException("Produtor não encontrado: " + id));
        return ProdutorResponse.fromDomain(produtor);
    }

    @Transactional
    public ProdutorResponse atualizar(Long id, ProdutorRequest req) {
        Produtor produtor = produtorRepository.findById(id)
                .orElseThrow(() -> new DomainException("Produtor não encontrado: " + id));
        Laboratorio lab = buscarLaboratorio(req.laboratorioId());
        List<Propriedade> props = buscarPropriedades(req.propriedadeIds());

        produtor.atualizar(
                req.nome(),
                new InscricaoFiscal(req.inscricaoFiscal()),
                new Endereco(req.endereco()),
                req.dataInicial(),
                req.dataFinal(),
                req.observacoes(),
                lab,
                props
        );

        Produtor salvo = produtorRepository.save(produtor);
        vincularPropriedadesAoProdutor(salvo.getId(), props);
        return buscarPorId(salvo.getId());
    }

    @Transactional
    public void excluir(Long id) {
        if (!produtorRepository.existsById(id)) {
            throw new DomainException("Produtor não encontrado: " + id);
        }
        produtorRepository.deleteById(id);
    }

    private Laboratorio buscarLaboratorio(Long id) {
        return laboratorioRepository.findById(id)
                .orElseThrow(() -> new DomainException("Laboratório não encontrado: " + id));
    }

    private List<Propriedade> buscarPropriedades(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        List<Propriedade> encontradas = propriedadeRepository.findAllById(ids);
        if (encontradas.size() != ids.size()) {
            throw new DomainException("Uma ou mais propriedades informadas não existem.");
        }
        return encontradas;
    }

    private void vincularPropriedadesAoProdutor(Long produtorId, List<Propriedade> propriedades) {
        for (Propriedade prop : propriedades) {
            prop.vincularProdutor(produtorId);
            propriedadeRepository.save(prop);
        }
    }
}