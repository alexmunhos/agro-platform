package com.agrotis.agroplatform.integracao.application;

import com.agrotis.agroplatform.cadastro.application.dto.LaboratorioRequest;
import com.agrotis.agroplatform.cadastro.application.dto.ProdutorRequest;
import com.agrotis.agroplatform.cadastro.application.dto.PropriedadeRequest;
import com.agrotis.agroplatform.cadastro.application.usecase.LaboratorioUseCase;
import com.agrotis.agroplatform.cadastro.application.usecase.ProdutorUseCase;
import com.agrotis.agroplatform.cadastro.application.usecase.PropriedadeUseCase;
import com.agrotis.agroplatform.cadastro.domain.model.Laboratorio;
import com.agrotis.agroplatform.cadastro.domain.model.Produtor;
import com.agrotis.agroplatform.cadastro.domain.model.Propriedade;
import com.agrotis.agroplatform.cadastro.domain.repository.LaboratorioRepository;
import com.agrotis.agroplatform.cadastro.domain.repository.ProdutorRepository;
import com.agrotis.agroplatform.cadastro.domain.repository.PropriedadeRepository;
import com.agrotis.agroplatform.integracao.application.dto.LaboratorioIntegracao;
import com.agrotis.agroplatform.integracao.application.dto.ProdutorIntegracao;
import com.agrotis.agroplatform.integracao.application.dto.PropriedadeIntegracao;
import com.agrotis.agroplatform.integracao.domain.model.ResultadoProcessamento;
import com.agrotis.agroplatform.integracao.domain.model.VinculoExterno;
import com.agrotis.agroplatform.integracao.domain.repository.VinculoExternoRepository;
import com.agrotis.agroplatform.shared.domain.TipoEntidade;
import com.agrotis.agroplatform.shared.domain.exception.DomainException;
import com.agrotis.agroplatform.shared.domain.valueobject.InscricaoFiscal;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class SincronizadorCadastro {

    private final ObjectMapper objectMapper;
    private final VinculoExternoRepository vinculoRepository;
    private final LaboratorioUseCase laboratorioUseCase;
    private final PropriedadeUseCase propriedadeUseCase;
    private final ProdutorUseCase produtorUseCase;
    private final LaboratorioRepository laboratorioRepository;
    private final PropriedadeRepository propriedadeRepository;
    private final ProdutorRepository produtorRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ResultadoProcessamento sincronizar(String sistemaOrigem, TipoEntidade tipo, String payload) {
        return switch (tipo) {
            case LABORATORIO -> sincronizarLaboratorio(sistemaOrigem, ler(payload, LaboratorioIntegracao.class)).resultado();
            case PROPRIEDADE -> sincronizarPropriedade(sistemaOrigem, ler(payload, PropriedadeIntegracao.class)).resultado();
            case PRODUTOR -> sincronizarProdutor(sistemaOrigem, ler(payload, ProdutorIntegracao.class)).resultado();
        };
    }

    private Sincronizado sincronizarLaboratorio(String sistemaOrigem, LaboratorioIntegracao dados) {
        exigirId(dados.id(), "laboratório");
        String hash = hash(dados);
        Optional<VinculoExterno> vinculo = vinculoRepository.buscar(sistemaOrigem, TipoEntidade.LABORATORIO, dados.id());
        if (vinculo.isPresent() && vinculo.get().mesmoPayload(hash)) {
            return new Sincronizado(vinculo.get().getEntidadeId(), ResultadoProcessamento.SEM_ALTERACAO);
        }

        LaboratorioRequest req = new LaboratorioRequest(dados.nome(), dados.inscricaoFiscal(), dados.endereco());
        Long idExistente = vinculo.map(VinculoExterno::getEntidadeId)
                .or(() -> laboratorioRepository.findByInscricaoFiscal(new InscricaoFiscal(dados.inscricaoFiscal()))
                        .map(Laboratorio::getId))
                .orElse(null);

        Sincronizado sincronizado = idExistente == null
                ? new Sincronizado(laboratorioUseCase.criar(req).id(), ResultadoProcessamento.CRIADO)
                : new Sincronizado(laboratorioUseCase.atualizar(idExistente, req).id(), ResultadoProcessamento.ATUALIZADO);

        salvarVinculo(vinculo, sistemaOrigem, TipoEntidade.LABORATORIO, dados.id(), sincronizado.id(), hash);
        return sincronizado;
    }

    private Sincronizado sincronizarPropriedade(String sistemaOrigem, PropriedadeIntegracao dados) {
        exigirId(dados.id(), "propriedade");
        String hash = hash(dados);
        Optional<VinculoExterno> vinculo = vinculoRepository.buscar(sistemaOrigem, TipoEntidade.PROPRIEDADE, dados.id());
        if (vinculo.isPresent() && vinculo.get().mesmoPayload(hash)) {
            return new Sincronizado(vinculo.get().getEntidadeId(), ResultadoProcessamento.SEM_ALTERACAO);
        }

        PropriedadeRequest req = new PropriedadeRequest(dados.nome(), dados.inscricaoFiscal(), dados.endereco(),
                dados.areaHectares());
        Long idExistente = vinculo.map(VinculoExterno::getEntidadeId)
                .or(() -> propriedadeRepository.findByInscricaoFiscal(new InscricaoFiscal(dados.inscricaoFiscal()))
                        .map(Propriedade::getId))
                .orElse(null);

        Sincronizado sincronizado = idExistente == null
                ? new Sincronizado(propriedadeUseCase.criar(req).id(), ResultadoProcessamento.CRIADO)
                : new Sincronizado(propriedadeUseCase.atualizar(idExistente, req).id(), ResultadoProcessamento.ATUALIZADO);

        salvarVinculo(vinculo, sistemaOrigem, TipoEntidade.PROPRIEDADE, dados.id(), sincronizado.id(), hash);
        return sincronizado;
    }

    private Sincronizado sincronizarProdutor(String sistemaOrigem, ProdutorIntegracao dados) {
        exigirId(dados.id(), "produtor");
        if (dados.laboratorio() == null) {
            throw new DomainException("Produtor deve estar vinculado a exatamente 1 laboratório.");
        }
        String hash = hash(dados);
        Optional<VinculoExterno> vinculo = vinculoRepository.buscar(sistemaOrigem, TipoEntidade.PRODUTOR, dados.id());
        if (vinculo.isPresent() && vinculo.get().mesmoPayload(hash)) {
            return new Sincronizado(vinculo.get().getEntidadeId(), ResultadoProcessamento.SEM_ALTERACAO);
        }

        Long laboratorioId = sincronizarLaboratorio(sistemaOrigem, dados.laboratorio()).id();
        List<Long> propriedadeIds = dados.propriedades() == null ? List.of() : dados.propriedades().stream()
                .map(propriedade -> sincronizarPropriedade(sistemaOrigem, propriedade).id())
                .toList();

        ProdutorRequest req = new ProdutorRequest(dados.nome(), dados.inscricaoFiscal(), dados.endereco(),
                dados.dataInicial(), dados.dataFinal(), dados.observacoes(), dados.valorProducao(),
                dados.percentualComissao(), laboratorioId, propriedadeIds);
        Long idExistente = vinculo.map(VinculoExterno::getEntidadeId)
                .or(() -> produtorRepository.findByInscricaoFiscal(new InscricaoFiscal(dados.inscricaoFiscal()))
                        .map(Produtor::getId))
                .orElse(null);

        Sincronizado sincronizado = idExistente == null
                ? new Sincronizado(produtorUseCase.criar(req).id(), ResultadoProcessamento.CRIADO)
                : new Sincronizado(produtorUseCase.atualizar(idExistente, req).id(), ResultadoProcessamento.ATUALIZADO);

        salvarVinculo(vinculo, sistemaOrigem, TipoEntidade.PRODUTOR, dados.id(), sincronizado.id(), hash);
        return sincronizado;
    }

    private void salvarVinculo(Optional<VinculoExterno> existente, String sistemaOrigem, TipoEntidade tipo,
                               String externalId, Long entidadeId, String hash) {
        VinculoExterno vinculo = existente
                .orElseGet(() -> VinculoExterno.criar(sistemaOrigem, tipo, externalId, entidadeId, hash));
        vinculo.atualizar(entidadeId, hash);
        vinculoRepository.save(vinculo);
    }

    private void exigirId(String id, String entidade) {
        if (id == null || id.isBlank()) {
            throw new DomainException("Campo 'id' do " + entidade + " no sistema de origem é obrigatório.");
        }
    }

    private <T> T ler(String payload, Class<T> tipo) {
        try {
            return objectMapper.readValue(payload, tipo);
        } catch (JsonProcessingException e) {
            throw new DomainException("Payload inválido: " + e.getOriginalMessage());
        }
    }

    private String hash(Object dados) {
        try {
            byte[] json = objectMapper.writeValueAsString(dados).getBytes(StandardCharsets.UTF_8);
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(json));
        } catch (JsonProcessingException | NoSuchAlgorithmException e) {
            throw new IllegalStateException("Não foi possível calcular o hash do payload.", e);
        }
    }

    private record Sincronizado(Long id, ResultadoProcessamento resultado) {}
}
