package com.agrotis.agroplatform.integracao.infrastructure.web;

import com.agrotis.agroplatform.integracao.application.IngestaoUseCase;
import com.agrotis.agroplatform.integracao.application.dto.LoteRequest;
import com.agrotis.agroplatform.integracao.application.dto.LoteResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Integração", description = "Ingestão e sincronização com sistemas parceiros")
@RestController
@RequestMapping("/api/integracao/lotes")
@RequiredArgsConstructor
public class IntegracaoController {

    private final IngestaoUseCase ingestaoUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public LoteResponse receber(@RequestBody @Valid LoteRequest request) {
        return ingestaoUseCase.receber(request);
    }

    @GetMapping("/{id}")
    public LoteResponse buscar(@PathVariable Long id) {
        return ingestaoUseCase.buscarLote(id);
    }
}
