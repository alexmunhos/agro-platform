package com.agrotis.agroplatform.shared.domain.valueobject;

import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InscricaoFiscalTest {

    @Test
    void aceitaCpfValidoComOuSemMascara() {
        InscricaoFiscal comMascara = new InscricaoFiscal("529.982.247-25");
        InscricaoFiscal semMascara = new InscricaoFiscal("52998224725");

        assertThat(comMascara.valor()).isEqualTo("52998224725");
        assertThat(comMascara).isEqualTo(semMascara);
        assertThat(comMascara.tipo()).isEqualTo(InscricaoFiscal.Tipo.CPF);
        assertThat(comMascara.formatado()).isEqualTo("529.982.247-25");
    }

    @Test
    void aceitaCnpjValido() {
        InscricaoFiscal cnpj = new InscricaoFiscal("11222333000181");

        assertThat(cnpj.tipo()).isEqualTo(InscricaoFiscal.Tipo.CNPJ);
        assertThat(cnpj.formatado()).isEqualTo("11.222.333/0001-81");
    }

    @ParameterizedTest
    @ValueSource(strings = {"123.456.789-00", "987.654.321-11", "11.222.333/0001-44"})
    void rejeitaDigitoVerificadorInvalido(String documento) {
        assertThatThrownBy(() -> new InscricaoFiscal(documento))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("dígito verificador");
    }

    @Test
    void rejeitaDigitosRepetidos() {
        assertThatThrownBy(() -> new InscricaoFiscal("111.111.111-11"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("dígitos repetidos");
    }

    @ParameterizedTest
    @ValueSource(strings = {"123", "1234567890123", "123456789012345"})
    void rejeitaQuantidadeDeDigitosErrada(String documento) {
        assertThatThrownBy(() -> new InscricaoFiscal(documento))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("11 (CPF) ou 14 (CNPJ)");
    }

    @Test
    void rejeitaValorVazio() {
        assertThatThrownBy(() -> new InscricaoFiscal(" ")).isInstanceOf(DomainException.class);
    }
}
