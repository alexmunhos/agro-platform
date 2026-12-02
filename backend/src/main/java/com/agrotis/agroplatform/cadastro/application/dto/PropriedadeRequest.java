package com.agrotis.agroplatform.cadastro.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record PropriedadeRequest(
        @NotBlank String nome,
        @NotBlank String inscricaoFiscal,
        @NotBlank String endereco,
        @PositiveOrZero BigDecimal areaHectares
) {}
