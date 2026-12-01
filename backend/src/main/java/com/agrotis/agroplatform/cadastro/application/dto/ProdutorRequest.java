package com.agrotis.agroplatform.cadastro.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

public record ProdutorRequest(
        @NotBlank String nome,
        @NotBlank String inscricaoFiscal,
        @NotBlank String endereco,
        @NotNull LocalDateTime dataInicial,
        @NotNull LocalDateTime dataFinal,
        String observacoes,
        @NotNull Long laboratorioId,
        List<Long> propriedadeIds
) {}