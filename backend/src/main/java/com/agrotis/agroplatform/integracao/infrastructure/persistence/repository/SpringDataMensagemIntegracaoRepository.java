package com.agrotis.agroplatform.integracao.infrastructure.persistence.repository;

import com.agrotis.agroplatform.integracao.domain.model.StatusMensagem;
import com.agrotis.agroplatform.integracao.infrastructure.persistence.entity.MensagemIntegracaoJpaEntity;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.QueryHints;

public interface SpringDataMensagemIntegracaoRepository extends JpaRepository<MensagemIntegracaoJpaEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "-2"))
    Optional<MensagemIntegracaoJpaEntity> findFirstByStatusAndProximaTentativaLessThanEqualOrderByIdAsc(
            StatusMensagem status, Instant agora);

    List<MensagemIntegracaoJpaEntity> findByLoteIdOrderByIdAsc(Long loteId);

    List<MensagemIntegracaoJpaEntity> findByStatusOrderByIdDesc(StatusMensagem status);

    List<MensagemIntegracaoJpaEntity> findByLoteIdAndStatus(Long loteId, StatusMensagem status);
}
