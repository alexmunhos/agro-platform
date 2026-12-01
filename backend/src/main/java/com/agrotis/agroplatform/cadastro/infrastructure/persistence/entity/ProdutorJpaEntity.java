package com.agrotis.agroplatform.cadastro.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "produtor")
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
    private LocalDateTime dataInicial;

    @Column(name = "data_final", nullable = false)
    private LocalDateTime dataFinal;

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "laboratorio_id", nullable = false)
    private LaboratorioJpaEntity laboratorio;

    @OneToMany
    @JoinColumn(name = "produtor_id")
    private List<PropriedadeJpaEntity> propriedades = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_modified_at")
    private LocalDateTime lastModifiedAt;

    protected ProdutorJpaEntity() {}

    public ProdutorJpaEntity(Long id, String nome, String inscricaoFiscal, String endereco,
                             LocalDateTime dataInicial, LocalDateTime dataFinal, String observacoes,
                             LaboratorioJpaEntity laboratorio, List<PropriedadeJpaEntity> propriedades,
                             LocalDateTime createdAt, LocalDateTime lastModifiedAt) {
        this.id = id;
        this.nome = nome;
        this.inscricaoFiscal = inscricaoFiscal;
        this.endereco = endereco;
        this.dataInicial = dataInicial;
        this.dataFinal = dataFinal;
        this.observacoes = observacoes;
        this.laboratorio = laboratorio;
        this.propriedades = propriedades != null ? propriedades : new ArrayList<>();
        this.createdAt = createdAt;
        this.lastModifiedAt = lastModifiedAt;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getInscricaoFiscal() { return inscricaoFiscal; }
    public String getEndereco() { return endereco; }
    public LocalDateTime getDataInicial() { return dataInicial; }
    public LocalDateTime getDataFinal() { return dataFinal; }
    public String getObservacoes() { return observacoes; }
    public LaboratorioJpaEntity getLaboratorio() { return laboratorio; }
    public List<PropriedadeJpaEntity> getPropriedades() { return propriedades; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getLastModifiedAt() { return lastModifiedAt; }
}