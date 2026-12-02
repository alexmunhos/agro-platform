package com.agrotis.agroplatform.cadastro.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "produtor")
@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProdutorJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(name = "inscricao_fiscal", nullable = false, unique = true, length = 14)
    private String inscricaoFiscal;

    @Column(nullable = false, length = 255)
    private String endereco;

    @Column(name = "data_inicial", nullable = false)
    private Instant dataInicial;

    @Column(name = "data_final", nullable = false)
    private Instant dataFinal;

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    @Column(name = "valor_producao", nullable = false, precision = 15, scale = 2)
    private BigDecimal valorProducao;

    @Column(name = "percentual_comissao", nullable = false, precision = 5, scale = 2)
    private BigDecimal percentualComissao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "laboratorio_id", nullable = false)
    private LaboratorioJpaEntity laboratorio;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_modified_at")
    private LocalDateTime lastModifiedAt;

}