package com.agrotis.agroplatform.cadastro.application.dto;

import com.agrotis.agroplatform.cadastro.domain.model.Laboratorio;

public record LaboratorioResponse(
        Long id,
        String nome,
        String inscricaoFiscal,
        String endereco
) {
    public static LaboratorioResponse fromDomain(Laboratorio lab) {
        return new LaboratorioResponse(
                lab.getId(),
                lab.getNome().valor(),
                lab.getInscricaoFiscal().formatado(),
                lab.getEndereco().logradouro()
        );
    }
}