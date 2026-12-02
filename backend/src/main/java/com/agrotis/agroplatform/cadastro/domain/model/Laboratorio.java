package com.agrotis.agroplatform.cadastro.domain.model;

import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import com.agrotis.agroplatform.shared.domain.valueobject.Endereco;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import com.agrotis.agroplatform.shared.domain.valueobject.Nome;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class Laboratorio {

    private Long id;
    private Nome nome;
    private InscricaoFiscal inscricaoFiscal;
    private Endereco endereco;
    private LocalDateTime createdAt;
    private LocalDateTime lastModifiedAt;

    public Laboratorio(Long id, Nome nome, InscricaoFiscal inscricaoFiscal, Endereco endereco,
                       LocalDateTime createdAt, LocalDateTime lastModifiedAt) {
        validarCamposObrigatorios(nome, inscricaoFiscal, endereco);
        this.id = id;
        this.nome = nome;
        this.inscricaoFiscal = inscricaoFiscal;
        this.endereco = endereco;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        this.lastModifiedAt = lastModifiedAt;
    }

    public static Laboratorio criar(Nome nome, InscricaoFiscal inscricaoFiscal, Endereco endereco) {
        return new Laboratorio(null, nome, inscricaoFiscal, endereco, LocalDateTime.now(), null);
    }

    public void atualizar(Nome nome, InscricaoFiscal inscricaoFiscal, Endereco endereco) {
        validarCamposObrigatorios(nome, inscricaoFiscal, endereco);
        this.nome = nome;
        this.inscricaoFiscal = inscricaoFiscal;
        this.endereco = endereco;
        this.lastModifiedAt = LocalDateTime.now();
    }

    private void validarCamposObrigatorios(Nome nome, InscricaoFiscal inscricaoFiscal, Endereco endereco) {
        if (nome == null) {
            throw new DomainException("Nome do laboratório é obrigatório.");
        }
        if (inscricaoFiscal == null) {
            throw new DomainException("Inscrição fiscal do laboratório é obrigatória.");
        }
        if (endereco == null) {
            throw new DomainException("Endereço do laboratório é obrigatório.");
        }
    }

}