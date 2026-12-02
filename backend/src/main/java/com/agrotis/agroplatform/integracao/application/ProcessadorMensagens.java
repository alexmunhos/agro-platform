package com.agrotis.agroplatform.integracao.application;

import com.agrotis.agroplatform.integracao.domain.model.LoteIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.MensagemIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.ResultadoProcessamento;
import com.agrotis.agroplatform.integracao.domain.model.StatusMensagem;
import com.agrotis.agroplatform.integracao.domain.repository.LoteIntegracaoRepository;
import com.agrotis.agroplatform.integracao.domain.repository.MensagemIntegracaoRepository;
import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import java.time.Instant;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessadorMensagens {

    private final MensagemIntegracaoRepository mensagemRepository;
    private final LoteIntegracaoRepository loteRepository;
    private final SincronizadorCadastro sincronizador;
    private final IntegracaoProperties properties;

    @Transactional
    public boolean processarProxima() {
        Optional<MensagemIntegracao> proxima = mensagemRepository.buscarProximaPendente(Instant.now());
        if (proxima.isEmpty()) {
            return false;
        }

        MensagemIntegracao mensagem = proxima.get();
        LoteIntegracao lote = loteRepository.findById(mensagem.getLoteId()).orElseThrow();
        MDC.put("loteId", String.valueOf(lote.getId()));
        MDC.put("mensagemId", String.valueOf(mensagem.getId()));
        MDC.put("externalId", mensagem.getExternalId());
        try {
            processar(mensagem, lote);
            mensagemRepository.save(mensagem);
            return true;
        } finally {
            MDC.remove("loteId");
            MDC.remove("mensagemId");
            MDC.remove("externalId");
        }
    }

    private void processar(MensagemIntegracao mensagem, LoteIntegracao lote) {
        try {
            ResultadoProcessamento resultado = sincronizador.sincronizar(
                    lote.getSistemaOrigem(), lote.getTipoEntidade(), mensagem.getPayload());
            mensagem.marcarProcessada(resultado);
            log.info("Mensagem processada: {}", resultado);
        } catch (DomainException e) {
            mensagem.marcarFalhaPermanente(e.getMessage());
            log.warn("Mensagem enviada para a DLQ: {}", e.getMessage());
        } catch (Exception e) {
            mensagem.marcarFalhaTemporaria(descrever(e), properties.retry().maxTentativas(),
                    properties.retry().intervaloBase());
            if (mensagem.getStatus() == StatusMensagem.DLQ) {
                log.error("Tentativas esgotadas ({}), mensagem enviada para a DLQ: {}",
                        mensagem.getTentativas(), mensagem.getUltimoErro());
            } else {
                log.warn("Falha temporária na tentativa {}, nova tentativa em {}: {}",
                        mensagem.getTentativas(), mensagem.getProximaTentativa(), mensagem.getUltimoErro());
            }
        }
    }

    private String descrever(Exception e) {
        Throwable causa = e;
        while (causa.getCause() != null) {
            causa = causa.getCause();
        }
        return causa.getMessage() != null ? causa.getMessage() : causa.getClass().getSimpleName();
    }
}
