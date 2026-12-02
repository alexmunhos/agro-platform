package com.agrotis.agroplatform.integracao.application.sincronizacao;

import static com.agrotis.agroplatform.integracao.application.sincronizacao.Sincronizado.valorOu;

import com.agrotis.agroplatform.cadastro.application.dto.LaboratorioRequest;
import com.agrotis.agroplatform.cadastro.application.usecase.LaboratorioUseCase;
import com.agrotis.agroplatform.cadastro.domain.model.Laboratorio;
import com.agrotis.agroplatform.cadastro.domain.repository.LaboratorioRepository;
import com.agrotis.agroplatform.integracao.application.IntegracaoProperties;
import com.agrotis.agroplatform.integracao.application.dto.LaboratorioIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.EstrategiaReconciliacao;
import com.agrotis.agroplatform.integracao.domain.model.VinculoExterno;
import com.agrotis.agroplatform.shared.domain.TipoEntidade;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SincronizadorLaboratorio {

    private final VinculosExternos vinculos;
    private final LaboratorioRepository repository;
    private final LaboratorioUseCase useCase;
    private final IntegracaoProperties properties;

    public Sincronizado sincronizar(String sistemaOrigem, LaboratorioIntegracao dados) {
        Optional<VinculoExterno> vinculo = vinculos.buscar(sistemaOrigem, TipoEntidade.LABORATORIO, dados.id());
        String hash = vinculos.hash(dados);
        if (vinculo.isPresent() && vinculo.get().mesmoPayload(hash)) {
            return Sincronizado.semAlteracao(vinculo.get().getEntidadeId());
        }

        Optional<Laboratorio> existente = vinculo.flatMap(v -> repository.findById(v.getEntidadeId()))
                .or(() -> buscarPorInscricao(dados.inscricaoFiscal()));
        EstrategiaReconciliacao estrategia = properties.estrategiaReconciliacao();

        Sincronizado sincronizado;
        if (existente.isEmpty()) {
            LaboratorioRequest req = new LaboratorioRequest(dados.nome(), dados.inscricaoFiscal(), dados.endereco());
            sincronizado = Sincronizado.criado(useCase.criar(req).id());
        } else if (estrategia == EstrategiaReconciliacao.MANTER_INTERNO) {
            sincronizado = Sincronizado.vinculado(existente.get().getId());
        } else {
            Laboratorio interno = existente.get();
            LaboratorioRequest req = estrategia == EstrategiaReconciliacao.MERGE
                    ? new LaboratorioRequest(
                            valorOu(dados.nome(), interno.getNome().valor()),
                            valorOu(dados.inscricaoFiscal(), interno.getInscricaoFiscal().valor()),
                            valorOu(dados.endereco(), interno.getEndereco().logradouro()))
                    : new LaboratorioRequest(dados.nome(), dados.inscricaoFiscal(), dados.endereco());
            sincronizado = Sincronizado.atualizado(useCase.atualizar(interno.getId(), req).id());
        }

        vinculos.salvar(vinculo, sistemaOrigem, TipoEntidade.LABORATORIO, dados.id(), sincronizado.id(), hash);
        return sincronizado;
    }

    private Optional<Laboratorio> buscarPorInscricao(String inscricaoFiscal) {
        if (inscricaoFiscal == null) {
            return Optional.empty();
        }
        return repository.findByInscricaoFiscal(new InscricaoFiscal(inscricaoFiscal));
    }
}
