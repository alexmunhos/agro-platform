package com.agrotis.agroplatform.cadastro.application.usecase;

import com.agrotis.agroplatform.cadastro.application.dto.*;
import com.agrotis.agroplatform.cadastro.domain.model.Laboratorio;
import com.agrotis.agroplatform.cadastro.domain.model.Produtor;
import com.agrotis.agroplatform.cadastro.domain.model.Propriedade;
import com.agrotis.agroplatform.cadastro.domain.repository.LaboratorioRepository;
import com.agrotis.agroplatform.cadastro.domain.repository.ProdutorRepository;
import com.agrotis.agroplatform.cadastro.domain.repository.PropriedadeRepository;
import com.agrotis.agroplatform.shared.domain.exception.ConflitoException;
import com.agrotis.agroplatform.shared.domain.exception.DomainException;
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
public class ProdutorUseCase {

    private final ProdutorRepository produtorRepository;
    private final LaboratorioRepository laboratorioRepository;
    private final PropriedadeRepository propriedadeRepository;

    @Transactional
    public ProdutorResponse criar(ProdutorRequest req) {
        InscricaoFiscal inscricao = new InscricaoFiscal(req.inscricaoFiscal());
        validarInscricaoUnica(inscricao, null);

        List<Propriedade> propriedades = buscarPropriedades(req.propriedadeIds(), null);
        Produtor produtor = Produtor.criar(
                new Nome(req.nome()),
                inscricao,
                new Endereco(req.endereco()),
                req.dataInicial(),
                req.dataFinal(),
                req.observacoes(),
                req.valorProducao(),
                req.percentualComissao(),
                buscarLaboratorio(req.laboratorioId()),
                propriedades
        );

        Produtor salvo = produtorRepository.save(produtor);
        atualizarVinculos(salvo.getId(), propriedades);
        return buscarPorId(salvo.getId());
    }

    @Transactional(readOnly = true)
    public List<ProdutorResponse> listar() {
        return produtorRepository.findAll().stream().map(ProdutorResponse::fromDomain).toList();
    }

    @Transactional(readOnly = true)
    public ProdutorResponse buscarPorId(Long id) {
        return ProdutorResponse.fromDomain(buscar(id));
    }

    @Transactional
    public ProdutorResponse atualizar(Long id, ProdutorRequest req) {
        Produtor produtor = buscar(id);
        InscricaoFiscal inscricao = new InscricaoFiscal(req.inscricaoFiscal());
        validarInscricaoUnica(inscricao, id);

        List<Propriedade> propriedades = buscarPropriedades(req.propriedadeIds(), id);
        produtor.atualizar(
                new Nome(req.nome()),
                inscricao,
                new Endereco(req.endereco()),
                req.dataInicial(),
                req.dataFinal(),
                req.observacoes(),
                req.valorProducao(),
                req.percentualComissao(),
                buscarLaboratorio(req.laboratorioId()),
                propriedades
        );

        produtorRepository.save(produtor);
        atualizarVinculos(id, propriedades);
        return buscarPorId(id);
    }

    @Transactional
    public void excluir(Long id) {
        if (!produtorRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Produtor não encontrado: " + id);
        }
        int propriedadesVinculadas = propriedadeRepository.findByProdutorId(id).size();
        if (propriedadesVinculadas > 0) {
            throw new ConflitoException("Produtor possui " + propriedadesVinculadas
                    + " propriedade(s) vinculada(s). Desvincule as propriedades antes de excluir.");
        }
        produtorRepository.deleteById(id);
    }

    private Produtor buscar(Long id) {
        return produtorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produtor não encontrado: " + id));
    }

    private Laboratorio buscarLaboratorio(Long id) {
        return laboratorioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Laboratório não encontrado: " + id));
    }

    private List<Propriedade> buscarPropriedades(List<Long> ids, Long produtorId) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }

        List<Long> idsDistintos = ids.stream().distinct().toList();
        List<Propriedade> propriedades = propriedadeRepository.findAllById(idsDistintos);
        if (propriedades.size() != idsDistintos.size()) {
            throw new DomainException("Uma ou mais propriedades informadas não existem.");
        }

        for (Propriedade prop : propriedades) {
            if (prop.getProdutorId() != null && !prop.getProdutorId().equals(produtorId)) {
                throw new ConflitoException("Propriedade " + prop.getId() + " já está vinculada a outro produtor.");
            }
        }
        return propriedades;
    }

    private void atualizarVinculos(Long produtorId, List<Propriedade> novas) {
        List<Long> novasIds = novas.stream().map(Propriedade::getId).toList();

        for (Propriedade atual : propriedadeRepository.findByProdutorId(produtorId)) {
            if (!novasIds.contains(atual.getId())) {
                atual.desvincularProdutor();
                propriedadeRepository.save(atual);
            }
        }

        for (Propriedade nova : novas) {
            if (!produtorId.equals(nova.getProdutorId())) {
                nova.vincularProdutor(produtorId);
                propriedadeRepository.save(nova);
            }
        }
    }

    private void validarInscricaoUnica(InscricaoFiscal inscricao, Long idAtual) {
        produtorRepository.findByInscricaoFiscal(inscricao).ifPresent(existente -> {
            if (!existente.getId().equals(idAtual)) {
                throw new ConflitoException("Já existe um produtor com a inscrição fiscal " + inscricao.formatado());
            }
        });
    }
}
