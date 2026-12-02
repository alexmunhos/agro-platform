package com.agrotis.agroplatform.integracao.application.sincronizacao;

import com.agrotis.agroplatform.integracao.domain.model.VinculoExterno;
import com.agrotis.agroplatform.integracao.domain.repository.VinculoExternoRepository;
import com.agrotis.agroplatform.shared.domain.TipoEntidade;
import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VinculosExternos {

    private final VinculoExternoRepository repository;
    private final ObjectMapper objectMapper;

    public Optional<VinculoExterno> buscar(String sistemaOrigem, TipoEntidade tipo, String externalId) {
        if (externalId == null || externalId.isBlank()) {
            throw new DomainException("Campo 'id' do sistema de origem é obrigatório para " + tipo + ".");
        }
        return repository.buscar(sistemaOrigem, tipo, externalId);
    }

    public void salvar(Optional<VinculoExterno> existente, String sistemaOrigem, TipoEntidade tipo,
                       String externalId, Long entidadeId, String hash) {
        VinculoExterno vinculo = existente
                .orElseGet(() -> VinculoExterno.criar(sistemaOrigem, tipo, externalId, entidadeId, hash));
        vinculo.atualizar(entidadeId, hash);
        repository.save(vinculo);
    }

    public String hash(Object dados) {
        try {
            byte[] json = objectMapper.writeValueAsString(dados).getBytes(StandardCharsets.UTF_8);
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(json));
        } catch (JsonProcessingException | NoSuchAlgorithmException e) {
            throw new IllegalStateException("Não foi possível calcular o hash do payload.", e);
        }
    }
}
