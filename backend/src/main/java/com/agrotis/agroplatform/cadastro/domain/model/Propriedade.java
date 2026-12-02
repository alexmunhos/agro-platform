package com.agrotis.agroplatform.cadastro.domain.model;

import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import com.agrotis.agroplatform.shared.domain.valueobject.Endereco;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import com.agrotis.agroplatform.shared.domain.valueobject.Nome;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
public class Propriedade {

    private Long id;
    private Nome nome;
    private InscricaoFiscal inscricaoFiscal;
    private Endereco endereco;
    private BigDecimal areaHectares;
    private Long produtorId;
    private LocalDateTime createdAt;
    private LocalDateTime lastModifiedAt;

    public Propriedade(Long id, Nome nome, InscricaoFiscal inscricaoFiscal, Endereco endereco,
                       BigDecimal areaHectares, Long produtorId, LocalDateTime createdAt, LocalDateTime lastModifiedAt) {
        validarCamposObrigatorios(nome, inscricaoFiscal, endereco);
        this.id = id;
        this.nome = nome;
        this.inscricaoFiscal = inscricaoFiscal;
        this.endereco = endereco;
        this.areaHectares = validarArea(areaHectares);
        this.produtorId = produtorId;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        this.lastModifiedAt = lastModifiedAt;
    }

    public static Propriedade criar(Nome nome, InscricaoFiscal inscricaoFiscal, Endereco endereco,
                                    BigDecimal areaHectares) {
        return new Propriedade(null, nome, inscricaoFiscal, endereco, areaHectares, null, LocalDateTime.now(), null);
    }

    public void atualizar(Nome nome, InscricaoFiscal inscricaoFiscal, Endereco endereco, BigDecimal areaHectares) {
        validarCamposObrigatorios(nome, inscricaoFiscal, endereco);
        this.nome = nome;
        this.inscricaoFiscal = inscricaoFiscal;
        this.endereco = endereco;
        this.areaHectares = validarArea(areaHectares);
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

    private void validarCamposObrigatorios(Nome nome, InscricaoFiscal inscricaoFiscal, Endereco endereco) {
        if (nome == null) {
            throw new DomainException("Nome da propriedade é obrigatório.");
        }
        if (inscricaoFiscal == null) {
            throw new DomainException("Inscrição fiscal da propriedade é obrigatória.");
        }
        if (endereco == null) {
            throw new DomainException("Endereço da propriedade é obrigatório.");
        }
    }

    private BigDecimal validarArea(BigDecimal area) {
        if (area == null) {
            return BigDecimal.ZERO;
        }
        if (area.signum() < 0) {
            throw new DomainException("Área da propriedade não pode ser negativa.");
        }
        return area;
    }

}
