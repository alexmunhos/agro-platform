package com.agrotis.agroplatform.integracao.application.sincronizacao;

import com.agrotis.agroplatform.integracao.domain.model.ResultadoProcessamento;

public record Sincronizado(Long id, ResultadoProcessamento resultado) {

    public static Sincronizado criado(Long id) {
        return new Sincronizado(id, ResultadoProcessamento.CRIADO);
    }

    public static Sincronizado atualizado(Long id) {
        return new Sincronizado(id, ResultadoProcessamento.ATUALIZADO);
    }

    public static Sincronizado vinculado(Long id) {
        return new Sincronizado(id, ResultadoProcessamento.VINCULADO);
    }

    public static Sincronizado semAlteracao(Long id) {
        return new Sincronizado(id, ResultadoProcessamento.SEM_ALTERACAO);
    }

    public static <T> T valorOu(T externo, T interno) {
        return externo != null ? externo : interno;
    }
}
