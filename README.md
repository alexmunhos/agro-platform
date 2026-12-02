# Agro Platform

Desafio técnico Full-Stack da Agrotis: cadastro de produtores, propriedades e laboratórios, integração assíncrona com sistemas parceiros, motor de cálculo financeiro e um painel analítico de laboratórios.

**Stack:** Java 21, Spring Boot 3.4, PostgreSQL 16, Liquibase, React 18 com TypeScript, Docker.

## Como rodar

### Docker

```bash
docker compose up -d --build
```

- Frontend: http://localhost:3000
- Swagger: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

A API só sobe depois do banco ficar pronto, e o frontend só depois da API. Para parar e apagar os dados: `docker compose down -v`.

### Local

Precisa de Java 21, Node 20+ e Docker (só para o banco).

```bash
docker compose up -d postgres
```

Em um terminal, a API:

```bash
cd backend && ./mvnw spring-boot:run
```

Em outro, o frontend:

```bash
cd frontend && npm install && npm run dev
```

O frontend abre em http://localhost:5173 e repassa `/api` para a porta 8080.

## Testes

Precisa do Docker rodando, porque os testes de integração sobem um PostgreSQL de verdade com Testcontainers.

```bash
cd backend && ./mvnw test
```

São 63 testes:

- **Unitários:** validação de CPF/CNPJ, value objects, regras do produtor, as três fórmulas do motor financeiro, backoff e DLQ das mensagens de integração.
- **Integração (MockMvc + Testcontainers):** CRUD e regras de vínculo, cálculo financeiro com dados do banco, cada filtro e ordenação do endpoint analítico, e o integrador (processamento assíncrono, reenvio sem duplicar, DLQ, reprocessamento e reconciliação por CNPJ).

## Arquitetura

```mermaid
flowchart LR
    U[Navegador] --> N["Frontend<br/>React + nginx"]
    N -- "/api" --> API

    subgraph API["API Spring Boot"]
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

    API --> P[(PostgreSQL)]
    S["ERP / LIMS / Governo"] -- "POST /api/integracao/lotes" --> API
```

O backend é um monólito modular. Cada módulo é um contexto do domínio e tem três camadas:

- `domain`: modelos e regras de negócio, sem Spring nem JPA. Os repositórios são interfaces (portas).
- `application`: casos de uso.
- `infrastructure`: controllers, JPA e o worker (adaptadores).

As dependências apontam sempre para o `domain`. Entre os módulos também: `analitico` usa o `financeiro`, `integracao` usa o `cadastro`, e o `cadastro` não depende de ninguém.

## O que foi implementado

### Cadastros (2.1)

- Nome, CPF/CNPJ e endereço são value objects. O CPF/CNPJ valida formato e dígitos verificadores.
- Uma propriedade pertence a no máximo um produtor (1:N), e todo produtor tem exatamente um laboratório (N:1).
- Propriedades e laboratórios existem sozinhos e têm CRUD próprio.
- Não dá para excluir um registro com vínculo: produtor com propriedades, propriedade vinculada ou laboratório com produtores retornam `409`, dizendo o que desvincular antes.
- CPF/CNPJ repetido na mesma entidade retorna `409`. Erros seguem o formato RFC 7807.

### Integração (2.2)

`POST /api/integracao/lotes`

```json
{
  "sistemaOrigem": "ERP",
  "tipoEntidade": "LABORATORIO",
  "itens": [
    { "id": "L-1", "nome": "Laboratório Modelo", "inscricaoFiscal": "11.222.333/0001-81", "endereco": "Av. Central, 100" }
  ]
}
```

