package com.agrotis.agroplatform.integracao.infrastructure.persistence.repository;

import com.agrotis.agroplatform.integracao.domain.model.MensagemIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.StatusMensagem;
import com.agrotis.agroplatform.integracao.domain.repository.MensagemIntegracaoRepository;
import com.agrotis.agroplatform.integracao.infrastructure.persistence.mapper.IntegracaoMapper;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class MensagemIntegracaoRepositoryImpl implements MensagemIntegracaoRepository {

    private final SpringDataMensagemIntegracaoRepository jpaRepository;
    private final IntegracaoMapper mapper;

    @Override
    public MensagemIntegracao save(MensagemIntegracao mensagem) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(mensagem)));
    }

    @Override
    public Optional<MensagemIntegracao> buscarProximaPendente(Instant agora) {
        return jpaRepository
                .findFirstByStatusAndProximaTentativaLessThanEqualOrderByIdAsc(StatusMensagem.PENDENTE, agora)
                .map(mapper::toDomain);
    }

    @Override
    public List<MensagemIntegracao> findByLoteId(Long loteId) {
        return jpaRepository.findByLoteIdOrderByIdAsc(loteId).stream().map(mapper::toDomain).toList();
    }
}
