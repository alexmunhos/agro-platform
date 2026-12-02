package com.agrotis.agroplatform.financeiro.application;

import com.agrotis.agroplatform.financeiro.domain.CalculadoraFinanceira;
import com.agrotis.agroplatform.financeiro.domain.TipoEntidade;
import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import com.agrotis.agroplatform.shared.domain.exception.RecursoNaoEncontradoException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MotorFinanceiro {

    private final Map<TipoEntidade, CalculadoraFinanceira> calculadoras;

    public MotorFinanceiro(List<CalculadoraFinanceira> calculadoras) {
        this.calculadoras = calculadoras.stream()
                .collect(Collectors.toMap(CalculadoraFinanceira::tipo, Function.identity()));
    }

    @Transactional(readOnly = true)
    public BigDecimal calcular(TipoEntidade tipo, Long id) {
        BigDecimal valor = calcular(tipo, List.of(id)).get(id);
        if (valor == null) {
            throw new RecursoNaoEncontradoException(tipo + " não encontrado: " + id);
        }
        return valor;
    }

    @Transactional(readOnly = true)
    public Map<Long, BigDecimal> calcular(TipoEntidade tipo, List<Long> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        CalculadoraFinanceira calculadora = calculadoras.get(tipo);
        if (calculadora == null) {
            throw new DomainException("Não existe cálculo financeiro para " + tipo);
        }
        return calculadora.calcular(ids);
    }
}
