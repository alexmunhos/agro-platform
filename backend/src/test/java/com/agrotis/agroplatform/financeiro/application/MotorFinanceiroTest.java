package com.agrotis.agroplatform.financeiro.application;

import com.agrotis.agroplatform.financeiro.application.calculadora.ComissaoProducaoCalculadora;
import com.agrotis.agroplatform.financeiro.application.calculadora.TaxaLaboratorioCalculadora;
import com.agrotis.agroplatform.financeiro.application.calculadora.TaxaPropriedadeCalculadora;
import com.agrotis.agroplatform.financeiro.domain.DadosFinanceirosPort;
import com.agrotis.agroplatform.financeiro.domain.DadosLaboratorio;
import com.agrotis.agroplatform.financeiro.domain.DadosProdutor;
import com.agrotis.agroplatform.financeiro.domain.DadosPropriedade;
import com.agrotis.agroplatform.financeiro.domain.Taxas;
import com.agrotis.agroplatform.shared.domain.TipoEntidade;
import com.agrotis.agroplatform.shared.domain.exception.RecursoNaoEncontradoException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MotorFinanceiroTest {

    private final DadosFinanceirosPort dados = new DadosFinanceirosPort() {
        @Override
        public List<DadosProdutor> buscarProdutores(List<Long> ids) {
            return List.of(new DadosProdutor(1L, new BigDecimal("100000"), new BigDecimal("2.5")))
                    .stream().filter(p -> ids.contains(p.id())).toList();
        }

        @Override
        public List<DadosPropriedade> buscarPropriedades(List<Long> ids) {
            return List.of(new DadosPropriedade(1L, new BigDecimal("150.5")))
                    .stream().filter(p -> ids.contains(p.id())).toList();
        }

        @Override
        public List<DadosLaboratorio> buscarLaboratorios(List<Long> ids) {
            return List.of(new DadosLaboratorio(1L, new BigDecimal("200")), new DadosLaboratorio(2L, BigDecimal.ZERO))
                    .stream().filter(l -> ids.contains(l.id())).toList();
        }
    };

    private final FinanceiroProperties properties = new FinanceiroProperties(
            new Taxas(new BigDecimal("500.00"), new BigDecimal("12.50")),
            new Taxas(new BigDecimal("2000.00"), new BigDecimal("3.00")));

    private final MotorFinanceiro motor = new MotorFinanceiro(List.of(
            new ComissaoProducaoCalculadora(dados),
            new TaxaPropriedadeCalculadora(dados, properties),
            new TaxaLaboratorioCalculadora(dados, properties)));

    @Test
    void produtorRecebeComissaoSobreAProducao() {
        assertThat(motor.calcular(TipoEntidade.PRODUTOR, 1L)).isEqualByComparingTo("2500.00");
    }

    @Test
    void propriedadePagaTaxaOperacionalMaisTaxaPorHectare() {
        assertThat(motor.calcular(TipoEntidade.PROPRIEDADE, 1L)).isEqualByComparingTo("2381.25");
    }

    @Test
    void laboratorioPagaTaxaSobreAAreaTotalDosSeusProdutores() {
        assertThat(motor.calcular(TipoEntidade.LABORATORIO, 1L)).isEqualByComparingTo("2600.00");
        assertThat(motor.calcular(TipoEntidade.LABORATORIO, 2L)).isEqualByComparingTo("2000.00");
    }

    @Test
    void calculaVariosIdsDeUmaVez() {
        Map<Long, BigDecimal> valores = motor.calcular(TipoEntidade.LABORATORIO, List.of(1L, 2L));

        assertThat(valores).containsOnlyKeys(1L, 2L);
    }

    @Test
    void listaVaziaNaoConsultaNada() {
        assertThat(motor.calcular(TipoEntidade.PRODUTOR, List.of())).isEmpty();
    }

    @Test
    void entidadeInexistenteGeraNaoEncontrado() {
        assertThatThrownBy(() -> motor.calcular(TipoEntidade.PRODUTOR, 99L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void naoAceitaDuasCalculadorasParaOMesmoTipo() {
        assertThatThrownBy(() -> new MotorFinanceiro(List.of(
                new ComissaoProducaoCalculadora(dados),
                new ComissaoProducaoCalculadora(dados))))
                .isInstanceOf(IllegalStateException.class);
    }
}
