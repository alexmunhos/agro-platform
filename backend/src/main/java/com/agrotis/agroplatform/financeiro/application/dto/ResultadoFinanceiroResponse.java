package com.agrotis.agroplatform.financeiro.application.dto;

import com.agrotis.agroplatform.shared.domain.TipoEntidade;
import java.math.BigDecimal;

public record ResultadoFinanceiroResponse(TipoEntidade tipo, Long id, BigDecimal valor) {}
