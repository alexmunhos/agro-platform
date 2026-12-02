package com.agrotis.agroplatform.analitico.infrastructure.persistence;

import com.agrotis.agroplatform.analitico.domain.LaboratorioAgregado;
import com.agrotis.agroplatform.cadastro.infrastructure.persistence.entity.ProdutorJpaEntity;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface SpringDataLaboratorioAnaliticoRepository extends Repository<ProdutorJpaEntity, Long> {

    @Query("""
            select new com.agrotis.agroplatform.analitico.domain.LaboratorioAgregado(l.id, l.nome, count(p.id))
              from ProdutorJpaEntity p
              join p.laboratorio l
             where p.dataInicial between :dataInicialInicio and :dataInicialFim
               and p.dataFinal between :dataFinalInicio and :dataFinalFim
               and (:buscaTexto = '' or p.observacoes ilike concat('%', :buscaTexto, '%'))
             group by l.id, l.nome
            having count(p.id) >= :qtdMinimaProdutores
             order by count(p.id) desc,
                      case when :ordenarPorDataInicial = true then min(p.dataInicial) end asc,
                      l.id asc
            """)
    List<LaboratorioAgregado> buscarConsolidado(@Param("dataInicialInicio") Instant dataInicialInicio,
                                                @Param("dataInicialFim") Instant dataInicialFim,
                                                @Param("dataFinalInicio") Instant dataFinalInicio,
                                                @Param("dataFinalFim") Instant dataFinalFim,
                                                @Param("buscaTexto") String buscaTexto,
                                                @Param("qtdMinimaProdutores") Long qtdMinimaProdutores,
                                                @Param("ordenarPorDataInicial") boolean ordenarPorDataInicial);
}
