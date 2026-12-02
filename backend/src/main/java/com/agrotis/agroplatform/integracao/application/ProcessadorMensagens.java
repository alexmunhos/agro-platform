package com.agrotis.agroplatform.integracao.application;

import com.agrotis.agroplatform.integracao.domain.model.LoteIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.MensagemIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.ResultadoProcessamento;
import com.agrotis.agroplatform.integracao.domain.repository.LoteIntegracaoRepository;
import com.agrotis.agroplatform.integracao.domain.repository.MensagemIntegracaoRepository;
import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import java.time.Instant;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        try {
            ResultadoProcessamento resultado = sincronizador.sincronizar(
                    lote.getSistemaOrigem(), lote.getTipoEntidade(), mensagem.getPayload());
            mensagem.marcarProcessada(resultado);
        } catch (DomainException e) {
            mensagem.marcarFalhaPermanente(e.getMessage());
        } catch (Exception e) {
            mensagem.marcarFalhaTemporaria(descrever(e), properties.retry().maxTentativas(),
                    properties.retry().intervaloBase());
        }
        mensagemRepository.save(mensagem);
        return true;
    }

    private String descrever(Exception e) {
        Throwable causa = e;
        while (causa.getCause() != null) {
            causa = causa.getCause();
        }
        return causa.getMessage() != null ? causa.getMessage() : causa.getClass().getSimpleName();
    }
}
