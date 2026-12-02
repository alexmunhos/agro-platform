package com.agrotis.agroplatform.analitico.domain;

import java.util.List;

public interface LaboratorioAnaliticoRepository {

    List<LaboratorioAgregado> buscarConsolidado(FiltroLaboratorio filtro);
}
