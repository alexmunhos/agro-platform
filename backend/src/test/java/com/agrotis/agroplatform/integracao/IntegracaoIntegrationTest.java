package com.agrotis.agroplatform.integracao;

import com.agrotis.agroplatform.IntegrationTest;
import com.agrotis.agroplatform.integracao.application.ProcessadorMensagens;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class IntegracaoIntegrationTest extends IntegrationTest {

    @Autowired
    private ProcessadorMensagens processador;

    @Test
    void recebeLoteEProcessaDepoisDeFormaAssincrona() throws Exception {
        Long lote = idDe(postJson("/api/integracao/lotes", loteDeProdutor("Primeira carga"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.mensagens[0].status").value("PENDENTE")));

        processarFila();

        mvc.perform(get("/api/integracao/lotes/{id}", lote))
                .andExpect(jsonPath("$.mensagens[0].status").value("PROCESSADO"))
                .andExpect(jsonPath("$.mensagens[0].resultado").value("CRIADO"));
        mvc.perform(get("/api/produtores"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].laboratorio.nome").value("Laboratório Modelo 1"))
                .andExpect(jsonPath("$[0].propriedades", hasSize(2)));
    }

    @Test
    void reenviarOMesmoLoteNaoDuplicaNada() throws Exception {
        postJson("/api/integracao/lotes", loteDeProdutor("Primeira carga"));
        processarFila();

        Long reenvio = idDe(postJson("/api/integracao/lotes", loteDeProdutor("Primeira carga")));
        processarFila();

        mvc.perform(get("/api/integracao/lotes/{id}", reenvio))
                .andExpect(jsonPath("$.mensagens[0].resultado").value("SEM_ALTERACAO"));
        mvc.perform(get("/api/produtores")).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/laboratorios")).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/propriedades")).andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void payloadAlteradoAtualizaOCadastro() throws Exception {
        postJson("/api/integracao/lotes", loteDeProdutor("Primeira carga"));
        processarFila();

        Long segundo = idDe(postJson("/api/integracao/lotes", loteDeProdutor("Segunda carga")));
        processarFila();

        mvc.perform(get("/api/integracao/lotes/{id}", segundo))
                .andExpect(jsonPath("$.mensagens[0].resultado").value("ATUALIZADO"));
        mvc.perform(get("/api/produtores"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].observacoes").value("Segunda carga"));
    }

    @Test
    void payloadDoEnunciadoVaiParaDlqEPodeSerCorrigido() throws Exception {
        postJson("/api/integracao/lotes", """
                {
                  "sistemaOrigem": "ERP",
                  "tipoEntidade": "LABORATORIO",
                  "itens": [
                    {"id": 9876, "nome": "Laboratório Modelo 1", "inscricaoFiscal": "11.222.333/0001-44", "endereco": "Av. Central, 100"}
                  ]
                }
                """);
        processarFila();

        Long mensagem = idDe(mvc.perform(get("/api/integracao/mensagens").param("status", "DLQ"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].ultimoErro").value("Inscrição fiscal inválida: dígito verificador incorreto.")),
                "$[0].id");

        mvc.perform(post("/api/integracao/mensagens/{id}/reprocessar", mensagem)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id": 9876, "nome": "Laboratório Modelo 1", "inscricaoFiscal": "11.222.333/0001-81", "endereco": "Av. Central, 100"}
                                """))
                .andExpect(jsonPath("$.status").value("PENDENTE"));
        processarFila();

        mvc.perform(get("/api/integracao/mensagens").param("status", "DLQ")).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/api/laboratorios")).andExpect(jsonPath("$[0].inscricaoFiscal").value("11.222.333/0001-81"));
    }

    @Test
    void reconciliaPorCnpjMantendoOsCamposQueNaoVieram() throws Exception {
        postJson("/api/laboratorios", """
                {"nome": "Lab Interno", "inscricaoFiscal": "11444777000161", "endereco": "Rua Interna, 5"}
                """);

        Long lote = idDe(postJson("/api/integracao/lotes", """
                {
                  "sistemaOrigem": "LIMS",
                  "tipoEntidade": "LABORATORIO",
                  "itens": [{"id": "L-77", "nome": "Lab Renomeado", "inscricaoFiscal": "11.444.777/0001-61"}]
                }
                """));
        processarFila();

        mvc.perform(get("/api/integracao/lotes/{id}", lote))
                .andExpect(jsonPath("$.mensagens[0].resultado").value("ATUALIZADO"));
        mvc.perform(get("/api/laboratorios"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nome").value("Lab Renomeado"))
                .andExpect(jsonPath("$[0].endereco").value("Rua Interna, 5"));
    }

    @Test
    void resumoDosLotesEReprocessamentoDasFalhas() throws Exception {
        Long lote = idDe(postJson("/api/integracao/lotes", """
                {
                  "sistemaOrigem": "LIMS",
                  "tipoEntidade": "LABORATORIO",
                  "itens": [
                    {"id": "L-1", "nome": "Lab bom", "inscricaoFiscal": "11222333000181", "endereco": "Rua A"},
                    {"id": "L-2", "nome": "Lab ruim", "inscricaoFiscal": "11111111111111", "endereco": "Rua B"},
                    {"nome": "Sem id", "inscricaoFiscal": "11222333000262", "endereco": "Rua C"}
                  ]
                }
                """));
        processarFila();

        mvc.perform(get("/api/integracao/lotes"))
                .andExpect(jsonPath("$[0].total").value(3))
                .andExpect(jsonPath("$[0].processadas").value(1))
                .andExpect(jsonPath("$[0].dlq").value(2));

        mvc.perform(post("/api/integracao/lotes/{id}/reprocessar", lote))
                .andExpect(status().isOk());
        mvc.perform(get("/api/integracao/lotes"))
                .andExpect(jsonPath("$[0].pendentes").value(2))
                .andExpect(jsonPath("$[0].dlq").value(0));
    }

    @Test
    void loteSemItensEhRejeitado() throws Exception {
        postJson("/api/integracao/lotes", """
                {"sistemaOrigem": "ERP", "tipoEntidade": "PRODUTOR", "itens": []}
                """)
                .andExpect(status().isBadRequest());
    }

    private void processarFila() {
        while (processador.processarProxima()) {
        }
    }

    private String loteDeProdutor(String observacoes) {
        return """
                {
                  "sistemaOrigem": "ERP",
                  "tipoEntidade": "PRODUTOR",
                  "itens": [
                    {
                      "id": "P-1001",
                      "nome": "Manoel da Silva Ribeiro",
                      "inscricaoFiscal": "935.411.347-80",
                      "endereco": "Linha Santa Cruz",
                      "dataInicial": "2026-06-11T12:00:00Z",
                      "dataFinal": "2026-06-15T18:00:00Z",
                      "observacoes": "%s",
                      "laboratorio": {"id": 9876, "nome": "Laboratório Modelo 1", "inscricaoFiscal": "11.222.333/0001-81", "endereco": "Av. Central, 100"},
                      "propriedades": [
                        {"id": 123, "nome": "Fazenda Sol Nascente", "inscricaoFiscal": "529.982.247-25", "endereco": "BR 101", "areaHectares": 320},
                        {"id": 124, "nome": "Fazenda Vista Alegre", "inscricaoFiscal": "111.444.777-35", "endereco": "Estrada Municipal", "areaHectares": 85.5}
                      ]
                    }
                  ]
                }
                """.formatted(observacoes);
    }
}
