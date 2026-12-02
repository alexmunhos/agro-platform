package com.agrotis.agroplatform.cadastro.domain.model;

import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import com.agrotis.agroplatform.shared.domain.valueobject.Endereco;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import com.agrotis.agroplatform.shared.domain.valueobject.Nome;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProdutorTest {

    private final Laboratorio laboratorio = Laboratorio.criar(new Nome("Lab"), new InscricaoFiscal("11222333000181"),
            new Endereco("Av. Central"));
    private final Instant inicio = Instant.parse("2026-06-11T12:00:00Z");
    private final Instant fim = Instant.parse("2026-06-15T18:00:00Z");

    @Test
    void criaProdutorValido() {
        Produtor produtor = criar(inicio, fim, new BigDecimal("1000"), new BigDecimal("2.5"), laboratorio);

        assertThat(produtor.getNome().valor()).isEqualTo("Manoel");
        assertThat(produtor.getLaboratorio()).isEqualTo(laboratorio);
        assertThat(produtor.getPercentualComissao()).isEqualByComparingTo("2.5");
    }

    @Test
    void camposFinanceirosNulosViramZero() {
        Produtor produtor = criar(inicio, fim, null, null, laboratorio);

        assertThat(produtor.getValorProducao()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(produtor.getPercentualComissao()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void rejeitaDataFinalAntesDaInicial() {
        assertThatThrownBy(() -> criar(fim, inicio, null, null, laboratorio))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Data final");
    }

    @Test
    void exigeLaboratorio() {
        assertThatThrownBy(() -> criar(inicio, fim, null, null, null))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("laboratório");
    }

    @Test
    void rejeitaPercentualForaDoIntervalo() {
        assertThatThrownBy(() -> criar(inicio, fim, null, new BigDecimal("100.01"), laboratorio))
                .isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> criar(inicio, fim, null, new BigDecimal("-1"), laboratorio))
                .isInstanceOf(DomainException.class);
    }

    @Test
    void rejeitaValorDeProducaoNegativo() {
        assertThatThrownBy(() -> criar(inicio, fim, new BigDecimal("-0.01"), null, laboratorio))
                .isInstanceOf(DomainException.class);
    }

    private Produtor criar(Instant dataInicial, Instant dataFinal, BigDecimal valorProducao,
                           BigDecimal percentualComissao, Laboratorio laboratorio) {
        return Produtor.criar(new Nome(" Manoel "), new InscricaoFiscal("52998224725"), new Endereco("Rua 1"),
                dataInicial, dataFinal, null, valorProducao, percentualComissao, laboratorio, List.of());
    }
}
