# Central Inteligente de Processamento de Pedidos

Aplicacao full stack simples para transformar pedidos em texto livre em pedidos estruturados usando IA.

O usuario digita algo como:

```text
Quero 14 pregos para 10 de janeiro para o jair
```

O backend envia o texto para a Groq, valida a resposta estruturada, salva pedidos validos no H2 e retorna os dados para o frontend listar e exibir.

## Tecnologias

- Backend: Java 21, Spring Boot MVC, Spring Web, Spring Data JPA, Bean Validation e H2
- Frontend: React, Vite, TailwindCSS, Material UI e Axios
- IA: Groq via `GROQ_API_KEY`

## Estrutura

```text
/backend   aplicacao Spring Boot
/frontend  aplicacao React com Vite
```

## Como Rodar O Backend

Pre-requisitos:

- JDK 21
- Maven 3.9+
- chave da Groq

Windows PowerShell:

```powershell
$env:GROQ_API_KEY="sua-chave"
cd backend
mvn spring-boot:run
```

Linux/macOS:

```bash
export GROQ_API_KEY="sua-chave"
cd backend
mvn spring-boot:run
```

Backend:

```text
http://localhost:8080
```

H2 Console:

```text
http://localhost:8080/h2-console
```

## Como Rodar O Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend:

```text
http://localhost:5173
```

## Endpoints

- `POST /pedido`: interpreta e salva pedido em texto livre
- `GET /pedidos`: lista pedidos salvos
- `GET /pedido/{id}`: busca pedido por id

## Uso De IA

O sistema depende de IA para interpretar linguagem natural. Ele nao usa regex fixa como parser principal.

Se `GROQ_API_KEY` nao estiver configurada, o backend retorna erro amigavel e nao salva o pedido.

Pedidos invalidos, incompletos ou nao interpretados pela IA retornam `400 Bad Request` com mensagem clara para ajustar o input.

## Como Usei IA No Desenvolvimento

Usei IA como apoio durante o desenvolvimento do projeto, principalmente para ganhar velocidade e revisar melhor algumas decisoes.

Ela me ajudou a montar a estrutura inicial do monorepo, separar backend e frontend, organizar o backend em Controller, Service, Repository, DTOs e Entities, e pensar em uma forma simples de manter o projeto facil de explicar em uma entrevista.

Tambem usei IA para revisar o prompt enviado para a Groq, melhorar mensagens de erro, pensar em casos invalidos e refatorar o backend para ficar mais enxuto. Depois disso, revisei o codigo, removi complexidades desnecessarias e ajustei o fluxo para manter o MVP simples.

Na documentacao, usei IA para me ajudar a estruturar o README e o BACKEND.md, mas adaptei o texto para refletir as decisoes do projeto e deixar claro o que foi feito.

Em resumo, usei IA como uma ferramenta de apoio para acelerar criacao, revisao e documentacao. As decisoes finais de arquitetura, validacao, tratamento de erros e organizacao do codigo foram revisadas por mim.

## Documentacao Detalhada Do Backend

A documentacao completa do backend esta em:

[backend/BACKEND.md](backend/BACKEND.md)
