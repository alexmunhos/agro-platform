package com.agrotis.agroplatform.financeiro.domain;

import java.util.List;

public interface DadosFinanceirosPort {

    List<DadosProdutor> buscarProdutores(List<Long> ids);

    List<DadosPropriedade> buscarPropriedades(List<Long> ids);

    List<DadosLaboratorio> buscarLaboratorios(List<Long> ids);
}
