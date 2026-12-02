package com.agrotis.agroplatform.integracao.application;

import com.agrotis.agroplatform.integracao.domain.model.LoteIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.MensagemIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.ResultadoProcessamento;
import com.agrotis.agroplatform.integracao.domain.repository.LoteIntegracaoRepository;
import com.agrotis.agroplatform.integracao.domain.repository.MensagemIntegracaoRepository;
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
        } catch (Exception e) {
            mensagem.marcarFalha(e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());
        }
        mensagemRepository.save(mensagem);
        return true;
    }
}
