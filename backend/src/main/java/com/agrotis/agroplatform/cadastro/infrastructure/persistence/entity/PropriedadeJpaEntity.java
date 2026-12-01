package com.agrotis.agroplatform.cadastro.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "propriedade")
public class PropriedadeJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(name = "inscricao_fiscal", nullable = false, unique = true, length = 14)
    private String inscricaoFiscal;

    @Column(nullable = false, length = 255)
    private String endereco;

    @Column(name = "produtor_id")
    private Long produtorId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_modified_at")
    private LocalDateTime lastModifiedAt;

    protected PropriedadeJpaEntity() {}

    public PropriedadeJpaEntity(Long id, String nome, String inscricaoFiscal, String endereco,
                                Long produtorId, LocalDateTime createdAt, LocalDateTime lastModifiedAt) {
        this.id = id;
        this.nome = nome;
        this.inscricaoFiscal = inscricaoFiscal;
        this.endereco = endereco;
        this.produtorId = produtorId;
        this.createdAt = createdAt;
        this.lastModifiedAt = lastModifiedAt;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getInscricaoFiscal() { return inscricaoFiscal; }
    public String getEndereco() { return endereco; }
    public Long getProdutorId() { return produtorId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getLastModifiedAt() { return lastModifiedAt; }
}