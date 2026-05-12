# Backend - Central Inteligente de Processamento de Pedidos

Este documento explica o backend do projeto em detalhes, com foco em clareza para revisao tecnica e entrevista.

## 1. Visao Geral Do Backend

O backend recebe pedidos escritos em texto livre, envia esse texto para uma IA interpretar e salva no banco apenas quando a resposta estruturada passa nas validacoes minimas.

Problema resolvido:

- Um usuario pode escrever um pedido de forma natural.
- A aplicacao transforma esse texto em dados estruturados.
- O backend valida os dados antes de salvar.
- A interface consegue listar e consultar pedidos ja processados.

Exemplo de texto livre:

```text
quero 5 salgadinhos para segundo sabado de fevereiro de 2027 para o valmas
```

Exemplo de pedido estruturado esperado:

```json
{
  "cliente": "valmas",
  "itens": [
    {
      "produto": "salgadinhos",
      "quantidade": 5,
      "unidade": "unidade"
    }
  ],
  "dataEntrega": "2027-02-13"
}
```

Fluxo principal:

1. O frontend envia o texto livre para `POST /pedido`.
2. O controller recebe a requisicao.
3. O service chama o parser de IA.
4. O parser envia um prompt para a Groq.
5. A IA retorna JSON.
6. O backend valida o JSON interpretado.
7. O pedido valido vira entidade JPA.
8. O repository salva no H2.
9. O backend retorna um DTO de resposta.

## 2. Arquitetura Escolhida

O backend usa MVC simples com Spring Boot.

Essa escolha foi feita porque o projeto e um MVP de teste tecnico. O objetivo e mostrar boa separacao de responsabilidades sem criar uma arquitetura maior do que o problema pede.

Nao foi usada Clean Architecture, DDD, CQRS, filas ou microservicos porque:

- o dominio e pequeno;
- existem poucos endpoints;
- o fluxo principal e linear;
- a prioridade e legibilidade;
- excesso de camadas dificultaria a explicacao em entrevista.

Separacao usada:

- `Controller`: recebe HTTP e delega para o service.
- `Service`: concentra regra de negocio, validacao e persistencia.
- `Repository`: acessa o banco via Spring Data JPA.
- `DTO`: define contratos de entrada, saida e resposta da IA.
- `Model`: representa entidades persistidas no banco.
- `GroqPedidoParser`: concentra a integracao com IA.
- `Exception`: concentra erros esperados e tratamento global.

## 3. Estrutura De Pastas

```text
backend
  src/main/java/br/com/centralpedidos
    controller
    dto
    exception
    model
    repository
    service
  src/main/resources
```

### `controller`

Contem `PedidoController`.

Responsabilidade:

- expor os endpoints REST;
- receber DTOs de request;
- retornar DTOs de response;
- nao acessar banco diretamente;
- nao conter regra de negocio.

### `dto`

Contem objetos usados para transporte de dados.

Principais DTOs:

- `PedidoTextoRequest`: entrada do `POST /pedido`.
- `PedidoResponse`: resposta com pedido salvo.
- `PedidoItemResponse`: item dentro da resposta.
- `AiPedidoResponse`: contrato esperado da IA.
- `AiPedidoItemResponse`: item retornado pela IA.
- `ErrorResponse`: formato padrao de erro HTTP.

DTOs evitam expor entidades JPA diretamente na API.

### `exception`

Contem excecoes esperadas e `GlobalExceptionHandler`.

Responsabilidade:

- transformar erros internos em respostas HTTP amigaveis;
- evitar stack trace e detalhes tecnicos no frontend;
- padronizar erros.

### `model`

Contem entidades JPA:

- `Pedido`
- `PedidoItem`

Essas classes representam o que e salvo no banco.

### `repository`

Contem `PedidoRepository`, que estende `JpaRepository`.

Responsabilidade:

- salvar pedidos;
- listar pedidos;
- buscar pedido por id.

### `service`

Contem:

- `PedidoService`
- `GroqPedidoParser`

