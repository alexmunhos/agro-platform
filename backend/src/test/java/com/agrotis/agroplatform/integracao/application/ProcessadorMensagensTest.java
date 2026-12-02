package com.agrotis.agroplatform.integracao.application;

import com.agrotis.agroplatform.integracao.domain.model.EstrategiaReconciliacao;
import com.agrotis.agroplatform.integracao.domain.model.LoteIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.MensagemIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.ResultadoProcessamento;
import com.agrotis.agroplatform.integracao.domain.model.StatusMensagem;
import com.agrotis.agroplatform.integracao.domain.repository.LoteIntegracaoRepository;
import com.agrotis.agroplatform.integracao.domain.repository.MensagemIntegracaoRepository;
import com.agrotis.agroplatform.shared.domain.TipoEntidade;
import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.CannotAcquireLockException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProcessadorMensagensTest {

    private final MensagemIntegracaoRepository mensagemRepository = mock(MensagemIntegracaoRepository.class);
    private final LoteIntegracaoRepository loteRepository = mock(LoteIntegracaoRepository.class);
    private final SincronizadorCadastro sincronizador = mock(SincronizadorCadastro.class);
    private final IntegracaoProperties properties = new IntegracaoProperties(
            new IntegracaoProperties.Worker(2000, 50),
            new IntegracaoProperties.Retry(5, Duration.ofSeconds(5)),
            EstrategiaReconciliacao.MERGE);

    private final ProcessadorMensagens processador =
            new ProcessadorMensagens(mensagemRepository, loteRepository, sincronizador, properties);

    private MensagemIntegracao mensagem;

    @BeforeEach
    void prepararMensagemPendente() {
        mensagem = MensagemIntegracao.criar(1L, "L-1", "{\"id\":\"L-1\"}");
        when(mensagemRepository.buscarProximaPendente(any())).thenReturn(Optional.of(mensagem));
        when(loteRepository.findById(1L)).thenReturn(Optional.of(
                new LoteIntegracao(1L, "LIMS", TipoEntidade.LABORATORIO, Instant.now())));
    }

    @Test
    void retornaFalsoQuandoNaoHaMensagemPendente() {
        when(mensagemRepository.buscarProximaPendente(any())).thenReturn(Optional.empty());

        assertThat(processador.processarProxima()).isFalse();
    }

    @Test
    void marcaComoProcessadaQuandoSincronizaComSucesso() {
        when(sincronizador.sincronizar(eq("LIMS"), eq(TipoEntidade.LABORATORIO), any()))
                .thenReturn(ResultadoProcessamento.CRIADO);

        assertThat(processador.processarProxima()).isTrue();

        assertThat(mensagem.getStatus()).isEqualTo(StatusMensagem.PROCESSADO);
        assertThat(mensagem.getResultado()).isEqualTo(ResultadoProcessamento.CRIADO);
        verify(mensagemRepository).save(mensagem);
    }

    @Test
    void erroDeRegraDeNegocioVaiDiretoParaDlq() {
        when(sincronizador.sincronizar(any(), any(), any()))
                .thenThrow(new DomainException("Inscrição fiscal inválida"));

        processador.processarProxima();

        assertThat(mensagem.getStatus()).isEqualTo(StatusMensagem.DLQ);
        assertThat(mensagem.getUltimoErro()).isEqualTo("Inscrição fiscal inválida");
    }

    @Test
    void erroPassageiroAgendaNovaTentativa() {
        when(sincronizador.sincronizar(any(), any(), any()))
                .thenThrow(new CannotAcquireLockException("lock timeout"));

        processador.processarProxima();

        assertThat(mensagem.getStatus()).isEqualTo(StatusMensagem.PENDENTE);
        assertThat(mensagem.getTentativas()).isEqualTo(1);
        assertThat(mensagem.getProximaTentativa()).isAfter(Instant.now());
        assertThat(mensagem.getUltimoErro()).isEqualTo("lock timeout");
    }
}
