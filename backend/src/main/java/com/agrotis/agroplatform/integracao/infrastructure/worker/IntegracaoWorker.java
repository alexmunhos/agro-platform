package com.agrotis.agroplatform.integracao.infrastructure.worker;

import com.agrotis.agroplatform.integracao.application.IntegracaoProperties;
import com.agrotis.agroplatform.integracao.application.ProcessadorMensagens;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class IntegracaoWorker {

    private final ProcessadorMensagens processador;
    private final IntegracaoProperties properties;

    @Scheduled(fixedDelayString = "${integracao.worker.intervalo-ms}")
    public void executar() {
        int processadas = 0;
        while (processadas < properties.worker().tamanhoLote() && processador.processarProxima()) {
            processadas++;
        }
    }
}