`PedidoService` contem o fluxo de negocio. `GroqPedidoParser` contem a chamada HTTP para a IA.

## 4. Fluxo Do `POST /pedido`

Endpoint:

```http
POST /pedido
```

Request:

```json
{
  "texto": "quero 5 salgadinhos para segundo sabado de fevereiro de 2027 para o valmas"
}
```

Passo a passo:

1. O frontend envia o texto livre.
2. `PedidoController.criar` recebe `PedidoTextoRequest`.
3. Bean Validation garante que `texto` nao seja vazio.
4. O controller chama `PedidoService.criarPedido`.
5. O service remove espacos extras do texto.
6. O service chama `GroqPedidoParser.interpretar`.
7. O parser verifica se `GROQ_API_KEY` existe.
8. O parser monta o prompt com a data atual.
9. O parser chama a API da Groq.
10. A Groq retorna uma resposta no formato de chat completions.
11. O parser extrai `choices[0].message.content`.
12. O parser converte o conteudo JSON para `AiPedidoResponse`.
13. O service valida `success`.
14. O service valida pelo menos um item.
15. O service valida produto e quantidade dos itens.
16. O service normaliza campos opcionais.
17. O service cria `Pedido` e `PedidoItem`.
18. `PedidoRepository.save` persiste o pedido.
19. O service converte a entidade para `PedidoResponse`.
20. O controller retorna `201 Created`.

## 5. Integracao Com IA

O provedor usado e a Groq.

Configuracao:

```properties
groq.api.key=${GROQ_API_KEY:}
groq.model=${GROQ_MODEL:llama-3.3-70b-versatile}
groq.url=${GROQ_URL:https://api.groq.com/openai/v1/chat/completions}
```

A URL possui `/openai/v1` porque a Groq oferece um endpoint compativel com o formato de chat completions da OpenAI. A chave, o modelo e a cobranca sao da Groq.

### Variavel De Ambiente

Windows PowerShell:

```powershell
$env:GROQ_API_KEY="sua-chave"
```

Linux/macOS:

```bash
export GROQ_API_KEY="sua-chave"
```

Se `GROQ_API_KEY` nao estiver configurada, o backend retorna erro amigavel e nao tenta interpretar o pedido localmente.

### Por Que Usar IA

O input do usuario e linguagem natural. Frases podem variar muito:

- "quero 14 pregos para 10 de janeiro para o jair"
- "manda 5 salgadinhos no segundo sabado de fevereiro de 2027 para o valmas"
- "preciso de 10 caixas de leite para amanha"

Regex fixa ficaria fragil, dificil de manter e limitada a frases previstas. A IA e usada justamente para interpretar variacoes reais de linguagem.

### Como O Backend Se Protege

O backend nao confia cegamente na IA.

Mesmo quando a IA responde, o service valida:

- se a resposta veio;
- se `success` e `true`;
- se existe pelo menos um item;
- se cada item possui produto;
- se cada item possui quantidade;
- se a quantidade e maior que zero;
- se a data esta em `YYYY-MM-DD`, quando informada.

Se algo estiver invalido, o pedido nao e salvo.

## 6. Contrato Esperado Da IA

Resposta valida:

```json
{
  "success": true,
  "cliente": "valmas",
  "itens": [
    {
      "produto": "salgadinhos",
      "quantidade": 5,
      "unidade": "unidade"
    }
  ],
  "dataEntrega": "2027-02-13"
}
```

Resposta controlada quando faltam dados minimos:

```json
{
  "success": false,
  "message": "Nao consegui identificar os dados minimos do pedido. Informe pelo menos produto e quantidade."
}
```

Regras importantes:

- `success: true` apenas quando houver pelo menos um item com produto e quantidade.
- `cliente` pode vir vazio ou nulo; o backend normaliza para `desconhecido`.
- `unidade` pode vir vazia ou nula; o backend normaliza para `unidade`.
- `dataEntrega` pode ser nula.
- `dataEntrega`, quando existir, deve vir em `YYYY-MM-DD`.
- Se a IA nao entender o pedido, deve retornar `success: false`.

