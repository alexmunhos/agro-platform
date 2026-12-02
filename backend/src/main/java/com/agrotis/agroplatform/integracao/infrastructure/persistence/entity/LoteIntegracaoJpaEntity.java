package com.agrotis.agroplatform.integracao.infrastructure.persistence.entity;

import com.agrotis.agroplatform.shared.domain.TipoEntidade;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "lote_integracao")
@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LoteIntegracaoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sistema_origem", nullable = false, length = 50)
    private String sistemaOrigem;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_entidade", nullable = false, length = 20)
    private TipoEntidade tipoEntidade;

    @Column(name = "recebido_em", nullable = false)
    private Instant recebidoEm;
}
