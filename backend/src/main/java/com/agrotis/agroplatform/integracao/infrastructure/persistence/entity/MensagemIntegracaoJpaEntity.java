package com.agrotis.agroplatform.integracao.infrastructure.persistence.entity;

import com.agrotis.agroplatform.integracao.domain.model.ResultadoProcessamento;
import com.agrotis.agroplatform.integracao.domain.model.StatusMensagem;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "mensagem_integracao")
@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MensagemIntegracaoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lote_id", nullable = false)
    private Long loteId;

    @Column(name = "external_id", length = 100)
    private String externalId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusMensagem status;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ResultadoProcessamento resultado;

    @Column(nullable = false)
    private int tentativas;

    @Column(name = "proxima_tentativa", nullable = false)
    private Instant proximaTentativa;

    @Column(name = "ultimo_erro", columnDefinition = "TEXT")
    private String ultimoErro;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    @Column(name = "processado_em")
    private Instant processadoEm;
}
