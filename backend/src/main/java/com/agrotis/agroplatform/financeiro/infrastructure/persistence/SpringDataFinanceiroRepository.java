package com.agrotis.agroplatform.financeiro.infrastructure.persistence;

import com.agrotis.agroplatform.cadastro.infrastructure.persistence.entity.ProdutorJpaEntity;
import com.agrotis.agroplatform.financeiro.domain.DadosLaboratorio;
import com.agrotis.agroplatform.financeiro.domain.DadosProdutor;
import com.agrotis.agroplatform.financeiro.domain.DadosPropriedade;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface SpringDataFinanceiroRepository extends Repository<ProdutorJpaEntity, Long> {

    @Query("""
            select new com.agrotis.agroplatform.financeiro.domain.DadosProdutor(
                   p.id, p.valorProducao, p.percentualComissao)
              from ProdutorJpaEntity p
             where p.id in :ids
            """)
    List<DadosProdutor> buscarProdutores(@Param("ids") List<Long> ids);

    @Query("""
            select new com.agrotis.agroplatform.financeiro.domain.DadosPropriedade(pr.id, pr.areaHectares)
              from PropriedadeJpaEntity pr
             where pr.id in :ids
            """)
    List<DadosPropriedade> buscarPropriedades(@Param("ids") List<Long> ids);

    @Query("""
            select new com.agrotis.agroplatform.financeiro.domain.DadosLaboratorio(
                   l.id, coalesce(sum(pr.areaHectares), 0))
              from LaboratorioJpaEntity l
              left join ProdutorJpaEntity p on p.laboratorio = l
              left join PropriedadeJpaEntity pr on pr.produtorId = p.id
             where l.id in :ids
             group by l.id
            """)
    List<DadosLaboratorio> buscarLaboratorios(@Param("ids") List<Long> ids);
}
