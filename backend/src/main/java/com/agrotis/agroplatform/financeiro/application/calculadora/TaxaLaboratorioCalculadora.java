package com.agrotis.agroplatform.financeiro.application.calculadora;

import com.agrotis.agroplatform.financeiro.application.FinanceiroProperties;
import com.agrotis.agroplatform.financeiro.domain.CalculadoraFinanceira;
import com.agrotis.agroplatform.financeiro.domain.DadosFinanceirosPort;
import com.agrotis.agroplatform.financeiro.domain.DadosLaboratorio;
import com.agrotis.agroplatform.financeiro.domain.TipoEntidade;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TaxaLaboratorioCalculadora implements CalculadoraFinanceira {

    private final DadosFinanceirosPort dadosPort;
    private final FinanceiroProperties properties;

    @Override
    public TipoEntidade tipo() {
        return TipoEntidade.LABORATORIO;
    }

    @Override
    public Map<Long, BigDecimal> calcular(List<Long> ids) {
        return dadosPort.buscarLaboratorios(ids).stream()
                .collect(Collectors.toMap(DadosLaboratorio::id,
                        l -> properties.laboratorio().aplicar(l.areaTotalHectares())));
    }
}
