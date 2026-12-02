package com.agrotis.agroplatform.financeiro;

import com.agrotis.agroplatform.IntegrationTest;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FinanceiroIntegrationTest extends IntegrationTest {

    @Test
    void calculaValoresAPartirDosDadosDoBanco() throws Exception {
        Long laboratorio = criarLaboratorio("Lab", "11222333000181");
        Long p1 = criarPropriedade("Fazenda 1", "52998224725", 150.5);
        Long p2 = criarPropriedade("Fazenda 2", "11144477735", 49.5);
        Long produtor = criarProdutor("93541134780", laboratorio, p1 + "," + p2);

        mvc.perform(get("/api/financeiro/PRODUTOR/{id}", produtor))
                .andExpect(jsonPath("$.valor").value(2500.00));
        mvc.perform(get("/api/financeiro/PROPRIEDADE/{id}", p1))
                .andExpect(jsonPath("$.valor").value(2381.25));
        mvc.perform(get("/api/financeiro/LABORATORIO/{id}", laboratorio))
                .andExpect(jsonPath("$.valor").value(2600.00));
    }

    @Test
    void laboratorioSemProdutoresPagaSoATaxaOperacional() throws Exception {
        Long laboratorio = criarLaboratorio("Lab", "11222333000181");

        mvc.perform(get("/api/financeiro/LABORATORIO/{id}", laboratorio))
                .andExpect(jsonPath("$.valor").value(2000.00));
    }

    @Test
    void tipoInvalidoOuEntidadeInexistente() throws Exception {
        mvc.perform(get("/api/financeiro/XPTO/1")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/financeiro/PRODUTOR/999")).andExpect(status().isNotFound());
    }
}