- **Fila em banco:** a API grava o lote e responde `202`. Um worker processa a cada 2 segundos, pegando uma mensagem por vez com `SELECT ... FOR UPDATE SKIP LOCKED`, o que permite rodar várias instâncias sem processar a mesma mensagem duas vezes.
- **Idempotência:** a tabela `vinculo_externo` liga o ID do parceiro ao ID interno e guarda um hash do payload. Reenviar o mesmo item não muda nada.
- **Retry e DLQ:** erro de regra (CPF inválido, campo faltando) vai direto para a DLQ. Erro de infraestrutura tenta de novo em 5s, 10s, 20s e 40s, e depois vai para a DLQ. Na tela de monitoramento dá para reprocessar ou corrigir o JSON.
- **Reconciliação:** se o registro já existe pelo vínculo ou pelo CPF/CNPJ, aplica a estratégia configurada: `MERGE` (padrão, mantém o que não veio), `SOBRESCREVER` ou `MANTER_INTERNO`.
- Produtores podem trazer o laboratório e as propriedades aninhados, e cada um é sincronizado com seu próprio vínculo.

### Motor financeiro (2.3)

`GET /api/financeiro/{PRODUTOR|PROPRIEDADE|LABORATORIO}/{id}`

| Entidade | Cálculo |
|---|---|
| Produtor | valor de produção × percentual de comissão |
| Propriedade | taxa operacional + área × taxa por hectare |
| Laboratório | taxa operacional + área das propriedades dos seus produtores × taxa por hectare |

As taxas ficam no `application.yaml`. Cada cálculo é uma classe que implementa `CalculadoraFinanceira` (Strategy), então uma regra nova é só uma classe nova.

### Consulta analítica (2.4)

`GET /api/analitico/laboratorios?qtdMinimaProdutores=1`

Filtros opcionais: `dataInicialInicio`, `dataInicialFim`, `dataFinalInicio`, `dataFinalFim` e `buscaTexto`. Retorna o nome em caixa alta, o total de produtores e o valor financeiro, ordenado pelo total. Com filtro de data inicial, empates vão pelo produtor mais antigo. São sempre duas consultas, sem N+1.

### Frontend (4.2)

Formulário e listagem de produtores (seleção múltipla de propriedades e única de laboratório), cadastro de propriedades e laboratórios, dashboard analítico e painel de monitoramento da integração (lotes, DLQ, reprocessamento e envio de lotes de exemplo).

### Observabilidade

No Docker, os logs saem em JSON (formato ECS), com `correlationId` em cada requisição e `loteId`/`mensagemId` nos logs do worker. Rodando local, saem em texto, que é mais fácil de ler. Para ter JSON fora do Docker, use `LOGGING_STRUCTURED_FORMAT_CONSOLE=ecs`. Health check em `/actuator/health`.

## Decisões de design

- **Fila no PostgreSQL em vez de RabbitMQ ou Kafka.** O enunciado permite. A mensagem é gravada na mesma transação, não precisa de infraestrutura extra e o painel é uma consulta SQL. Para volumes bem maiores, trocaria por um broker, mexendo só no módulo de integração.
- **Envelope no payload de integração.** O exemplo do item 3 não tem ID do sistema de origem, nem qual sistema enviou, nem CPF e endereço do produtor, e os documentos têm dígito verificador inválido. Sem esses dados não dá para cumprir a idempotência por ID externo e a reconciliação por CPF/CNPJ que o próprio enunciado pede. Por isso o lote traz `sistemaOrigem`, `tipoEntidade` e um `id` por item. Se o exemplo for enviado assim mesmo, ele vai para a DLQ com o motivo.
- **A integração usa os mesmos casos de uso do cadastro**, então as regras valem igual para a tela e para os parceiros.
- **Campos financeiros escolhidos por mim**, porque o enunciado não define: `valorProducao` e `percentualComissao` no produtor e `areaHectares` na propriedade. São opcionais e valem 0 se não vierem.
- **Datas em UTC**, como no exemplo do enunciado.
- **Filtros de data não informados viram limites padrão** (1900 a 9999) na consulta analítica, porque o PostgreSQL não aceita bem `:param IS NULL` com parâmetro nulo.
- **Liquibase com `ddl-auto: validate`:** o Hibernate só confere o schema, nunca altera.

## O que faria antes de produção

Autenticação, paginação, métricas da fila com alertas para a DLQ, limpeza de mensagens antigas, jitter no backoff e CI rodando os testes.
