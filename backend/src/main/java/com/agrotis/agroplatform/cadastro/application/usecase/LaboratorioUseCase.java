package com.agrotis.agroplatform.cadastro.application.usecase;

import com.agrotis.agroplatform.cadastro.application.dto.*;
import com.agrotis.agroplatform.cadastro.domain.model.Laboratorio;
import com.agrotis.agroplatform.cadastro.domain.repository.LaboratorioRepository;
import com.agrotis.agroplatform.cadastro.domain.repository.ProdutorRepository;
import com.agrotis.agroplatform.shared.domain.exception.ConflitoException;
import com.agrotis.agroplatform.shared.domain.exception.RecursoNaoEncontradoException;
import com.agrotis.agroplatform.shared.domain.valueobject.Endereco;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import com.agrotis.agroplatform.shared.domain.valueobject.Nome;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LaboratorioUseCase {

    private final LaboratorioRepository repository;
    private final ProdutorRepository produtorRepository;

    @Transactional
    public LaboratorioResponse criar(LaboratorioRequest req) {
        InscricaoFiscal inscricao = new InscricaoFiscal(req.inscricaoFiscal());
        validarInscricaoUnica(inscricao, null);

        Laboratorio lab = Laboratorio.criar(new Nome(req.nome()), inscricao, new Endereco(req.endereco()));
        return LaboratorioResponse.fromDomain(repository.save(lab));
    }

    @Transactional(readOnly = true)
    public List<LaboratorioResponse> listar() {
        return repository.findAll().stream().map(LaboratorioResponse::fromDomain).toList();
    }

    @Transactional(readOnly = true)
    public LaboratorioResponse buscarPorId(Long id) {
        return LaboratorioResponse.fromDomain(buscar(id));
    }

    @Transactional
    public LaboratorioResponse atualizar(Long id, LaboratorioRequest req) {
        Laboratorio lab = buscar(id);
        InscricaoFiscal inscricao = new InscricaoFiscal(req.inscricaoFiscal());
        validarInscricaoUnica(inscricao, id);

        lab.atualizar(new Nome(req.nome()), inscricao, new Endereco(req.endereco()));
        return LaboratorioResponse.fromDomain(repository.save(lab));
    }

    @Transactional
    public void excluir(Long id) {
        if (!repository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Laboratório não encontrado: " + id);
        }
        if (produtorRepository.existsByLaboratorioId(id)) {
            throw new ConflitoException("Laboratório possui produtores vinculados. Altere o laboratório desses produtores antes de excluir.");
        }
        repository.deleteById(id);
    }

    private Laboratorio buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Laboratório não encontrado: " + id));
    }

    private void validarInscricaoUnica(InscricaoFiscal inscricao, Long idAtual) {
        repository.findByInscricaoFiscal(inscricao).ifPresent(existente -> {
            if (!existente.getId().equals(idAtual)) {
                throw new ConflitoException("Já existe um laboratório com a inscrição fiscal " + inscricao.formatado());
            }
        });
    }
}
