package com.agrotis.agroplatform.financeiro.application.calculadora;

import com.agrotis.agroplatform.financeiro.domain.CalculadoraFinanceira;
import com.agrotis.agroplatform.financeiro.domain.DadosFinanceirosPort;
import com.agrotis.agroplatform.financeiro.domain.DadosProdutor;
import com.agrotis.agroplatform.financeiro.domain.TipoEntidade;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ComissaoProducaoCalculadora implements CalculadoraFinanceira {

    private static final BigDecimal CEM = new BigDecimal("100");

    private final DadosFinanceirosPort dadosPort;

    @Override
    public TipoEntidade tipo() {
        return TipoEntidade.PRODUTOR;
    }

    @Override
    public Map<Long, BigDecimal> calcular(List<Long> ids) {
        return dadosPort.buscarProdutores(ids).stream()
                .collect(Collectors.toMap(DadosProdutor::id, this::comissao));
    }

    private BigDecimal comissao(DadosProdutor produtor) {
        return produtor.valorProducao()
                .multiply(produtor.percentualComissao())
                .divide(CEM, 2, RoundingMode.HALF_EVEN);
    }
}
