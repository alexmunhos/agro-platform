package com.agrotis.agroplatform.integracao.application;

import com.agrotis.agroplatform.integracao.application.dto.LaboratorioIntegracao;
import com.agrotis.agroplatform.integracao.application.dto.ProdutorIntegracao;
import com.agrotis.agroplatform.integracao.application.dto.PropriedadeIntegracao;
import com.agrotis.agroplatform.integracao.application.sincronizacao.Sincronizado;
import com.agrotis.agroplatform.integracao.application.sincronizacao.SincronizadorLaboratorio;
import com.agrotis.agroplatform.integracao.application.sincronizacao.SincronizadorProdutor;
import com.agrotis.agroplatform.integracao.application.sincronizacao.SincronizadorPropriedade;
import com.agrotis.agroplatform.integracao.domain.model.ResultadoProcessamento;
import com.agrotis.agroplatform.shared.domain.TipoEntidade;
import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class SincronizadorCadastro {

    private final ObjectMapper objectMapper;
    private final SincronizadorLaboratorio sincronizadorLaboratorio;
    private final SincronizadorPropriedade sincronizadorPropriedade;
    private final SincronizadorProdutor sincronizadorProdutor;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ResultadoProcessamento sincronizar(String sistemaOrigem, TipoEntidade tipo, String payload) {
        Sincronizado sincronizado = switch (tipo) {
            case LABORATORIO -> sincronizadorLaboratorio.sincronizar(sistemaOrigem, ler(payload, LaboratorioIntegracao.class));
            case PROPRIEDADE -> sincronizadorPropriedade.sincronizar(sistemaOrigem, ler(payload, PropriedadeIntegracao.class));
            case PRODUTOR -> sincronizadorProdutor.sincronizar(sistemaOrigem, ler(payload, ProdutorIntegracao.class));
        };
        return sincronizado.resultado();
    }

    private <T> T ler(String payload, Class<T> tipo) {
        try {
            return objectMapper.readValue(payload, tipo);
        } catch (JsonProcessingException e) {
            throw new DomainException("Payload inválido: " + e.getOriginalMessage());
        }
    }
}
