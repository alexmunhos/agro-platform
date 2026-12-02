package com.agrotis.agroplatform.shared.domain.valueobject;

import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NomeEnderecoTest {

    @Test
    void removeEspacosDoComecoEDoFimMasMantemOsDoMeio() {
        assertThat(new Nome("  Manoel da Silva  ").valor()).isEqualTo("Manoel da Silva");
        assertThat(new Endereco("  Rodovia BR 101, Km 45  ").logradouro()).isEqualTo("Rodovia BR 101, Km 45");
    }

    @Test
    void saoIguaisQuandoOValorEhIgual() {
        assertThat(new Nome("Fazenda Sol")).isEqualTo(new Nome(" Fazenda Sol "));
    }

    @Test
    void naoAceitamValorVazio() {
        assertThatThrownBy(() -> new Nome(" ")).isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> new Endereco(null)).isInstanceOf(DomainException.class);
    }

    @Test
    void respeitamOTamanhoMaximoDaColuna() {
        assertThat(new Nome("A".repeat(150)).valor()).hasSize(150);
        assertThatThrownBy(() -> new Nome("A".repeat(151)))
                .isInstanceOf(DomainException.class)
                .hasMessage("Nome deve ter no máximo 150 caracteres.");
        assertThatThrownBy(() -> new Endereco("A".repeat(256)))
                .isInstanceOf(DomainException.class)
                .hasMessage("Endereço deve ter no máximo 255 caracteres.");
    }
}
