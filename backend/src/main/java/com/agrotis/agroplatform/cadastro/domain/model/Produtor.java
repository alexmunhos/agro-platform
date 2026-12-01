package com.agrotis.agroplatform.cadastro.domain.model;

import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import com.agrotis.agroplatform.shared.domain.valueobject.Endereco;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Produtor {

    private Long id;
    private String nome;
    private InscricaoFiscal inscricaoFiscal;
    private Endereco endereco;
    private LocalDateTime dataInicial;
    private LocalDateTime dataFinal;
    private String observacoes;
    private Laboratorio laboratorio;
    private final List<Propriedade> propriedades = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime lastModifiedAt;

    public Produtor(Long id, String nome, InscricaoFiscal inscricaoFiscal, Endereco endereco,
                    LocalDateTime dataInicial, LocalDateTime dataFinal, String observacoes,
                    Laboratorio laboratorio, List<Propriedade> propriedades,
                    LocalDateTime createdAt, LocalDateTime lastModifiedAt) {
        validar(nome, inscricaoFiscal, endereco, dataInicial, dataFinal, laboratorio);
        this.id = id;
        this.nome = nome.trim();
        this.inscricaoFiscal = inscricaoFiscal;
        this.endereco = endereco;
        this.dataInicial = dataInicial;
        this.dataFinal = dataFinal;
        this.observacoes = observacoes;
        this.laboratorio = laboratorio;
        if (propriedades != null) {
            this.propriedades.addAll(propriedades);
        }
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        this.lastModifiedAt = lastModifiedAt;
    }

    public static Produtor criar(String nome, InscricaoFiscal inscricaoFiscal, Endereco endereco,
                                 LocalDateTime dataInicial, LocalDateTime dataFinal, String observacoes,
                                 Laboratorio laboratorio, List<Propriedade> propriedades) {
        return new Produtor(null, nome, inscricaoFiscal, endereco, dataInicial, dataFinal,
                observacoes, laboratorio, propriedades, LocalDateTime.now(), null);
    }

    public void atualizar(String nome, InscricaoFiscal inscricaoFiscal, Endereco endereco,
                          LocalDateTime dataInicial, LocalDateTime dataFinal, String observacoes,
                          Laboratorio laboratorio, List<Propriedade> novasPropriedades) {
        validar(nome, inscricaoFiscal, endereco, dataInicial, dataFinal, laboratorio);
        this.nome = nome.trim();
        this.inscricaoFiscal = inscricaoFiscal;
        this.endereco = endereco;
        this.dataInicial = dataInicial;
        this.dataFinal = dataFinal;
        this.observacoes = observacoes;
        this.laboratorio = laboratorio;

        this.propriedades.clear();
        if (novasPropriedades != null) {
            this.propriedades.addAll(novasPropriedades);
        }
        this.lastModifiedAt = LocalDateTime.now();
    }

    public void adicionarPropriedade(Propriedade propriedade) {
        if (propriedade == null) {
            throw new DomainException("Propriedade não pode ser nula.");
        }
        this.propriedades.add(propriedade);
        this.lastModifiedAt = LocalDateTime.now();
    }

    private void validar(String nome, InscricaoFiscal inscricaoFiscal, Endereco endereco,
                         LocalDateTime dataInicial, LocalDateTime dataFinal, Laboratorio laboratorio) {
        if (nome == null || nome.isBlank()) {
            throw new DomainException("Nome do produtor é obrigatório.");
        }
        if (inscricaoFiscal == null) {
            throw new DomainException("Inscrição fiscal do produtor é obrigatória.");
        }
        if (endereco == null) {
            throw new DomainException("Endereço do produtor é obrigatório.");
        }
        if (dataInicial == null || dataFinal == null) {
            throw new DomainException("Data inicial e data final são obrigatórias.");
        }
        if (dataFinal.isBefore(dataInicial)) {
            throw new DomainException("Data final não pode ser anterior à data inicial.");
        }
        if (laboratorio == null) {
            throw new DomainException("Produtor deve estar vinculado a exatamente 1 laboratório.");
        }
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public InscricaoFiscal getInscricaoFiscal() { return inscricaoFiscal; }
    public Endereco getEndereco() { return endereco; }
    public LocalDateTime getDataInicial() { return dataInicial; }
    public LocalDateTime getDataFinal() { return dataFinal; }
    public String getObservacoes() { return observacoes; }
    public Laboratorio getLaboratorio() { return laboratorio; }
    public List<Propriedade> getPropriedades() { return Collections.unmodifiableList(propriedades); }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getLastModifiedAt() { return lastModifiedAt; }
}