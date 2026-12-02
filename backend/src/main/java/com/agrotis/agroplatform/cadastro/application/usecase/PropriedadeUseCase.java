package com.agrotis.agroplatform.cadastro.application.usecase;

import com.agrotis.agroplatform.cadastro.application.dto.*;
import com.agrotis.agroplatform.cadastro.domain.model.Propriedade;
import com.agrotis.agroplatform.cadastro.domain.repository.PropriedadeRepository;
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
public class PropriedadeUseCase {

    private final PropriedadeRepository repository;

    @Transactional
    public PropriedadeResponse criar(PropriedadeRequest req) {
        InscricaoFiscal inscricao = new InscricaoFiscal(req.inscricaoFiscal());
        validarInscricaoUnica(inscricao, null);

        Propriedade prop = Propriedade.criar(new Nome(req.nome()), inscricao, new Endereco(req.endereco()), req.areaHectares());
        return PropriedadeResponse.fromDomain(repository.save(prop));
    }

    @Transactional(readOnly = true)
    public List<PropriedadeResponse> listar() {
        return repository.findAll().stream().map(PropriedadeResponse::fromDomain).toList();
    }

    @Transactional(readOnly = true)
    public PropriedadeResponse buscarPorId(Long id) {
        return PropriedadeResponse.fromDomain(buscar(id));
    }

    @Transactional
    public PropriedadeResponse atualizar(Long id, PropriedadeRequest req) {
        Propriedade prop = buscar(id);
        InscricaoFiscal inscricao = new InscricaoFiscal(req.inscricaoFiscal());
        validarInscricaoUnica(inscricao, id);

        prop.atualizar(new Nome(req.nome()), inscricao, new Endereco(req.endereco()), req.areaHectares());
        return PropriedadeResponse.fromDomain(repository.save(prop));
    }

    @Transactional
    public void excluir(Long id) {
        Propriedade prop = buscar(id);
        if (prop.getProdutorId() != null) {
            throw new ConflitoException("Propriedade está vinculada ao produtor " + prop.getProdutorId()
                    + ". Desvincule-a do produtor antes de excluir.");
        }
        repository.deleteById(id);
    }

    private Propriedade buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Propriedade não encontrada: " + id));
    }

    private void validarInscricaoUnica(InscricaoFiscal inscricao, Long idAtual) {
        repository.findByInscricaoFiscal(inscricao).ifPresent(existente -> {
            if (!existente.getId().equals(idAtual)) {
                throw new ConflitoException("Já existe uma propriedade com a inscrição fiscal " + inscricao.formatado());
            }
        });
    }
}
