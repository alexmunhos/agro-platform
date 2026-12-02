package com.agrotis.agroplatform.integracao.domain.model;

import com.agrotis.agroplatform.shared.domain.TipoEntidade;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class VinculoExterno {

    private Long id;
    private String sistemaOrigem;
    private TipoEntidade tipoEntidade;
    private String externalId;
    private Long entidadeId;
    private String payloadHash;
    private Instant atualizadoEm;

    public static VinculoExterno criar(String sistemaOrigem, TipoEntidade tipoEntidade, String externalId,
                                       Long entidadeId, String payloadHash) {
        return new VinculoExterno(null, sistemaOrigem, tipoEntidade, externalId, entidadeId, payloadHash, Instant.now());
    }

    public boolean mesmoPayload(String hash) {
        return payloadHash.equals(hash);
    }

    public void atualizar(Long entidadeId, String payloadHash) {
        this.entidadeId = entidadeId;
        this.payloadHash = payloadHash;
        this.atualizadoEm = Instant.now();
    }
}
