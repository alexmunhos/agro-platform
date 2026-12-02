package com.agrotis.agroplatform.integracao.domain.model;

import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

class MensagemIntegracaoTest {

    private static final Duration INTERVALO_BASE = Duration.ofSeconds(5);

    @Test
    void novaMensagemFicaPendenteParaProcessarAgora() {
        MensagemIntegracao mensagem = MensagemIntegracao.criar(1L, "L-1", "{}");

        assertThat(mensagem.getStatus()).isEqualTo(StatusMensagem.PENDENTE);
        assertThat(mensagem.getTentativas()).isZero();
        assertThat(mensagem.getProximaTentativa()).isCloseTo(Instant.now(), within(1, ChronoUnit.SECONDS));
    }

    @Test
    void falhaTemporariaAgendaNovaTentativaComBackoffExponencial() {
        MensagemIntegracao mensagem = MensagemIntegracao.criar(1L, "L-1", "{}");

        mensagem.marcarFalhaTemporaria("banco fora", 5, INTERVALO_BASE);
        assertThat(mensagem.getStatus()).isEqualTo(StatusMensagem.PENDENTE);
        assertThat(mensagem.getProximaTentativa()).isCloseTo(Instant.now().plusSeconds(5), within(1, ChronoUnit.SECONDS));

        mensagem.marcarFalhaTemporaria("banco fora", 5, INTERVALO_BASE);
        assertThat(mensagem.getProximaTentativa()).isCloseTo(Instant.now().plusSeconds(10), within(1, ChronoUnit.SECONDS));

        mensagem.marcarFalhaTemporaria("banco fora", 5, INTERVALO_BASE);
        assertThat(mensagem.getProximaTentativa()).isCloseTo(Instant.now().plusSeconds(20), within(1, ChronoUnit.SECONDS));
        assertThat(mensagem.getTentativas()).isEqualTo(3);
        assertThat(mensagem.getUltimoErro()).isEqualTo("banco fora");
    }

    @Test
    void vaiParaDlqQuandoEsgotaAsTentativas() {
        MensagemIntegracao mensagem = MensagemIntegracao.criar(1L, "L-1", "{}");

        for (int i = 0; i < 3; i++) {
            mensagem.marcarFalhaTemporaria("banco fora", 3, INTERVALO_BASE);
        }

        assertThat(mensagem.getStatus()).isEqualTo(StatusMensagem.DLQ);
        assertThat(mensagem.getTentativas()).isEqualTo(3);
    }

    @Test
    void falhaPermanenteVaiDiretoParaDlq() {
        MensagemIntegracao mensagem = MensagemIntegracao.criar(1L, "L-1", "{}");

        mensagem.marcarFalhaPermanente("CPF inválido");

        assertThat(mensagem.getStatus()).isEqualTo(StatusMensagem.DLQ);
        assertThat(mensagem.getTentativas()).isEqualTo(1);
    }

    @Test
    void reprocessarDevolveParaAFilaComPayloadCorrigido() {
        MensagemIntegracao mensagem = MensagemIntegracao.criar(1L, null, "{\"nome\":\"x\"}");
        mensagem.marcarFalhaPermanente("Campo 'id' obrigatório");

        mensagem.reprocessar("L-9", "{\"id\":\"L-9\"}");

        assertThat(mensagem.getStatus()).isEqualTo(StatusMensagem.PENDENTE);
        assertThat(mensagem.getTentativas()).isZero();
        assertThat(mensagem.getExternalId()).isEqualTo("L-9");
        assertThat(mensagem.getPayload()).isEqualTo("{\"id\":\"L-9\"}");
    }

    @Test
    void naoReprocessaMensagemForaDaDlq() {
        MensagemIntegracao mensagem = MensagemIntegracao.criar(1L, "L-1", "{}");
        mensagem.marcarProcessada(ResultadoProcessamento.CRIADO);

        assertThatThrownBy(() -> mensagem.reprocessar(null, null))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("DLQ");
    }
}
