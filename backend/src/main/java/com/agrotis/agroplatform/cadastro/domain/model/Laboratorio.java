package com.agrotis.agroplatform.cadastro.domain.model;

import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import com.agrotis.agroplatform.shared.domain.valueobject.Endereco;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import java.time.LocalDateTime;

public class Laboratorio {

    private Long id;
    private String nome;
    private InscricaoFiscal inscricaoFiscal;
    private Endereco endereco;
    private LocalDateTime createdAt;
    private LocalDateTime lastModifiedAt;

    public Laboratorio(Long id, String nome, InscricaoFiscal inscricaoFiscal, Endereco endereco,
                       LocalDateTime createdAt, LocalDateTime lastModifiedAt) {
        validarCamposObrigatorios(nome, inscricaoFiscal, endereco);
        this.id = id;
        this.nome = nome.trim();
        this.inscricaoFiscal = inscricaoFiscal;
        this.endereco = endereco;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        this.lastModifiedAt = lastModifiedAt;
    }

    public static Laboratorio criar(String nome, InscricaoFiscal inscricaoFiscal, Endereco endereco) {
        return new Laboratorio(null, nome, inscricaoFiscal, endereco, LocalDateTime.now(), null);
    }

    public void atualizar(String nome, InscricaoFiscal inscricaoFiscal, Endereco endereco) {
        validarCamposObrigatorios(nome, inscricaoFiscal, endereco);
        this.nome = nome.trim();
        this.inscricaoFiscal = inscricaoFiscal;
        this.endereco = endereco;
        this.lastModifiedAt = LocalDateTime.now();
    }

    private void validarCamposObrigatorios(String nome, InscricaoFiscal inscricaoFiscal, Endereco endereco) {
        if (nome == null || nome.isBlank()) {
            throw new DomainException("Nome do laboratório é obrigatório.");
        }
        if (inscricaoFiscal == null) {
            throw new DomainException("Inscrição fiscal do laboratório é obrigatória.");
        }
        if (endereco == null) {
            throw new DomainException("Endereço do laboratório é obrigatório.");
        }
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public InscricaoFiscal getInscricaoFiscal() { return inscricaoFiscal; }
    public Endereco getEndereco() { return endereco; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getLastModifiedAt() { return lastModifiedAt; }
}