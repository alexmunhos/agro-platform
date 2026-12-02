package com.agrotis.agroplatform.integracao.domain.model;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MensagemIntegracao {

    private Long id;
    private Long loteId;
    private String externalId;
    private String payload;
    private StatusMensagem status;
    private ResultadoProcessamento resultado;
    private int tentativas;
    private Instant proximaTentativa;
    private String ultimoErro;
    private Instant criadoEm;
    private Instant processadoEm;

    public static MensagemIntegracao criar(Long loteId, String externalId, String payload) {
        Instant agora = Instant.now();
        return new MensagemIntegracao(null, loteId, externalId, payload, StatusMensagem.PENDENTE,
                null, 0, agora, null, agora, null);
    }

    public void marcarProcessada(ResultadoProcessamento resultado) {
        this.tentativas++;
        this.status = StatusMensagem.PROCESSADO;
        this.resultado = resultado;
        this.ultimoErro = null;
        this.processadoEm = Instant.now();
    }

    public void marcarFalha(String erro) {
        this.tentativas++;
        this.status = StatusMensagem.DLQ;
        this.ultimoErro = erro;
        this.processadoEm = Instant.now();
    }
}