## 7. Validacoes

### Entrada HTTP

`PedidoTextoRequest.texto` usa `@NotBlank`.

Isso impede requests como:

```json
{
  "texto": ""
}
```

### Resposta Da IA

O backend rejeita o pedido quando:

- a resposta da IA e nula;
- `success` nao e `true`;
- a lista de itens esta vazia;
- algum item esta sem produto;
- alguma quantidade esta nula;
- alguma quantidade e menor ou igual a zero;
- a data informada nao esta em `YYYY-MM-DD`.

### Campos Obrigatorios

Para salvar:

- pelo menos um item;
- produto em cada item;
- quantidade maior que zero em cada item.

### Campos Opcionais

- `cliente`: se nao vier, vira `desconhecido`.
- `unidade`: se nao vier, vira `unidade`.
- `dataEntrega`: se nao vier, vira `null`.

## 8. Tratamento De Erros

`GlobalExceptionHandler` padroniza respostas de erro.

Principais casos:

### IA Nao Configurada

Quando `GROQ_API_KEY` nao existe:

```json
{
  "status": 400,
  "error": "Servico de IA nao configurado",
  "details": [
    "Servico de IA nao configurado. Defina a variavel de ambiente GROQ_API_KEY para interpretar pedidos em linguagem natural."
  ]
}
```

### IA Indisponivel

Quando a Groq retorna erro ou nao pode ser consultada:

```json
{
  "status": 502,
  "error": "Servico de IA indisponivel",
  "details": [
    "Nao foi possivel consultar a IA. Verifique a chave da Groq e tente novamente."
  ]
}
```

### Resposta Invalida Da IA

Quando a IA retorna JSON fora do contrato:

```json
{
  "status": 400,
  "error": "Pedido nao interpretado",
  "details": [
    "A IA retornou uma resposta fora do formato esperado."
  ]
}
```

### Pedido Sem Dados Minimos

Quando a IA retorna `success: false`:

```json
{
  "status": 400,
  "error": "Pedido nao interpretado",
  "details": [
    "Nao consegui identificar os dados minimos do pedido. Informe pelo menos produto e quantidade."
  ]
}
```

### Pedido Nao Encontrado

Quando `GET /pedido/{id}` nao encontra registro:

```json
{
  "status": 404,
  "error": "Pedido nao encontrado",
  "details": [
    "Pedido nao encontrado: 99"
  ]
}
```

Detalhes tecnicos, stack traces e corpo bruto de excecoes nao sao enviados ao frontend. Eles ficam restritos aos logs quando sao uteis para diagnostico.

Logs mantidos:

- erro ao chamar a IA;
- erro ao interpretar resposta da IA;
- erro inesperado no backend.

## 9. Banco De Dados

O projeto usa H2 em memoria.

Motivos:

- setup rapido;
- nao exige instalacao de banco externo;
- facilita avaliacao do teste tecnico;
- os dados podem ser descartaveis em ambiente de desenvolvimento.

Configuracao:

