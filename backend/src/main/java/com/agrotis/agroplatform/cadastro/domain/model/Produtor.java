package com.agrotis.agroplatform.cadastro.domain.model;

import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import com.agrotis.agroplatform.shared.domain.valueobject.Endereco;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import com.agrotis.agroplatform.shared.domain.valueobject.Nome;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
public class Produtor {

    private static final BigDecimal CEM = new BigDecimal("100");

    private Long id;
    private Nome nome;
    private InscricaoFiscal inscricaoFiscal;
    private Endereco endereco;
    private Instant dataInicial;
    private Instant dataFinal;
    private String observacoes;
    private BigDecimal valorProducao;
    private BigDecimal percentualComissao;
    private Laboratorio laboratorio;
    private final List<Propriedade> propriedades = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime lastModifiedAt;

    public Produtor(Long id, Nome nome, InscricaoFiscal inscricaoFiscal, Endereco endereco,
                    Instant dataInicial, Instant dataFinal, String observacoes,
                    BigDecimal valorProducao, BigDecimal percentualComissao,
                    Laboratorio laboratorio, List<Propriedade> propriedades,
                    LocalDateTime createdAt, LocalDateTime lastModifiedAt) {
        validar(nome, inscricaoFiscal, endereco, dataInicial, dataFinal, laboratorio);
        this.id = id;
        this.nome = nome;
        this.inscricaoFiscal = inscricaoFiscal;
        this.endereco = endereco;
        this.dataInicial = dataInicial;
        this.dataFinal = dataFinal;
        this.observacoes = observacoes;
        this.valorProducao = validarValorProducao(valorProducao);
        this.percentualComissao = validarPercentualComissao(percentualComissao);
        this.laboratorio = laboratorio;
        if (propriedades != null) {
            this.propriedades.addAll(propriedades);
        }
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        this.lastModifiedAt = lastModifiedAt;
    }

    public static Produtor criar(Nome nome, InscricaoFiscal inscricaoFiscal, Endereco endereco,
                                 Instant dataInicial, Instant dataFinal, String observacoes,
                                 BigDecimal valorProducao, BigDecimal percentualComissao,
                                 Laboratorio laboratorio, List<Propriedade> propriedades) {
        return new Produtor(null, nome, inscricaoFiscal, endereco, dataInicial, dataFinal, observacoes,
                valorProducao, percentualComissao, laboratorio, propriedades, LocalDateTime.now(), null);
    }

    public void atualizar(Nome nome, InscricaoFiscal inscricaoFiscal, Endereco endereco,
                          Instant dataInicial, Instant dataFinal, String observacoes,
                          BigDecimal valorProducao, BigDecimal percentualComissao,
                          Laboratorio laboratorio, List<Propriedade> novasPropriedades) {
        validar(nome, inscricaoFiscal, endereco, dataInicial, dataFinal, laboratorio);
        this.nome = nome;
        this.inscricaoFiscal = inscricaoFiscal;
        this.endereco = endereco;
        this.dataInicial = dataInicial;
        this.dataFinal = dataFinal;
        this.observacoes = observacoes;
        this.valorProducao = validarValorProducao(valorProducao);
        this.percentualComissao = validarPercentualComissao(percentualComissao);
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

    private void validar(Nome nome, InscricaoFiscal inscricaoFiscal, Endereco endereco,
                         Instant dataInicial, Instant dataFinal, Laboratorio laboratorio) {
        if (nome == null) {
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

    private BigDecimal validarValorProducao(BigDecimal valor) {
        if (valor == null) {
            return BigDecimal.ZERO;
        }
        if (valor.signum() < 0) {
            throw new DomainException("Valor de produção não pode ser negativo.");
        }
        return valor;
    }

    private BigDecimal validarPercentualComissao(BigDecimal percentual) {
        if (percentual == null) {
            return BigDecimal.ZERO;
        }
        if (percentual.signum() < 0 || percentual.compareTo(CEM) > 0) {
            throw new DomainException("Percentual de comissão deve estar entre 0 e 100.");
        }
        return percentual;
    }

}
