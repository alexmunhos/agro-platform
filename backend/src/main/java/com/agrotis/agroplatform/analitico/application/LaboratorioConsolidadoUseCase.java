package com.agrotis.agroplatform.analitico.application;

import com.agrotis.agroplatform.analitico.application.dto.LaboratorioConsolidadoResponse;
import com.agrotis.agroplatform.analitico.domain.FiltroLaboratorio;
import com.agrotis.agroplatform.analitico.domain.LaboratorioAgregado;
import com.agrotis.agroplatform.analitico.domain.LaboratorioAnaliticoRepository;
import com.agrotis.agroplatform.financeiro.application.MotorFinanceiro;
import com.agrotis.agroplatform.financeiro.domain.TipoEntidade;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LaboratorioConsolidadoUseCase {

    private final LaboratorioAnaliticoRepository repository;
    private final MotorFinanceiro motorFinanceiro;

    @Transactional(readOnly = true)
    public List<LaboratorioConsolidadoResponse> consultar(FiltroLaboratorio filtro) {
        List<LaboratorioAgregado> laboratorios = repository.buscarConsolidado(filtro);

        List<Long> ids = laboratorios.stream().map(LaboratorioAgregado::id).toList();
        Map<Long, BigDecimal> valores = motorFinanceiro.calcular(TipoEntidade.LABORATORIO, ids);

        return laboratorios.stream()
                .map(lab -> new LaboratorioConsolidadoResponse(
                        lab.id(),
                        lab.nome().toUpperCase(),
                        lab.totalProdutores(),
                        valores.get(lab.id())))
                .toList();
    }
}
