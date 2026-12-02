package com.agrotis.agroplatform.integracao.application;

import com.agrotis.agroplatform.integracao.application.dto.LoteRequest;
import com.agrotis.agroplatform.integracao.application.dto.LoteResponse;
import com.agrotis.agroplatform.integracao.domain.model.LoteIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.MensagemIntegracao;
import com.agrotis.agroplatform.integracao.domain.repository.LoteIntegracaoRepository;
import com.agrotis.agroplatform.integracao.domain.repository.MensagemIntegracaoRepository;
import com.agrotis.agroplatform.shared.domain.exception.RecursoNaoEncontradoException;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class IngestaoUseCase {

    private final LoteIntegracaoRepository loteRepository;
    private final MensagemIntegracaoRepository mensagemRepository;

    @Transactional
    public LoteResponse receber(LoteRequest req) {
        LoteIntegracao lote = loteRepository.save(LoteIntegracao.criar(req.sistemaOrigem(), req.tipoEntidade()));

        List<MensagemIntegracao> mensagens = new ArrayList<>();
        for (JsonNode item : req.itens()) {
            String externalId = item.path("id").asText(null);
            mensagens.add(mensagemRepository.save(MensagemIntegracao.criar(lote.getId(), externalId, item.toString())));
        }
        log.info("Lote {} recebido de {} com {} mensagem(ns) do tipo {}",
                lote.getId(), lote.getSistemaOrigem(), mensagens.size(), lote.getTipoEntidade());
        return LoteResponse.fromDomain(lote, mensagens);
    }

    @Transactional(readOnly = true)
    public LoteResponse buscarLote(Long id) {
        LoteIntegracao lote = loteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Lote não encontrado: " + id));
        return LoteResponse.fromDomain(lote, mensagemRepository.findByLoteId(id));
    }
}
