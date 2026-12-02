package com.agrotis.agroplatform.financeiro.infrastructure.web;

import com.agrotis.agroplatform.financeiro.application.MotorFinanceiro;
import com.agrotis.agroplatform.financeiro.application.dto.ResultadoFinanceiroResponse;
import com.agrotis.agroplatform.financeiro.domain.TipoEntidade;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Financeiro", description = "Cálculo financeiro por tipo de entidade")
@RestController
@RequestMapping("/api/financeiro")
@RequiredArgsConstructor
public class FinanceiroController {

    private final MotorFinanceiro motorFinanceiro;

    @GetMapping("/{tipo}/{id}")
    public ResultadoFinanceiroResponse calcular(@PathVariable TipoEntidade tipo, @PathVariable Long id) {
        return new ResultadoFinanceiroResponse(tipo, id, motorFinanceiro.calcular(tipo, id));
    }
}
