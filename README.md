# Agro Platform

Plataforma para gestão de cadastros do ecossistema agrícola (produtores, propriedades e laboratórios), com integração assíncrona de dados vindos de sistemas parceiros, motor de cálculo financeiro e consulta analítica de laboratórios.

Desenvolvida como resposta ao desafio técnico Full-Stack da Agrotis.

| Camada | Tecnologias |
|---|---|
| Backend | Java 21, Spring Boot 3.4, Spring Data JPA, Liquibase, PostgreSQL 16, springdoc-openapi |
| Frontend | React 18, TypeScript, Vite, React Router |
| Infra | Docker, Docker Compose, nginx |
| Testes | JUnit 5, Spring Boot Test, Testcontainers |

---

## Como rodar

### Com Docker (recomendado)

Pré-requisito: Docker com Docker Compose.

```bash
docker compose up -d --build
```

Na primeira execução o build leva cerca de um minuto. O compose sobe os serviços em ordem: a API só inicia depois que o Postgres está pronto, e o frontend só depois que a API responde no health check.

| Serviço | Endereço |
|---|---|
| Frontend | http://localhost:3000 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI (JSON) | http://localhost:8080/v3/api-docs |
| Health check | http://localhost:8080/actuator/health |
| PostgreSQL | `localhost:5432`, banco `agro_platform`, usuário e senha `agro` |

Para parar e apagar os dados:

```bash
docker compose down -v
```

### Desenvolvimento local

Pré-requisitos: Java 21, Node 20+ e Docker (para o banco).

```bash
docker compose up -d postgres
```

```bash
cd backend && ./mvnw spring-boot:run
```

```bash
cd frontend && npm install && npm run dev
```

O frontend fica em http://localhost:5173 e repassa as chamadas `/api` para a API na porta 8080 (proxy do Vite).

Também é possível subir a API com um Postgres descartável via Testcontainers, sem depender do compose:

```bash
cd backend && ./mvnw spring-boot:test-run
```

### Testando o integrador rapidamente

