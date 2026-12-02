package com.agrotis.agroplatform;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

@SpringBootTest(properties = "integracao.worker.intervalo-ms=3600000")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public abstract class IntegrationTest {

    @Autowired
    protected MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void limparBanco() {
        jdbc.execute("""
                TRUNCATE produtor, propriedade, laboratorio,
                         mensagem_integracao, lote_integracao, vinculo_externo
                RESTART IDENTITY CASCADE
                """);
    }

    protected ResultActions postJson(String url, String json) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    protected ResultActions putJson(String url, String json) throws Exception {
        return mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    protected Long idDe(ResultActions resultado) throws Exception {
        return idDe(resultado, "$.id");
    }

    protected Long idDe(ResultActions resultado, String caminho) throws Exception {
        Number id = JsonPath.read(resultado.andReturn().getResponse().getContentAsString(), caminho);
        return id.longValue();
    }

    protected Long criarLaboratorio(String nome, String cnpj) throws Exception {
        return idDe(postJson("/api/laboratorios", """
                {"nome": "%s", "inscricaoFiscal": "%s", "endereco": "Av. Central, 100"}
                """.formatted(nome, cnpj)));
    }

    protected Long criarPropriedade(String nome, String cpf, double area) throws Exception {
        return idDe(postJson("/api/propriedades", """
                {"nome": "%s", "inscricaoFiscal": "%s", "endereco": "Rodovia BR 101", "areaHectares": %s}
                """.formatted(nome, cpf, area)));
    }

    protected String produtorJson(String cpf, Long laboratorioId, String propriedadeIds,
                                  String dataInicial, String observacoes) {
        return """
                {
                  "nome": "Manoel da Silva",
                  "inscricaoFiscal": "%s",
                  "endereco": "Linha Santa Cruz",
                  "dataInicial": "%s",
                  "dataFinal": "2026-12-31T00:00:00Z",
                  "observacoes": "%s",
                  "valorProducao": 100000,
                  "percentualComissao": 2.5,
                  "laboratorioId": %d,
                  "propriedadeIds": [%s]
                }
                """.formatted(cpf, dataInicial, observacoes, laboratorioId, propriedadeIds);
    }

    protected Long criarProdutor(String cpf, Long laboratorioId, String propriedadeIds) throws Exception {
        return idDe(postJson("/api/produtores",
                produtorJson(cpf, laboratorioId, propriedadeIds, "2026-01-10T12:00:00Z", "sem observacoes")));
    }
}
