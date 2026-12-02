package com.agrotis.agroplatform.analitico;

import com.agrotis.agroplatform.IntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LaboratorioAnaliticoIntegrationTest extends IntegrationTest {

    private static final String URL = "/api/analitico/laboratorios";

    private Long alfa;
    private Long beta;
    private Long gama;

    @BeforeEach
    void cenario() throws Exception {
        alfa = criarLaboratorio("Lab alfa", "11222333000181");
        beta = criarLaboratorio("Lab beta", "11222333000262");
        gama = criarLaboratorio("Lab gama", "44555666000181");
        Long propriedade = criarPropriedade("Fazenda", "39053344705", 100);

        criarProdutor("52998224725", alfa, "2026-01-10T12:00:00Z", "2026-06-10T12:00:00Z",
                "Iniciando testes de integração", String.valueOf(propriedade));
        criarProdutor("11144477735", alfa, "2026-03-01T12:00:00Z", "2026-07-01T12:00:00Z", "outro", "");
        criarProdutor("93541134780", beta, "2026-01-02T12:00:00Z", "2026-02-15T12:00:00Z", "TESTES de campo", "");
        criarProdutor("12345678909", beta, "2026-05-01T12:00:00Z", "2026-08-01T12:00:00Z", "nada", "");
        criarProdutor("98765432100", gama, "2026-01-05T12:00:00Z", "2026-03-01T12:00:00Z", "nada", "");
    }

    @Test
    void ordenaPorTotalDeProdutoresENomeEmCaixaAlta() throws Exception {
        mvc.perform(get(URL).param("qtdMinimaProdutores", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(alfa.intValue(), beta.intValue(), gama.intValue())))
                .andExpect(jsonPath("$[*].totalProdutores", contains(2, 2, 1)))
                .andExpect(jsonPath("$[0].nome").value("LAB ALFA"))
                .andExpect(jsonPath("$[0].valorFinanceiroConsolidado").value(2300.00));
    }

    @Test
    void comFiltroDeDataInicialDesempataPeloProdutorMaisAntigo() throws Exception {
        mvc.perform(get(URL).param("qtdMinimaProdutores", "0").param("dataInicialInicio", "2026-01-01T00:00:00Z"))
                .andExpect(jsonPath("$[*].id", contains(beta.intValue(), alfa.intValue(), gama.intValue())));
    }

    @Test
    void filtraPorIntervaloDeDataInicial() throws Exception {
        mvc.perform(get(URL).param("qtdMinimaProdutores", "0").param("dataInicialFim", "2026-01-31T23:59:59Z"))
                .andExpect(jsonPath("$[*].id", contains(beta.intValue(), gama.intValue(), alfa.intValue())))
                .andExpect(jsonPath("$[*].totalProdutores", contains(1, 1, 1)));
    }

    @Test
    void filtraPorIntervaloDeDataFinal() throws Exception {
        mvc.perform(get(URL).param("qtdMinimaProdutores", "0").param("dataFinalFim", "2026-03-01T12:00:00Z"))
                .andExpect(jsonPath("$[*].id", contains(beta.intValue(), gama.intValue())));
    }

    @Test
    void buscaTextoNasObservacoesSemDiferenciarMaiusculas() throws Exception {
        mvc.perform(get(URL).param("qtdMinimaProdutores", "0").param("buscaTexto", "testes"))
                .andExpect(jsonPath("$[*].id", contains(alfa.intValue(), beta.intValue())))
                .andExpect(jsonPath("$[*].totalProdutores", contains(1, 1)));
    }

    @Test
    void filtraPelaQuantidadeMinimaDeProdutores() throws Exception {
        mvc.perform(get(URL).param("qtdMinimaProdutores", "2"))
                .andExpect(jsonPath("$[*].id", contains(alfa.intValue(), beta.intValue())));
    }

    @Test
    void quantidadeMinimaEObrigatoriaENaoPodeSerNegativa() throws Exception {
        mvc.perform(get(URL)).andExpect(status().isBadRequest());
        mvc.perform(get(URL).param("qtdMinimaProdutores", "-1")).andExpect(status().isBadRequest());
    }

    private void criarProdutor(String cpf, Long laboratorioId, String dataInicial, String dataFinal,
                               String observacoes, String propriedadeIds) throws Exception {
        postJson("/api/produtores", """
                {
                  "nome": "Produtor",
                  "inscricaoFiscal": "%s",
                  "endereco": "Rua 1",
                  "dataInicial": "%s",
                  "dataFinal": "%s",
                  "observacoes": "%s",
                  "laboratorioId": %d,
                  "propriedadeIds": [%s]
                }
                """.formatted(cpf, dataInicial, dataFinal, observacoes, laboratorioId, propriedadeIds))
                .andExpect(status().isCreated());
    }
}
