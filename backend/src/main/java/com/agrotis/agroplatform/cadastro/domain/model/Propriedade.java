package com.agrotis.agroplatform.cadastro.domain.model;

import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import com.agrotis.agroplatform.shared.domain.valueobject.Endereco;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import java.time.LocalDateTime;

public class Propriedade {

    private Long id;
    private String nome;
    private InscricaoFiscal inscricaoFiscal;
    private Endereco endereco;
    private Long produtorId;
    private LocalDateTime createdAt;
    private LocalDateTime lastModifiedAt;

    public Propriedade(Long id, String nome, InscricaoFiscal inscricaoFiscal, Endereco endereco,
                       Long produtorId, LocalDateTime createdAt, LocalDateTime lastModifiedAt) {
        validarCamposObrigatorios(nome, inscricaoFiscal, endereco);
        this.id = id;
        this.nome = nome.trim();
        this.inscricaoFiscal = inscricaoFiscal;
        this.endereco = endereco;
        this.produtorId = produtorId;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        this.lastModifiedAt = lastModifiedAt;
    }

    public static Propriedade criar(String nome, InscricaoFiscal inscricaoFiscal, Endereco endereco) {
        return new Propriedade(null, nome, inscricaoFiscal, endereco, null, LocalDateTime.now(), null);
    }

    public void atualizar(String nome, InscricaoFiscal inscricaoFiscal, Endereco endereco) {
        validarCamposObrigatorios(nome, inscricaoFiscal, endereco);
        this.nome = nome.trim();
        this.inscricaoFiscal = inscricaoFiscal;
        this.endereco = endereco;
        this.lastModifiedAt = LocalDateTime.now();
    }

    public void vincularProdutor(Long produtorId) {
        this.produtorId = produtorId;
        this.lastModifiedAt = LocalDateTime.now();
    }

    public void desvincularProdutor() {
        this.produtorId = null;
        this.lastModifiedAt = LocalDateTime.now();
    }

    private void validarCamposObrigatorios(String nome, InscricaoFiscal inscricaoFiscal, Endereco endereco) {
        if (nome == null || nome.isBlank()) {
            throw new DomainException("Nome da propriedade é obrigatório.");
        }
        if (inscricaoFiscal == null) {
            throw new DomainException("Inscrição fiscal da propriedade é obrigatória.");
        }
        if (endereco == null) {
            throw new DomainException("Endereço da propriedade é obrigatório.");
        }
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public InscricaoFiscal getInscricaoFiscal() { return inscricaoFiscal; }
    public Endereco getEndereco() { return endereco; }
    public Long getProdutorId() { return produtorId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getLastModifiedAt() { return lastModifiedAt; }
}