package com.agrotis.agroplatform.financeiro.infrastructure.persistence;

import com.agrotis.agroplatform.financeiro.domain.DadosFinanceirosPort;
import com.agrotis.agroplatform.financeiro.domain.DadosLaboratorio;
import com.agrotis.agroplatform.financeiro.domain.DadosProdutor;
import com.agrotis.agroplatform.financeiro.domain.DadosPropriedade;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DadosFinanceirosAdapter implements DadosFinanceirosPort {

    private final SpringDataFinanceiroRepository repository;

    @Override
    public List<DadosProdutor> buscarProdutores(List<Long> ids) {
        return repository.buscarProdutores(ids);
    }

    @Override
    public List<DadosPropriedade> buscarPropriedades(List<Long> ids) {
        return repository.buscarPropriedades(ids);
    }

    @Override
    public List<DadosLaboratorio> buscarLaboratorios(List<Long> ids) {
        return repository.buscarLaboratorios(ids);
    }
}
