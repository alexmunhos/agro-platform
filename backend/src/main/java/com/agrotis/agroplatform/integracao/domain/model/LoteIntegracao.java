package com.agrotis.agroplatform.integracao.domain.model;

import com.agrotis.agroplatform.shared.domain.TipoEntidade;
import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoteIntegracao {

    private Long id;
    private String sistemaOrigem;
    private TipoEntidade tipoEntidade;
    private Instant recebidoEm;

    public static LoteIntegracao criar(String sistemaOrigem, TipoEntidade tipoEntidade) {
        if (sistemaOrigem == null || sistemaOrigem.isBlank()) {
            throw new DomainException("Sistema de origem é obrigatório.");
        }
        if (tipoEntidade == null) {
            throw new DomainException("Tipo de entidade é obrigatório.");
        }
        return new LoteIntegracao(null, sistemaOrigem.trim().toUpperCase(), tipoEntidade, Instant.now());
    }
}
