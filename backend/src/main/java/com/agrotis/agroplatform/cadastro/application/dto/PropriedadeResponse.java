package com.agrotis.agroplatform.cadastro.application.dto;

import com.agrotis.agroplatform.cadastro.domain.model.Propriedade;
import java.math.BigDecimal;

public record PropriedadeResponse(
        Long id,
        String nome,
        String inscricaoFiscal,
        String endereco,
        BigDecimal areaHectares,
        Long produtorId
) {
    public static PropriedadeResponse fromDomain(Propriedade prop) {
        return new PropriedadeResponse(
                prop.getId(),
                prop.getNome().valor(),
                prop.getInscricaoFiscal().formatado(),
                prop.getEndereco().logradouro(),
                prop.getAreaHectares(),
                prop.getProdutorId()
        );
    }
}