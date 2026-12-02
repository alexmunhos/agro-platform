package com.agrotis.agroplatform.integracao.infrastructure.persistence.repository;

import com.agrotis.agroplatform.integracao.domain.model.LoteResumo;
import com.agrotis.agroplatform.integracao.infrastructure.persistence.entity.LoteIntegracaoJpaEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SpringDataLoteIntegracaoRepository extends JpaRepository<LoteIntegracaoJpaEntity, Long> {

    @Query("""
            select new com.agrotis.agroplatform.integracao.domain.model.LoteResumo(
                   l.id, l.sistemaOrigem, l.tipoEntidade, l.recebidoEm,
                   count(m.id),
                   sum(case when m.status = 'PENDENTE' then 1 else 0 end),
                   sum(case when m.status = 'PROCESSADO' then 1 else 0 end),
                   sum(case when m.status = 'DLQ' then 1 else 0 end))
              from LoteIntegracaoJpaEntity l
              join MensagemIntegracaoJpaEntity m on m.loteId = l.id
             group by l.id, l.sistemaOrigem, l.tipoEntidade, l.recebidoEm
             order by l.id desc
            """)
    List<LoteResumo> listarResumos();
}