No frontend, a tela **Monitoramento > Enviar lote** traz três exemplos prontos: um produtor válido com laboratório e propriedades aninhados, o payload exatamente como está no enunciado (que vai para a DLQ, veja [Decisões](#decisões-de-design)) e um lote de laboratórios com um item inválido. Os mesmos payloads podem ser enviados pelo Swagger em `POST /api/integracao/lotes`.

---

## Arquitetura

```mermaid
flowchart LR
    U[Navegador] --> N["Frontend<br/>React + nginx<br/>:3000"]
    N -- "/api/*" --> API

    subgraph API["API Spring Boot :8080"]
        direction TB
        C[cadastro]
        F[financeiro]
        A[analitico]
        I[integracao]
        W(["Worker agendado"])
        A --> F
        I --> C
        W --> I
    end

    P[(PostgreSQL)]
    API --> P
    S["Sistemas parceiros<br/>ERP / LIMS / Governo"] -- "POST /api/integracao/lotes" --> API
```

O backend é um monólito modular. Cada módulo é um contexto delimitado (bounded context) com as mesmas três camadas da arquitetura hexagonal:

```
<modulo>/
  domain/          modelos, regras de negócio e portas (interfaces de repositório)
  application/     casos de uso, DTOs e orquestração
  infrastructure/  adaptadores: controllers REST, JPA, worker agendado
```

A dependência sempre aponta para dentro: `infrastructure` conhece `application` e `domain`, e o `domain` não conhece Spring Web nem JPA. As entidades JPA ficam separadas dos modelos de domínio e são convertidas por mappers.

| Módulo | Responsabilidade |
|---|---|
| `cadastro` | Produtor, Propriedade e Laboratório: CRUD, validações e vínculos |
| `financeiro` | Motor de cálculo financeiro por tipo de entidade |
| `analitico` | Consulta consolidada de laboratórios |
| `integracao` | Ingestão de lotes, fila em banco, worker, idempotência, retry, DLQ e reconciliação |
| `shared` | Value objects (`InscricaoFiscal`, `Endereco`), exceções e tratamento de erros HTTP |

Entre os módulos, a dependência também tem direção única: `analitico` usa o `financeiro`, `integracao` usa os casos de uso do `cadastro`, e o `cadastro` não depende de nenhum deles.

---

## Funcionalidades

### Cadastros

- Toda entidade tem nome, inscrição fiscal e endereço, os três como value objects imutáveis e autovalidáveis. `InscricaoFiscal` valida formato e dígitos verificadores de CPF e CNPJ, guarda só os dígitos e devolve o valor formatado. `Nome` e `Endereco` exigem conteúdo, removem espaços do começo e do fim e respeitam o tamanho das colunas (150 e 255 caracteres), devolvendo `400` com mensagem clara em vez de estourar no banco.
- **Produtor ↔ Propriedade (1:N):** uma propriedade pertence a no máximo um produtor. Tentar vincular uma propriedade de outro produtor retorna `409`. Ao editar um produtor, as propriedades retiradas da lista são desvinculadas, sem serem apagadas.
- **Produtor ↔ Laboratório (N:1):** todo produtor tem exatamente um laboratório.
- **Exclusão só sem vínculos:** nada é desvinculado automaticamente numa exclusão. Excluir um produtor com propriedades, uma propriedade vinculada a um produtor ou um laboratório com produtores retorna `409`, com a mensagem dizendo o que desvincular primeiro. O vínculo do produtor com o laboratório não bloqueia a exclusão do produtor, já que todo produtor tem laboratório e excluí-lo não deixa o laboratório inconsistente.
- CPF/CNPJ duplicado na mesma entidade retorna `409`.
- Erros seguem o formato RFC 7807 (`application/problem+json`). Erros de validação trazem o campo `campos` com a mensagem de cada campo inválido.

### Motor financeiro

Exposto em `GET /api/financeiro/{tipo}/{id}`, com `tipo` igual a `PRODUTOR`, `PROPRIEDADE` ou `LABORATORIO`.

| Entidade | Base | Cálculo |
|---|---|---|
| Produtor | Comissão de produção | `valorProducao × percentualComissao / 100` |
| Propriedade | Taxas operacional e territorial | `taxaOperacional + areaHectares × taxaTerritorialPorHectare` |
| Laboratório | Taxas operacional e territorial | `taxaOperacional + (soma da área das propriedades dos seus produtores) × taxaTerritorialPorHectare` |

As taxas ficam em configuração, não no cadastro:

```yaml
financeiro:
  propriedade:
    taxa-operacional: 500.00
    taxa-territorial-por-hectare: 12.50
  laboratorio:
    taxa-operacional: 2000.00
    taxa-territorial-por-hectare: 3.00
```

**Como é extensível:** cada regra é uma classe que implementa `CalculadoraFinanceira` (padrão Strategy). O `MotorFinanceiro` recebe todas as implementações por injeção e escolhe pelo tipo, sem `if` ou `switch`. Uma regra nova é uma nova classe anotada com `@Component`. Os dados de entrada chegam por uma porta (`DadosFinanceirosPort`), então as calculadoras não conhecem JPA nem o módulo de cadastro. Todas calculam em lote, recebendo uma lista de IDs, o que evita N+1 quando usadas pela consulta analítica.

### Consulta analítica de laboratórios

`GET /api/analitico/laboratorios`

| Parâmetro | Obrigatório | Descrição |
|---|---|---|
| `qtdMinimaProdutores` | Sim | Só retorna laboratórios com pelo menos X produtores |
| `dataInicialInicio` / `dataInicialFim` | Não | Intervalo da `dataInicial` dos produtores (ISO-8601, ex.: `2026-01-01T00:00:00Z`) |
| `dataFinalInicio` / `dataFinalFim` | Não | Intervalo da `dataFinal` dos produtores |
| `buscaTexto` | Não | Busca parcial, sem diferenciar maiúsculas (`ILIKE`), nas observações do produtor |

Resposta: `id`, `nome` em caixa alta, `totalProdutores` e `valorFinanceiroConsolidado`.

Ordenação: `totalProdutores` decrescente. Quando algum filtro de data inicial é informado, os empates são ordenados pela menor `dataInicial` (produtor mais antigo), crescente.

Cada chamada executa duas consultas, qualquer que seja a quantidade de laboratórios: uma consulta JPQL com `GROUP BY` e `HAVING`, já filtrada e ordenada no banco, e uma chamada ao motor financeiro com todos os IDs de uma vez.

### Integrador de dados

```mermaid
flowchart TD
    A["POST /api/integracao/lotes"] --> B["Grava lote + mensagens<br/>status PENDENTE"]
    B --> R["202 Accepted"]
    B -.-> W["Worker a cada 2s<br/>SELECT ... FOR UPDATE SKIP LOCKED"]
    W --> V{"Vínculo externo<br/>com mesmo hash?"}
    V -- sim --> SA["PROCESSADO<br/>SEM_ALTERACAO"]
    V -- não --> E{"Registro já existe?<br/>vínculo ou CPF/CNPJ"}
    E -- não --> CR["Cria: CRIADO"]
    E -- sim --> ES["Aplica estratégia:<br/>MERGE / SOBRESCREVER / MANTER_INTERNO"]
    W -- "erro permanente" --> DLQ["DLQ"]
    W -- "erro passageiro" --> RT{"Tentativas<br/>esgotadas?"}
    RT -- não --> BK["PENDENTE<br/>próxima tentativa com backoff"]
    RT -- sim --> DLQ
    DLQ -- "reprocessar" --> B
```

**Fila em banco (Transactional Inbox).** A ingestão grava o lote e uma mensagem por item na mesma transação e responde `202 Accepted`, sem processar nada na hora. Um worker agendado (`@Scheduled`) busca uma mensagem pendente por vez com `SELECT ... FOR UPDATE SKIP LOCKED`: a linha fica travada para esse worker, e outra instância da aplicação pula essa linha em vez de esperar. Assim é possível escalar horizontalmente sem processar a mesma mensagem duas vezes.

**Duas transações.** O worker segura o lock da mensagem numa transação, e a gravação no cadastro roda em outra (`REQUIRES_NEW`). Se o cadastro falhar, só ele é desfeito, e o status da mensagem com o erro continua sendo gravado.

**Idempotência.** A tabela `vinculo_externo` liga o ID do sistema de origem ao ID interno e guarda o hash SHA-256 do payload. Reenviar o mesmo payload resulta em `SEM_ALTERACAO`, sem tocar no cadastro. Uma constraint única em `(sistema_origem, tipo_entidade, external_id)` garante isso também em caso de concorrência.

**Retry e DLQ.**
- Erros de regra de negócio (`DomainException`: CPF inválido, campo obrigatório ausente, conflito de vínculo) são permanentes e vão direto para a DLQ.
- Qualquer outra exceção (banco indisponível, deadlock, corrida de inserção) é passageira: a mensagem volta para `PENDENTE` com a próxima tentativa em `intervaloBase × 2^(tentativa-1)`. Com a configuração padrão: 5s, 10s, 20s e 40s. Ao atingir `max-tentativas`, vai para a DLQ.

**Reconciliação.** Quando o registro já existe (pelo vínculo externo ou pelo CPF/CNPJ), a estratégia configurada decide o que fazer:

| Estratégia | Comportamento |
|---|---|
| `MERGE` (padrão) | Atualiza só os campos que vieram preenchidos e mantém os demais do cadastro interno |
| `SOBRESCREVER` | O payload externo substitui o registro interno |
| `MANTER_INTERNO` | Não altera o cadastro, apenas cria o vínculo (`VINCULADO`) |

No payload de produtor, o laboratório e as propriedades aninhados são sincronizados primeiro, cada um com seu próprio vínculo externo, e depois o produtor. A sincronização reutiliza os casos de uso do cadastro, então todas as regras de negócio valem também para dados integrados.

```yaml
integracao:
  worker:
    intervalo-ms: 2000
    tamanho-lote: 50
  retry:
    max-tentativas: 5
    intervalo-base: 5s
  estrategia-reconciliacao: MERGE
```

**Formato do lote:**

```json
{
  "sistemaOrigem": "ERP",
  "tipoEntidade": "PRODUTOR",
  "itens": [
    {
      "id": "P-1001",
      "nome": "Manoel da Silva Ribeiro",
      "inscricaoFiscal": "935.411.347-80",
      "endereco": "Linha Santa Cruz, s/n",
      "dataInicial": "2026-06-11T12:00:00Z",
      "dataFinal": "2026-06-15T18:00:00Z",
      "valorProducao": 250000,
      "percentualComissao": 3.5,
      "observacoes": "Iniciando testes de integração",
      "laboratorio": { "id": 9876, "nome": "Laboratório Modelo 1", "inscricaoFiscal": "11.222.333/0001-81", "endereco": "Av. Central, 100" },
      "propriedades": [
        { "id": 123, "nome": "Fazenda Sol Nascente", "inscricaoFiscal": "529.982.247-25", "endereco": "Rodovia BR 101, Km 45", "areaHectares": 320 }
      ]
    }
  ]
}
```

O campo `id` de cada item é o identificador no sistema de origem.

---

## Endpoints

| Método | Caminho | Descrição |
|---|---|---|
| `GET` `POST` | `/api/produtores` | Lista / cria produtores |
| `GET` `PUT` `DELETE` | `/api/produtores/{id}` | Busca / atualiza / exclui produtor |
| `GET` `POST` | `/api/propriedades` | Lista / cria propriedades |
| `GET` `PUT` `DELETE` | `/api/propriedades/{id}` | Busca / atualiza / exclui propriedade |
| `GET` `POST` | `/api/laboratorios` | Lista / cria laboratórios |
| `GET` `PUT` `DELETE` | `/api/laboratorios/{id}` | Busca / atualiza / exclui laboratório |
| `GET` | `/api/financeiro/{tipo}/{id}` | Valor financeiro de uma entidade |
| `GET` | `/api/analitico/laboratorios` | Consulta consolidada de laboratórios |
| `POST` | `/api/integracao/lotes` | Recebe um lote para processamento assíncrono |
| `GET` | `/api/integracao/lotes` | Resumo dos lotes com contagem por status |
| `GET` | `/api/integracao/lotes/{id}` | Detalhe de um lote e suas mensagens |
| `POST` | `/api/integracao/lotes/{id}/reprocessar` | Devolve para a fila as mensagens do lote que estão na DLQ |
| `GET` | `/api/integracao/mensagens?status=DLQ` | Lista mensagens por status |
| `POST` | `/api/integracao/mensagens/{id}/reprocessar` | Reprocessa uma mensagem da DLQ, com payload corrigido opcional no corpo |

A documentação completa, com schemas e exemplos, está no Swagger UI.

---

## Frontend

| Tela | O que faz |
|---|---|
| Produtores | Listagem com editar e excluir, e formulário com seleção múltipla de propriedades e seleção única de laboratório |
| Propriedades e Laboratórios | Cadastros estruturais, com formulário e listagem |
| Dashboard de laboratórios | Filtros do endpoint analítico, total de produtores e valor consolidado por laboratório |
| Monitoramento | Lotes recebidos, mensagens de cada lote, DLQ com reprocessamento ou correção de payload, e envio de lotes de exemplo. Atualiza a cada 3 segundos |

O frontend chama a API por caminhos relativos (`/api/...`). Em desenvolvimento o proxy do Vite repassa para a porta 8080. No Docker, o nginx serve os arquivos estáticos, faz o proxy reverso de `/api` para o container da API e devolve o `index.html` para as rotas do React. Com isso não é preciso configurar CORS.

---

## Observabilidade

- **Logs estruturados** em JSON no formato ECS (Elastic Common Schema), com o suporte nativo do Spring Boot 3.4.
- **Correlation ID:** cada requisição recebe um `correlationId` (do header `X-Correlation-Id` ou gerado), presente em todos os logs da requisição e devolvido no header da resposta.
- **Contexto do integrador:** durante o processamento de uma mensagem, os logs carregam `loteId`, `mensagemId` e `externalId`. Lote recebido, mensagem processada, retry agendado e envio para a DLQ geram log.
- **Health check:** `GET /actuator/health`, usado pelo Docker Compose.

---

## Testes

Pré-requisito: Docker em execução, porque os testes de integração sobem um PostgreSQL real com Testcontainers.

```bash
cd backend && ./mvnw test
```

São 63 testes, que rodam em cerca de 15 segundos.

**Unitários** (sem Spring nem banco):

| Classe | O que cobre |
|---|---|
| `InscricaoFiscalTest` | CPF e CNPJ válidos com e sem máscara, formatação, dígito verificador inválido (incluindo os documentos do enunciado), dígitos repetidos e tamanho errado |
| `NomeEnderecoTest` | Remoção de espaços nas pontas, igualdade por valor, obrigatoriedade e tamanho máximo |
| `ProdutorTest` | Regras do agregado: datas, laboratório obrigatório, limites do percentual de comissão e campos financeiros opcionais |
| `MotorFinanceiroTest` | As três calculadoras com taxas fixas, escolha da estratégia pelo tipo, cálculo em lote e proteção contra duas estratégias para o mesmo tipo |
| `MensagemIntegracaoTest` | Backoff exponencial (5s, 10s, 20s), DLQ ao esgotar as tentativas, falha permanente e regras do reprocessamento |
| `ProcessadorMensagensTest` | Classificação de erros: `DomainException` vai para a DLQ e erro de infraestrutura agenda nova tentativa |

**Integração** (Spring Boot completo, MockMvc e PostgreSQL via Testcontainers):

| Classe | O que cobre |
|---|---|
| `CadastroIntegrationTest` | Vínculos produtor/propriedade/laboratório, desvínculo na edição, bloqueio de exclusão com vínculos e liberação depois de desvincular, conflitos (`409`), limite de tamanho do nome, erros em `ProblemDetail`, `X-Correlation-Id` e versão do OpenAPI |
| `FinanceiroIntegrationTest` | Cálculos com dados vindos do banco, incluindo a soma de área do laboratório |
| `LaboratorioAnaliticoIntegrationTest` | Cada filtro, a ordenação com e sem filtro de data inicial, nome em caixa alta, valor consolidado e validação de `qtdMinimaProdutores` |
| `IntegracaoIntegrationTest` | Ingestão assíncrona com aninhados, reenvio idempotente (`SEM_ALTERACAO`), atualização, DLQ com correção e reprocessamento, reconciliação `MERGE` por CNPJ e resumo dos lotes |

Os testes de integração compartilham um único container e limpam as tabelas antes de cada teste. O worker agendado fica desligado nesses testes, e cada teste processa a fila explicitamente, o que deixa o resultado determinístico, sem esperas por tempo.

---

## Decisões de design

- **Monólito modular com arquitetura hexagonal**, em vez de microsserviços. Os módulos têm fronteiras claras e poderiam ser extraídos, mas para o escopo do desafio um deploy único é mais simples de operar e de avaliar.
- **Fila em PostgreSQL em vez de RabbitMQ ou Kafka.** O enunciado permite fila em banco relacional. A gravação da mensagem é transacional junto com os dados, não há infraestrutura extra, e o painel de monitoramento é uma consulta SQL. O `SKIP LOCKED` permite vários workers concorrentes. Para volumes muito maiores, a troca por um broker ficaria restrita ao módulo `integracao`.
- **A integração reutiliza os casos de uso do cadastro**, em vez de gravar direto no banco. Validações, unicidade de CPF/CNPJ e regras de vínculo valem igualmente para dados vindos da UI e de parceiros.
- **Campos financeiros escolhidos por nós.** O enunciado não define os atributos dos cálculos. Foram adotados `valorProducao` e `percentualComissao` no produtor e `areaHectares` na propriedade. As taxas ficam em configuração por serem parâmetros de negócio, não dados de cada registro. Os campos são opcionais (assumem 0), porque o payload de exemplo do enunciado não os traz.
- **O payload de exemplo do enunciado vai para a DLQ, de propósito.** Ele não tem `inscricaoFiscal` nem `endereco` no produtor, nem `id` do sistema de origem, e os documentos `123.456.789-00`, `987.654.321-11` e `11.222.333/0001-44` têm dígito verificador inválido. Como o próprio enunciado exige inscrição fiscal válida em toda entidade, o sistema rejeita o payload com uma mensagem clara, e ele pode ser corrigido e reprocessado pelo painel.
- **Datas em UTC** (`Instant` e `TIMESTAMP WITH TIME ZONE`), seguindo o formato `...Z` do payload do enunciado.
- **Filtros opcionais de data com limites padrão.** Na consulta analítica, um filtro de data não informado vira um limite (1900-01-01 ou 9999-12-31) em vez de `:param IS NULL`. O PostgreSQL não consegue inferir o tipo de um parâmetro nulo nessa construção, e assim a consulta fica um `BETWEEN` simples, que aproveita os índices.
- **Contagem do analítico considera só os produtores que passam nos filtros**, enquanto o valor financeiro considera todos os produtores do laboratório, por representar o valor do laboratório.
- **Vínculo Produtor ↔ Propriedade mantido só em `propriedade.produtor_id`**, sincronizado pelo caso de uso com os métodos de domínio `vincularProdutor` e `desvincularProdutor`.
- **Exclusão bloqueada enquanto houver vínculo**, em vez de desvincular ou apagar em cascata. Nada some sem o usuário perceber: a mensagem de erro diz exatamente o que desvincular primeiro.
- **Liquibase** para as migrations e `ddl-auto: validate`: o Hibernate nunca altera o schema, só confere se as entidades batem com ele.

## Limitações e próximos passos

O que eu faria antes de colocar em produção:

- Autenticação e autorização (por exemplo, OAuth2 com JWT) e autenticação específica para os sistemas parceiros na API de integração.
- Paginação nas listagens e na consulta de lotes e mensagens.
- Métricas (Micrometer com Prometheus) do tamanho da fila, da taxa de erro e do tempo de processamento, com alertas para crescimento da DLQ.
- Limpeza ou arquivamento periódico das mensagens processadas.
- Jitter no backoff, para evitar que muitas mensagens tentem de novo no mesmo instante.
- Pipeline de CI rodando os testes a cada push.

---

## Estrutura do repositório

```
agro-platform/
├── backend/
│   ├── src/main/java/com/agrotis/agroplatform/
│   │   ├── cadastro/      produtores, propriedades e laboratórios
│   │   ├── financeiro/    motor de cálculo financeiro
│   │   ├── analitico/     consulta consolidada de laboratórios
│   │   ├── integracao/    ingestão, worker, retry, DLQ e reconciliação
│   │   └── shared/        value objects, exceções e configuração web
│   ├── src/main/resources/
│   │   ├── application.yaml
│   │   └── db/changelog/  migrations Liquibase
│   └── Dockerfile
├── frontend/
│   ├── src/
│   │   ├── api/           chamadas HTTP e tipos
│   │   ├── pages/         telas
│   │   └── components/    componentes compartilhados
│   ├── nginx.conf
│   └── Dockerfile
└── docker-compose.yml
```
