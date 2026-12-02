package com.agrotis.agroplatform.integracao.application.sincronizacao;

import static com.agrotis.agroplatform.integracao.application.sincronizacao.Sincronizado.valorOu;

import com.agrotis.agroplatform.cadastro.application.dto.PropriedadeRequest;
import com.agrotis.agroplatform.cadastro.application.usecase.PropriedadeUseCase;
import com.agrotis.agroplatform.cadastro.domain.model.Propriedade;
import com.agrotis.agroplatform.cadastro.domain.repository.PropriedadeRepository;
import com.agrotis.agroplatform.integracao.application.IntegracaoProperties;
import com.agrotis.agroplatform.integracao.application.dto.PropriedadeIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.EstrategiaReconciliacao;
import com.agrotis.agroplatform.integracao.domain.model.VinculoExterno;
import com.agrotis.agroplatform.shared.domain.TipoEntidade;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SincronizadorPropriedade {

    private final VinculosExternos vinculos;
    private final PropriedadeRepository repository;
    private final PropriedadeUseCase useCase;
    private final IntegracaoProperties properties;

    public Sincronizado sincronizar(String sistemaOrigem, PropriedadeIntegracao dados) {
        Optional<VinculoExterno> vinculo = vinculos.buscar(sistemaOrigem, TipoEntidade.PROPRIEDADE, dados.id());
        String hash = vinculos.hash(dados);
        if (vinculo.isPresent() && vinculo.get().mesmoPayload(hash)) {
            return Sincronizado.semAlteracao(vinculo.get().getEntidadeId());
        }

        Optional<Propriedade> existente = vinculo.flatMap(v -> repository.findById(v.getEntidadeId()))
                .or(() -> buscarPorInscricao(dados.inscricaoFiscal()));
        EstrategiaReconciliacao estrategia = properties.estrategiaReconciliacao();

        Sincronizado sincronizado;
        if (existente.isEmpty()) {
            PropriedadeRequest req = new PropriedadeRequest(dados.nome(), dados.inscricaoFiscal(), dados.endereco(),
                    dados.areaHectares());
            sincronizado = Sincronizado.criado(useCase.criar(req).id());
        } else if (estrategia == EstrategiaReconciliacao.MANTER_INTERNO) {
            sincronizado = Sincronizado.vinculado(existente.get().getId());
        } else {
            Propriedade interna = existente.get();
            PropriedadeRequest req = estrategia == EstrategiaReconciliacao.MERGE
                    ? new PropriedadeRequest(
                            valorOu(dados.nome(), interna.getNome().valor()),
                            valorOu(dados.inscricaoFiscal(), interna.getInscricaoFiscal().valor()),
                            valorOu(dados.endereco(), interna.getEndereco().logradouro()),
                            valorOu(dados.areaHectares(), interna.getAreaHectares()))
                    : new PropriedadeRequest(dados.nome(), dados.inscricaoFiscal(), dados.endereco(),
                            dados.areaHectares());
            sincronizado = Sincronizado.atualizado(useCase.atualizar(interna.getId(), req).id());
        }

        vinculos.salvar(vinculo, sistemaOrigem, TipoEntidade.PROPRIEDADE, dados.id(), sincronizado.id(), hash);
        return sincronizado;
    }

    private Optional<Propriedade> buscarPorInscricao(String inscricaoFiscal) {
        if (inscricaoFiscal == null) {
            return Optional.empty();
        }
        return repository.findByInscricaoFiscal(new InscricaoFiscal(inscricaoFiscal));
    }
}
