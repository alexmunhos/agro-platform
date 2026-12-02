package com.agrotis.agroplatform.cadastro.application.dto;

import com.agrotis.agroplatform.cadastro.domain.model.Produtor;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;


public record ProdutorResponse(
        Long id,
        String nome,
        String inscricaoFiscal,
        String endereco,
        Instant dataInicial,
        Instant dataFinal,
        String observacoes,
        BigDecimal valorProducao,
        BigDecimal percentualComissao,
        LaboratorioResponse laboratorio,
        List<PropriedadeResponse> propriedades
) {
    public static ProdutorResponse fromDomain(Produtor p) {
        return new ProdutorResponse(
                p.getId(),
                p.getNome().valor(),
                p.getInscricaoFiscal().formatado(),
                p.getEndereco().logradouro(),
                p.getDataInicial(),
                p.getDataFinal(),
                p.getObservacoes(),
                p.getValorProducao(),
                p.getPercentualComissao(),
                LaboratorioResponse.fromDomain(p.getLaboratorio()),
                p.getPropriedades().stream().map(PropriedadeResponse::fromDomain).toList()
        );
    }
}