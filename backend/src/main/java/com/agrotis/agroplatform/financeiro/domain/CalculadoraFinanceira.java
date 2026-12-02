package com.agrotis.agroplatform.financeiro.domain;

import com.agrotis.agroplatform.shared.domain.TipoEntidade;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface CalculadoraFinanceira {

    TipoEntidade tipo();

    Map<Long, BigDecimal> calcular(List<Long> ids);
}