```properties
spring.datasource.url=jdbc:h2:mem:pedidosdb
spring.datasource.username=sa
spring.datasource.password=
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

### Entidade `Pedido`

Campos:

- `id`
- `cliente`
- `textoOriginal`
- `dataEntrega`
- `createdAt`
- `itens`

### Entidade `PedidoItem`

Campos:

- `id`
- `produto`
- `quantidade`
- `unidade`
- `pedido`

### Relacionamento

Um `Pedido` possui muitos `PedidoItem`.

No JPA:

- `Pedido` usa `@OneToMany`.
- `PedidoItem` usa `@ManyToOne`.
- `cascade = CascadeType.ALL` salva os itens junto com o pedido.
- `orphanRemoval = true` remove itens orfaos se forem retirados do pedido.

## 10. Endpoints

### `POST /pedido`

Objetivo:

Criar um pedido a partir de texto livre.

Request:

```json
{
  "texto": "Quero 14 pregos para 10 de janeiro para o jair"
}
```

Response `201 Created`:

```json
{
  "id": 1,
  "cliente": "jair",
  "textoOriginal": "Quero 14 pregos para 10 de janeiro para o jair",
  "dataEntrega": "2027-01-10",
  "createdAt": "2026-05-03T18:00:00Z",
  "itens": [
    {
      "id": 1,
      "produto": "pregos",
      "quantidade": 14,
      "unidade": "unidade"
    }
  ]
}
```

Possiveis erros:

- `400`: texto vazio.
- `400`: IA nao configurada.
- `400`: IA nao conseguiu identificar produto e quantidade.
- `400`: resposta da IA fora do contrato.
- `502`: IA indisponivel.

### `GET /pedidos`

Objetivo:

Listar todos os pedidos salvos.

Request:

Sem corpo.

Response `200 OK`:

```json
[
  {
    "id": 1,
    "cliente": "jair",
    "textoOriginal": "Quero 14 pregos para 10 de janeiro para o jair",
    "dataEntrega": "2027-01-10",
    "createdAt": "2026-05-03T18:00:00Z",
    "itens": [
      {
        "id": 1,
        "produto": "pregos",
        "quantidade": 14,
        "unidade": "unidade"
      }
    ]
  }
]
```

Possiveis erros:

- `500`: erro inesperado.

### `GET /pedido/{id}`

Objetivo:

Buscar um pedido especifico.

Request:

```http
GET /pedido/1
```

Response `200 OK`:

```json
{
  "id": 1,
  "cliente": "jair",
  "textoOriginal": "Quero 14 pregos para 10 de janeiro para o jair",
  "dataEntrega": "2027-01-10",
  "createdAt": "2026-05-03T18:00:00Z",
  "itens": [
    {
      "id": 1,
      "produto": "pregos",
      "quantidade": 14,
      "unidade": "unidade"
    }
  ]
}
```

Possiveis erros:

- `400`: id nao numerico.
- `404`: pedido nao encontrado.

## 11. Decisoes Tecnicas

### Monorepo

Backend e frontend ficam no mesmo repositorio para facilitar avaliacao e execucao do teste.

### Spring Boot MVC

MVC simples atende bem ao escopo:

- poucos endpoints;
- fluxo direto;
- regras concentradas no service;
- facil explicacao em entrevista.

### H2

H2 foi escolhido por simplicidade. Nao exige banco externo e permite testar rapidamente.

### DTOs

DTOs separam o contrato HTTP das entidades JPA. Isso evita expor detalhes do banco diretamente na API.

### Parser De IA Separado

`GroqPedidoParser` fica isolado porque a chamada externa tem preocupacoes proprias:

- montar prompt;
- chamar API;
- extrair resposta;
- converter JSON.

### Validacao No Backend

Mesmo usando IA, o backend valida a resposta antes de salvar. Isso evita persistir dados incompletos ou fora do formato esperado.

## 12. Como Rodar O Backend

Pre-requisitos:

- JDK 21
- Maven 3.9+
- chave da Groq

Configurar chave no Windows PowerShell:

```powershell
$env:GROQ_API_KEY="sua-chave"
```

Configurar chave no Linux/macOS:

```bash
export GROQ_API_KEY="sua-chave"
```

Rodar:

```bash
cd backend
mvn spring-boot:run
```

API:

```text
http://localhost:8080
```

H2 Console:

```text
http://localhost:8080/h2-console
```

Dados do H2:

```text
JDBC URL: jdbc:h2:mem:pedidosdb
User: sa
Password:
```

Modelo padrao da Groq:

```text
llama-3.3-70b-versatile
```

Para trocar o modelo:

```bash
export GROQ_MODEL="outro-modelo"
```

## 13. Pontos De Melhoria Futuros

Melhorias possiveis, sem implementar neste MVP:

- autenticacao;
- banco PostgreSQL;
- historico das chamadas da IA;
- Docker;
- observabilidade com metricas e tracing;
- cache para respostas repetidas;
- fila assincrona para processamento de pedidos;
- retry controlado em falhas temporarias da IA;
- auditoria de alteracoes em pedidos.
