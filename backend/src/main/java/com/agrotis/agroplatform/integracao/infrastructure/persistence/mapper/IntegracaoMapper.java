package com.agrotis.agroplatform.integracao.infrastructure.persistence.mapper;

import com.agrotis.agroplatform.integracao.domain.model.LoteIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.MensagemIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.VinculoExterno;
import com.agrotis.agroplatform.integracao.infrastructure.persistence.entity.LoteIntegracaoJpaEntity;
import com.agrotis.agroplatform.integracao.infrastructure.persistence.entity.MensagemIntegracaoJpaEntity;
import com.agrotis.agroplatform.integracao.infrastructure.persistence.entity.VinculoExternoJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class IntegracaoMapper {

    public LoteIntegracaoJpaEntity toEntity(LoteIntegracao domain) {
        return new LoteIntegracaoJpaEntity(domain.getId(), domain.getSistemaOrigem(),
                domain.getTipoEntidade(), domain.getRecebidoEm());
    }

    public LoteIntegracao toDomain(LoteIntegracaoJpaEntity entity) {
        return new LoteIntegracao(entity.getId(), entity.getSistemaOrigem(),
                entity.getTipoEntidade(), entity.getRecebidoEm());
    }

    public MensagemIntegracaoJpaEntity toEntity(MensagemIntegracao domain) {
        return new MensagemIntegracaoJpaEntity(
                domain.getId(),
                domain.getLoteId(),
                domain.getExternalId(),
                domain.getPayload(),
                domain.getStatus(),
                domain.getResultado(),
                domain.getTentativas(),
                domain.getProximaTentativa(),
                domain.getUltimoErro(),
                domain.getCriadoEm(),
                domain.getProcessadoEm()
        );
    }

    public MensagemIntegracao toDomain(MensagemIntegracaoJpaEntity entity) {
        return new MensagemIntegracao(
                entity.getId(),
                entity.getLoteId(),
                entity.getExternalId(),
                entity.getPayload(),
                entity.getStatus(),
                entity.getResultado(),
                entity.getTentativas(),
                entity.getProximaTentativa(),
                entity.getUltimoErro(),
                entity.getCriadoEm(),
                entity.getProcessadoEm()
        );
    }

    public VinculoExternoJpaEntity toEntity(VinculoExterno domain) {
        return new VinculoExternoJpaEntity(
                domain.getId(),
                domain.getSistemaOrigem(),
                domain.getTipoEntidade(),
                domain.getExternalId(),
                domain.getEntidadeId(),
                domain.getPayloadHash(),
                domain.getAtualizadoEm()
        );
    }

    public VinculoExterno toDomain(VinculoExternoJpaEntity entity) {
        return new VinculoExterno(
                entity.getId(),
                entity.getSistemaOrigem(),
                entity.getTipoEntidade(),
                entity.getExternalId(),
                entity.getEntidadeId(),
                entity.getPayloadHash(),
                entity.getAtualizadoEm()
        );
    }
}
