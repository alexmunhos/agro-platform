package com.agrotis.agroplatform.integracao.application.sincronizacao;

import static com.agrotis.agroplatform.integracao.application.sincronizacao.Sincronizado.valorOu;

import com.agrotis.agroplatform.cadastro.application.dto.ProdutorRequest;
import com.agrotis.agroplatform.cadastro.application.usecase.ProdutorUseCase;
import com.agrotis.agroplatform.cadastro.domain.model.Produtor;
import com.agrotis.agroplatform.cadastro.domain.model.Propriedade;
import com.agrotis.agroplatform.cadastro.domain.repository.ProdutorRepository;
import com.agrotis.agroplatform.integracao.application.IntegracaoProperties;
import com.agrotis.agroplatform.integracao.application.dto.ProdutorIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.EstrategiaReconciliacao;
import com.agrotis.agroplatform.integracao.domain.model.VinculoExterno;
import com.agrotis.agroplatform.shared.domain.TipoEntidade;
import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SincronizadorProdutor {

    private final VinculosExternos vinculos;
    private final ProdutorRepository repository;
    private final ProdutorUseCase useCase;
    private final SincronizadorLaboratorio sincronizadorLaboratorio;
    private final SincronizadorPropriedade sincronizadorPropriedade;
    private final IntegracaoProperties properties;

    public Sincronizado sincronizar(String sistemaOrigem, ProdutorIntegracao dados) {
        Optional<VinculoExterno> vinculo = vinculos.buscar(sistemaOrigem, TipoEntidade.PRODUTOR, dados.id());
        String hash = vinculos.hash(dados);
        if (vinculo.isPresent() && vinculo.get().mesmoPayload(hash)) {
            return Sincronizado.semAlteracao(vinculo.get().getEntidadeId());
        }

        Optional<Produtor> existente = vinculo.flatMap(v -> repository.findById(v.getEntidadeId()))
                .or(() -> buscarPorInscricao(dados.inscricaoFiscal()));
        EstrategiaReconciliacao estrategia = properties.estrategiaReconciliacao();

        Sincronizado sincronizado;
        if (existente.isPresent() && estrategia == EstrategiaReconciliacao.MANTER_INTERNO) {
            sincronizado = Sincronizado.vinculado(existente.get().getId());
        } else {
            Produtor interno = estrategia == EstrategiaReconciliacao.MERGE ? existente.orElse(null) : null;
            ProdutorRequest req = montarRequest(sistemaOrigem, dados, interno);
            sincronizado = existente.isEmpty()
                    ? Sincronizado.criado(useCase.criar(req).id())
                    : Sincronizado.atualizado(useCase.atualizar(existente.get().getId(), req).id());
        }

        vinculos.salvar(vinculo, sistemaOrigem, TipoEntidade.PRODUTOR, dados.id(), sincronizado.id(), hash);
        return sincronizado;
    }

    private ProdutorRequest montarRequest(String sistemaOrigem, ProdutorIntegracao dados, Produtor interno) {
        Long laboratorioId = resolverLaboratorio(sistemaOrigem, dados, interno);
        List<Long> propriedadeIds = resolverPropriedades(sistemaOrigem, dados, interno);

        if (interno == null) {
            return new ProdutorRequest(dados.nome(), dados.inscricaoFiscal(), dados.endereco(),
                    dados.dataInicial(), dados.dataFinal(), dados.observacoes(), dados.valorProducao(),
                    dados.percentualComissao(), laboratorioId, propriedadeIds);
        }
        return new ProdutorRequest(
                valorOu(dados.nome(), interno.getNome().valor()),
                valorOu(dados.inscricaoFiscal(), interno.getInscricaoFiscal().valor()),
                valorOu(dados.endereco(), interno.getEndereco().logradouro()),
                valorOu(dados.dataInicial(), interno.getDataInicial()),
                valorOu(dados.dataFinal(), interno.getDataFinal()),
                valorOu(dados.observacoes(), interno.getObservacoes()),
                valorOu(dados.valorProducao(), interno.getValorProducao()),
                valorOu(dados.percentualComissao(), interno.getPercentualComissao()),
                laboratorioId,
                propriedadeIds);
    }

    private Long resolverLaboratorio(String sistemaOrigem, ProdutorIntegracao dados, Produtor interno) {
        if (dados.laboratorio() != null) {
            return sincronizadorLaboratorio.sincronizar(sistemaOrigem, dados.laboratorio()).id();
        }
        if (interno != null) {
            return interno.getLaboratorio().getId();
        }
        throw new DomainException("Produtor deve estar vinculado a exatamente 1 laboratório.");
    }

    private List<Long> resolverPropriedades(String sistemaOrigem, ProdutorIntegracao dados, Produtor interno) {
        if (dados.propriedades() != null) {
            return dados.propriedades().stream()
                    .map(propriedade -> sincronizadorPropriedade.sincronizar(sistemaOrigem, propriedade).id())
                    .toList();
        }
        if (interno != null) {
            return interno.getPropriedades().stream().map(Propriedade::getId).toList();
        }
        return List.of();
    }

    private Optional<Produtor> buscarPorInscricao(String inscricaoFiscal) {
        if (inscricaoFiscal == null) {
            return Optional.empty();
        }
        return repository.findByInscricaoFiscal(new InscricaoFiscal(inscricaoFiscal));
    }
}
