package com.agrotis.agroplatform.cadastro.application.dto;

import com.agrotis.agroplatform.cadastro.domain.model.Produtor;
import java.time.LocalDateTime;
import java.util.List;


public record ProdutorResponse(
        Long id,
        String nome,
        String inscricaoFiscal,
        String endereco,
        LocalDateTime dataInicial,
        LocalDateTime dataFinal,
        String observacoes,
        LaboratorioResponse laboratorio,
        List<PropriedadeResponse> propriedades
) {
    public static ProdutorResponse fromDomain(Produtor p) {
        return new ProdutorResponse(
                p.getId(),
                p.getNome(),
                p.getInscricaoFiscal().formatado(),
                p.getEndereco().logradouro(),
                p.getDataInicial(),
                p.getDataFinal(),
                p.getObservacoes(),
                LaboratorioResponse.fromDomain(p.getLaboratorio()),
                p.getPropriedades().stream().map(PropriedadeResponse::fromDomain).toList()
        );
    }
}