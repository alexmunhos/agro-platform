package com.agrotis.agroplatform.integracao.application;

import com.agrotis.agroplatform.integracao.domain.model.EstrategiaReconciliacao;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "integracao")
public record IntegracaoProperties(
        Worker worker,
        Retry retry,
        EstrategiaReconciliacao estrategiaReconciliacao
) {

    public record Worker(long intervaloMs, int tamanhoLote) {}

    public record Retry(int maxTentativas, Duration intervaloBase) {}
}
