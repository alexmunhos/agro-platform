package com.agrotis.agroplatform.cadastro.application.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ProdutorRequest(
        @NotBlank String nome,
        @NotBlank String inscricaoFiscal,
        @NotBlank String endereco,
        @NotNull Instant dataInicial,
        @NotNull Instant dataFinal,
        String observacoes,
        @PositiveOrZero BigDecimal valorProducao,
        @DecimalMin("0") @DecimalMax("100") BigDecimal percentualComissao,
        @NotNull Long laboratorioId,
        List<Long> propriedadeIds
) {}
