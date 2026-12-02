package com.agrotis.agroplatform.integracao.infrastructure.web;

import com.agrotis.agroplatform.integracao.application.IngestaoUseCase;
import com.agrotis.agroplatform.integracao.application.MonitoramentoIntegracaoUseCase;
import com.agrotis.agroplatform.integracao.application.dto.LoteRequest;
import com.agrotis.agroplatform.integracao.application.dto.LoteResponse;
import com.agrotis.agroplatform.integracao.application.dto.MensagemResponse;
import com.agrotis.agroplatform.integracao.domain.model.LoteResumo;
import com.agrotis.agroplatform.integracao.domain.model.StatusMensagem;
import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Integração", description = "Ingestão, monitoramento e reprocessamento")
@RestController
@RequestMapping("/api/integracao")
@RequiredArgsConstructor
public class IntegracaoController {

    private final IngestaoUseCase ingestaoUseCase;
    private final MonitoramentoIntegracaoUseCase monitoramentoUseCase;

    @PostMapping("/lotes")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public LoteResponse receber(@RequestBody @Valid LoteRequest request) {
        return ingestaoUseCase.receber(request);
    }

    @GetMapping("/lotes")
    public List<LoteResumo> listarLotes() {
        return monitoramentoUseCase.listarLotes();
    }

    @GetMapping("/lotes/{id}")
    public LoteResponse buscarLote(@PathVariable Long id) {
        return ingestaoUseCase.buscarLote(id);
    }

    @PostMapping("/lotes/{id}/reprocessar")
    public LoteResponse reprocessarLote(@PathVariable Long id) {
        return monitoramentoUseCase.reprocessarFalhasDoLote(id);
    }

    @GetMapping("/mensagens")
    public List<MensagemResponse> listarMensagens(@RequestParam(defaultValue = "DLQ") StatusMensagem status) {
        return monitoramentoUseCase.listarMensagens(status);
    }

    @PostMapping("/mensagens/{id}/reprocessar")
    public MensagemResponse reprocessarMensagem(@PathVariable Long id,
                                                @RequestBody(required = false) JsonNode payloadCorrigido) {
        return monitoramentoUseCase.reprocessarMensagem(id, payloadCorrigido);
    }
}
