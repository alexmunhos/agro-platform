package com.agrotis.agroplatform.cadastro.application.dto;

import jakarta.validation.constraints.NotBlank;

public record PropriedadeRequest(
        @NotBlank String nome,
        @NotBlank String inscricaoFiscal,
        @NotBlank String endereco
) {}