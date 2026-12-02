package com.agrotis.agroplatform.integracao.domain.model;

import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import java.time.Duration;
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

    public void marcarFalhaPermanente(String erro) {
        this.tentativas++;
        this.status = StatusMensagem.DLQ;
        this.ultimoErro = erro;
        this.processadoEm = Instant.now();
    }

    public void marcarFalhaTemporaria(String erro, int maxTentativas, Duration intervaloBase) {
        this.tentativas++;
        this.ultimoErro = erro;
        if (tentativas >= maxTentativas) {
            this.status = StatusMensagem.DLQ;
            this.processadoEm = Instant.now();
            return;
        }
        long multiplicador = (long) Math.pow(2, tentativas - 1);
        this.proximaTentativa = Instant.now().plus(intervaloBase.multipliedBy(multiplicador));
    }

    public void reprocessar(String novoExternalId, String novoPayload) {
        if (status != StatusMensagem.DLQ) {
            throw new DomainException("Somente mensagens na DLQ podem ser reprocessadas.");
        }
        if (novoPayload != null) {
            this.externalId = novoExternalId;
            this.payload = novoPayload;
        }
        this.status = StatusMensagem.PENDENTE;
        this.tentativas = 0;
        this.proximaTentativa = Instant.now();
        this.processadoEm = null;
    }
}
