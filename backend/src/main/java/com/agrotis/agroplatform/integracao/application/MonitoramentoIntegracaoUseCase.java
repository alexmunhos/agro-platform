package com.agrotis.agroplatform.integracao.application;

import com.agrotis.agroplatform.integracao.application.dto.LoteResponse;
import com.agrotis.agroplatform.integracao.application.dto.MensagemResponse;
import com.agrotis.agroplatform.integracao.domain.model.LoteIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.LoteResumo;
import com.agrotis.agroplatform.integracao.domain.model.MensagemIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.StatusMensagem;
import com.agrotis.agroplatform.integracao.domain.repository.LoteIntegracaoRepository;
import com.agrotis.agroplatform.integracao.domain.repository.MensagemIntegracaoRepository;
import com.agrotis.agroplatform.shared.domain.exception.RecursoNaoEncontradoException;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class MonitoramentoIntegracaoUseCase {

    private final LoteIntegracaoRepository loteRepository;
    private final MensagemIntegracaoRepository mensagemRepository;

    @Transactional(readOnly = true)
    public List<LoteResumo> listarLotes() {
        return loteRepository.listarResumos();
    }

    @Transactional(readOnly = true)
    public List<MensagemResponse> listarMensagens(StatusMensagem status) {
        return mensagemRepository.findByStatus(status).stream().map(MensagemResponse::fromDomain).toList();
    }

    @Transactional
    public MensagemResponse reprocessarMensagem(Long id, JsonNode payloadCorrigido) {
        MensagemIntegracao mensagem = mensagemRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Mensagem não encontrada: " + id));

        if (payloadCorrigido == null || payloadCorrigido.isNull()) {
            mensagem.reprocessar(null, null);
        } else {
            mensagem.reprocessar(payloadCorrigido.path("id").asText(null), payloadCorrigido.toString());
        }
        log.info("Mensagem {} devolvida para a fila{}", id, payloadCorrigido != null ? " com payload corrigido" : "");
        return MensagemResponse.fromDomain(mensagemRepository.save(mensagem));
    }

    @Transactional
    public LoteResponse reprocessarFalhasDoLote(Long loteId) {
        LoteIntegracao lote = loteRepository.findById(loteId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Lote não encontrado: " + loteId));

        List<MensagemIntegracao> falhas = mensagemRepository.findByLoteIdAndStatus(loteId, StatusMensagem.DLQ);
        for (MensagemIntegracao mensagem : falhas) {
            mensagem.reprocessar(null, null);
            mensagemRepository.save(mensagem);
        }
        log.info("{} falha(s) do lote {} devolvida(s) para a fila", falhas.size(), loteId);
        return LoteResponse.fromDomain(lote, mensagemRepository.findByLoteId(loteId));
    }
}
