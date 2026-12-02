package com.agrotis.agroplatform.analitico.infrastructure.persistence;

import com.agrotis.agroplatform.analitico.domain.FiltroLaboratorio;
import com.agrotis.agroplatform.analitico.domain.LaboratorioAgregado;
import com.agrotis.agroplatform.analitico.domain.LaboratorioAnaliticoRepository;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class LaboratorioAnaliticoRepositoryImpl implements LaboratorioAnaliticoRepository {

    private static final Instant DATA_MINIMA = Instant.parse("1900-01-01T00:00:00Z");
    private static final Instant DATA_MAXIMA = Instant.parse("9999-12-31T23:59:59Z");

    private final SpringDataLaboratorioAnaliticoRepository jpaRepository;

    @Override
    public List<LaboratorioAgregado> buscarConsolidado(FiltroLaboratorio filtro) {
        return jpaRepository.buscarConsolidado(
                valorOuPadrao(filtro.dataInicialInicio(), DATA_MINIMA),
                valorOuPadrao(filtro.dataInicialFim(), DATA_MAXIMA),
                valorOuPadrao(filtro.dataFinalInicio(), DATA_MINIMA),
                valorOuPadrao(filtro.dataFinalFim(), DATA_MAXIMA),
                filtro.buscaTexto() != null ? filtro.buscaTexto().trim() : "",
                filtro.qtdMinimaProdutores(),
                filtro.temFiltroDataInicial()
        );
    }

    private Instant valorOuPadrao(Instant data, Instant padrao) {
        return data != null ? data : padrao;
    }
}
