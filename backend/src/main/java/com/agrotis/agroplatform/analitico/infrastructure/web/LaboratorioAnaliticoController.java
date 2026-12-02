package com.agrotis.agroplatform.analitico.infrastructure.web;

import com.agrotis.agroplatform.analitico.application.LaboratorioConsolidadoUseCase;
import com.agrotis.agroplatform.analitico.application.dto.LaboratorioConsolidadoResponse;
import com.agrotis.agroplatform.analitico.domain.FiltroLaboratorio;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Analítico", description = "Consultas consolidadas")
@RestController
@RequestMapping("/api/analitico/laboratorios")
@RequiredArgsConstructor
public class LaboratorioAnaliticoController {

    private final LaboratorioConsolidadoUseCase useCase;

    @GetMapping
    public List<LaboratorioConsolidadoResponse> consultar(
            @RequestParam(required = false) Instant dataInicialInicio,
            @RequestParam(required = false) Instant dataInicialFim,
            @RequestParam(required = false) Instant dataFinalInicio,
            @RequestParam(required = false) Instant dataFinalFim,
            @RequestParam(required = false) String buscaTexto,
            @RequestParam @Min(0) Long qtdMinimaProdutores) {

        FiltroLaboratorio filtro = new FiltroLaboratorio(
                dataInicialInicio,
                dataInicialFim,
                dataFinalInicio,
                dataFinalFim,
                buscaTexto,
                qtdMinimaProdutores
        );
        return useCase.consultar(filtro);
    }
}
