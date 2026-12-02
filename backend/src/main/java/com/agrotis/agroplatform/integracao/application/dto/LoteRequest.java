package com.agrotis.agroplatform.integracao.application.dto;

import com.agrotis.agroplatform.shared.domain.TipoEntidade;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record LoteRequest(
        @NotBlank String sistemaOrigem,
        @NotNull TipoEntidade tipoEntidade,
        @NotEmpty List<JsonNode> itens
) {}
