package com.agrotis.agroplatform.integracao.infrastructure.worker;

import com.agrotis.agroplatform.integracao.application.ProcessadorMensagens;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class IntegracaoWorker {

    private final ProcessadorMensagens processador;

    @Value("${integracao.worker.tamanho-lote}")
    private int tamanhoLote;

    @Scheduled(fixedDelayString = "${integracao.worker.intervalo-ms}")
    public void executar() {
        int processadas = 0;
        while (processadas < tamanhoLote && processador.processarProxima()) {
            processadas++;
        }
    }
}
