package com.agrotis.agroplatform.cadastro.infrastructure.persistence.mapper;

import com.agrotis.agroplatform.cadastro.domain.model.Laboratorio;
import com.agrotis.agroplatform.cadastro.domain.model.Produtor;
import com.agrotis.agroplatform.cadastro.domain.model.Propriedade;
import com.agrotis.agroplatform.cadastro.infrastructure.persistence.entity.LaboratorioJpaEntity;
import com.agrotis.agroplatform.cadastro.infrastructure.persistence.entity.ProdutorJpaEntity;
import com.agrotis.agroplatform.cadastro.infrastructure.persistence.entity.PropriedadeJpaEntity;
import com.agrotis.agroplatform.shared.domain.valueobject.Endereco;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import com.agrotis.agroplatform.shared.domain.valueobject.Nome;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class CadastroMapper {

    public LaboratorioJpaEntity toEntity(Laboratorio domain) {
        return new LaboratorioJpaEntity(
                domain.getId(),
                domain.getNome().valor(),
                domain.getInscricaoFiscal().valor(),
                domain.getEndereco().logradouro(),
                domain.getCreatedAt(),
                domain.getLastModifiedAt()
        );
    }

    public Laboratorio toDomain(LaboratorioJpaEntity entity) {
        return new Laboratorio(
                entity.getId(),
                new Nome(entity.getNome()),
                new InscricaoFiscal(entity.getInscricaoFiscal()),
                new Endereco(entity.getEndereco()),
                entity.getCreatedAt(),
                entity.getLastModifiedAt()
        );
    }

    public PropriedadeJpaEntity toEntity(Propriedade domain) {
        return new PropriedadeJpaEntity(
                domain.getId(),
                domain.getNome().valor(),
                domain.getInscricaoFiscal().valor(),
                domain.getEndereco().logradouro(),
                domain.getAreaHectares(),
                domain.getProdutorId(),
                domain.getCreatedAt(),
                domain.getLastModifiedAt()
        );
    }

    public Propriedade toDomain(PropriedadeJpaEntity entity) {
        return new Propriedade(
                entity.getId(),
                new Nome(entity.getNome()),
                new InscricaoFiscal(entity.getInscricaoFiscal()),
                new Endereco(entity.getEndereco()),
                entity.getAreaHectares(),
                entity.getProdutorId(),
                entity.getCreatedAt(),
                entity.getLastModifiedAt()
        );
    }

    public ProdutorJpaEntity toEntity(Produtor domain) {
        return new ProdutorJpaEntity(
                domain.getId(),
                domain.getNome().valor(),
                domain.getInscricaoFiscal().valor(),
                domain.getEndereco().logradouro(),
                domain.getDataInicial(),
                domain.getDataFinal(),
                domain.getObservacoes(),
                domain.getValorProducao(),
                domain.getPercentualComissao(),
                toEntity(domain.getLaboratorio()),
                domain.getCreatedAt(),
                domain.getLastModifiedAt()
        );
    }

    public Produtor toDomain(ProdutorJpaEntity entity, List<PropriedadeJpaEntity> propriedades) {
        Laboratorio labDomain = toDomain(entity.getLaboratorio());
        List<Propriedade> propDomains = propriedades.stream()
                .map(this::toDomain)
                .toList();

        return new Produtor(
                entity.getId(),
                new Nome(entity.getNome()),
                new InscricaoFiscal(entity.getInscricaoFiscal()),
                new Endereco(entity.getEndereco()),
                entity.getDataInicial(),
                entity.getDataFinal(),
                entity.getObservacoes(),
                entity.getValorProducao(),
                entity.getPercentualComissao(),
                labDomain,
                propDomains,
                entity.getCreatedAt(),
                entity.getLastModifiedAt()
        );
    }
}