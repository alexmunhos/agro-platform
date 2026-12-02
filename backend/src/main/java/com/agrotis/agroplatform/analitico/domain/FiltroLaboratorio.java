package com.agrotis.agroplatform.analitico.domain;

import java.time.Instant;

public record FiltroLaboratorio(
        Instant dataInicialInicio,
        Instant dataInicialFim,
        Instant dataFinalInicio,
        Instant dataFinalFim,
        String buscaTexto,
        Long qtdMinimaProdutores
) {

    public boolean temFiltroDataInicial() {
        return dataInicialInicio != null || dataInicialFim != null;
    }
}
