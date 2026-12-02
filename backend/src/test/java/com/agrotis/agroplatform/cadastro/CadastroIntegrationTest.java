package com.agrotis.agroplatform.cadastro;

import com.agrotis.agroplatform.IntegrationTest;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CadastroIntegrationTest extends IntegrationTest {

    @Test
    void criaProdutorComLaboratorioEPropriedades() throws Exception {
        Long laboratorio = criarLaboratorio("Lab", "11222333000181");
        Long p1 = criarPropriedade("Fazenda 1", "52998224725", 100);
        Long p2 = criarPropriedade("Fazenda 2", "11144477735", 50);

        Long produtor = criarProdutor("93541134780", laboratorio, p1 + "," + p2);

        mvc.perform(get("/api/produtores/{id}", produtor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inscricaoFiscal").value("935.411.347-80"))
                .andExpect(jsonPath("$.laboratorio.id").value(laboratorio))
                .andExpect(jsonPath("$.propriedades[*].id", containsInAnyOrder(p1.intValue(), p2.intValue())))
                .andExpect(jsonPath("$.propriedades[*].produtorId", containsInAnyOrder(produtor.intValue(), produtor.intValue())));

        mvc.perform(get("/api/produtores"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].propriedades", hasSize(2)));
    }

    @Test
    void atualizarProdutorDesvinculaPropriedadeRemovida() throws Exception {
        Long laboratorio = criarLaboratorio("Lab", "11222333000181");
        Long p1 = criarPropriedade("Fazenda 1", "52998224725", 100);
        Long p2 = criarPropriedade("Fazenda 2", "11144477735", 50);
        Long produtor = criarProdutor("93541134780", laboratorio, p1 + "," + p2);

        putJson("/api/produtores/" + produtor,
                produtorJson("93541134780", laboratorio, String.valueOf(p2), "2026-01-10T12:00:00Z", "editado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.propriedades", hasSize(1)));

        mvc.perform(get("/api/propriedades/{id}", p1))
                .andExpect(jsonPath("$.produtorId").value(nullValue()));
    }

    @Test
    void propriedadeDeOutroProdutorRetornaConflito() throws Exception {
        Long laboratorio = criarLaboratorio("Lab", "11222333000181");
        Long propriedade = criarPropriedade("Fazenda", "52998224725", 100);
        criarProdutor("93541134780", laboratorio, String.valueOf(propriedade));

        postJson("/api/produtores",
                produtorJson("12345678909", laboratorio, String.valueOf(propriedade), "2026-01-10T12:00:00Z", "x"))
                .andExpect(status().isConflict());
    }

    @Test
    void naoExcluiRegistroComVinculoAteQueSejaDesvinculado() throws Exception {
        Long laboratorio = criarLaboratorio("Lab", "11222333000181");
        Long propriedade = criarPropriedade("Fazenda", "52998224725", 100);
        Long produtor = criarProdutor("93541134780", laboratorio, String.valueOf(propriedade));

        mvc.perform(delete("/api/laboratorios/{id}", laboratorio))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("Altere o laboratório")));
        mvc.perform(delete("/api/produtores/{id}", produtor))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("Desvincule as propriedades")));
        mvc.perform(delete("/api/propriedades/{id}", propriedade))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("Desvincule-a do produtor")));

        putJson("/api/produtores/" + produtor,
                produtorJson("93541134780", laboratorio, "", "2026-01-10T12:00:00Z", "sem propriedades"))
                .andExpect(status().isOk());

        mvc.perform(delete("/api/propriedades/{id}", propriedade)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/produtores/{id}", produtor)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/laboratorios/{id}", laboratorio)).andExpect(status().isNoContent());
    }

    @Test
    void produtorSemPropriedadesPodeSerExcluidoDireto() throws Exception {
        Long laboratorio = criarLaboratorio("Lab", "11222333000181");
        Long produtor = criarProdutor("93541134780", laboratorio, "");

        mvc.perform(delete("/api/produtores/{id}", produtor)).andExpect(status().isNoContent());
        mvc.perform(get("/api/laboratorios/{id}", laboratorio)).andExpect(status().isOk());
    }

    @Test
    void nomeMaiorQueOLimiteRetornaErroDeValidacao() throws Exception {
        postJson("/api/laboratorios", """
                {"nome": "%s", "inscricaoFiscal": "11222333000181", "endereco": "Rua"}
                """.formatted("A".repeat(151)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Nome deve ter no máximo 150 caracteres."));
    }

    @Test
    void inscricaoFiscalDuplicadaRetornaConflito() throws Exception {
        criarLaboratorio("Lab 1", "11222333000181");

        postJson("/api/laboratorios", """
                {"nome": "Lab 2", "inscricaoFiscal": "11.222.333/0001-81", "endereco": "Rua"}
                """)
                .andExpect(status().isConflict());
    }

    @Test
    void errosUsamProblemDetail() throws Exception {
        mvc.perform(get("/api/produtores/{id}", 999).header("X-Correlation-Id", "teste-123"))
                .andExpect(status().isNotFound())
                .andExpect(header().string("X-Correlation-Id", "teste-123"))
                .andExpect(jsonPath("$.detail").value("Produtor não encontrado: 999"));

        postJson("/api/laboratorios", "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.inscricaoFiscal").exists());

        postJson("/api/laboratorios", """
                {"nome": "Lab", "inscricaoFiscal": "11.222.333/0001-44", "endereco": "Rua"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Inscrição fiscal inválida: dígito verificador incorreto."));
    }

    @Test
    void openApiNaVersao3() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").value("3.0.1"));
    }
}
