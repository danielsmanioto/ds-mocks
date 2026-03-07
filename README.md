# 🧪 ds-mocks — Guia Prático de Mocks de API

> **Projeto educacional** demonstrando as principais ferramentas de mock de API  
> utilizando a **ViaCEP** (`https://viacep.com.br`) como API de exemplo em todos os sub-projetos.

---

## 📋 Sumário

- [Sobre o Projeto](#sobre-o-projeto)
- [API de Exemplo — ViaCEP](#api-de-exemplo--viacep)
- [Comparativo das Ferramentas](#comparativo-das-ferramentas)
- [Estrutura do Repositório](#estrutura-do-repositório)
- [Sub-projetos](#sub-projetos)
  - [Mockoon](#-mockoon)
  - [WireMock](#-wiremock)
  - [JSON Server](#-json-server)
- [Microserviços](#microserviços)
  - [endereço-api](#-endereço-api)
- [Boas Práticas](#boas-práticas)
- [Pré-requisitos](#pré-requisitos)
- [Contribuindo](#contribuindo)
- [Licença](#licença)

---

## Sobre o Projeto

Mocks de API são fundamentais em ambientes de desenvolvimento e testes de software.  
Eles permitem:

- ✅ Desenvolver e testar sem dependência de serviços externos
- ✅ Simular respostas de erro e casos de borda
- ✅ Aumentar a velocidade dos pipelines de CI/CD
- ✅ Reduzir custos com chamadas a APIs de terceiros
- ✅ Trabalhar em modo *offline*

Este repositório demonstra três abordagens populares para criação de mocks:

| # | Ferramenta | Stack | Estilo |
|---|-----------|-------|--------|
| 1 | **Mockoon** | Node.js / CLI / GUI | Ambiente visual + arquivo JSON |
| 2 | **WireMock** | Java / JVM | Programático (testes unitários/integração) |
| 3 | **JSON Server** | Node.js | Arquivo JSON → REST API |

---

## API de Exemplo — ViaCEP

Todos os sub-projetos simulam a API **ViaCEP**, que retorna dados de endereço a partir de um CEP brasileiro.

### Endpoint

```
GET https://viacep.com.br/ws/{cep}/json/
```

### Exemplo de Resposta (CEP: `01001-000`)

```json
{
  "cep": "01001-000",
  "logradouro": "Praça da Sé",
  "complemento": "lado ímpar",
  "bairro": "Sé",
  "localidade": "São Paulo",
  "uf": "SP",
  "ibge": "3550308",
  "gia": "1004",
  "ddd": "11",
  "siafi": "7107"
}
```

### Casos Cobertos pelos Mocks

| Cenário | CEP | HTTP Status |
|---------|-----|-------------|
| Endereço encontrado (São Paulo) | `01001-000` | `200 OK` |
| Endereço encontrado (Rio de Janeiro) | `20040-020` | `200 OK` |
| CEP inválido / não encontrado | `00000-000` | `200 OK` + `{"erro": true}` |
| Serviço indisponível | qualquer | `503 Service Unavailable` |

---

## Comparativo das Ferramentas

| Critério | Mockoon | WireMock | JSON Server |
|----------|---------|----------|-------------|
| **Setup** | Instalar CLI/GUI | Dependência Maven/Gradle | `npm install` |
| **Curva de aprendizado** | Baixa | Média | Muito baixa |
| **Persistência** | Arquivo JSON | Código Java ou arquivo JSON | Arquivo `db.json` |
| **Integração em testes** | Via CLI/Docker | Nativa (JUnit) | Via npm script |
| **Suporte a HTTPS** | ✅ | ✅ | ⚠️ (manual) |
| **Delay / Latência simulada** | ✅ | ✅ | ⚠️ (manual) |
| **Ideal para** | Protótipos e front-end | Back-end Java / integração | Protótipos rápidos |

---

## Estrutura do Repositório

```
ds-mocks/
├── .gitignore
├── README.md                  ← você está aqui
│
├── mockoon/                   ← Mock com Mockoon CLI
│   ├── README.md
│   ├── package.json
│   └── environments/
│       └── viacep-mock.json
│
├── wiremock/                  ← Mock com WireMock (Java/Maven)
│   ├── README.md
│   ├── pom.xml
│   └── src/
│       ├── main/java/br/com/dsmocks/wiremock/
│       │   ├── ViaCepClient.java
│       │   └── model/
│       │       └── ViaCepResponse.java
│       └── test/java/br/com/dsmocks/wiremock/
│           └── ViaCepClientTest.java
│
├── json-server/               ← Mock com JSON Server (Node.js)
│   ├── README.md
│   ├── package.json
│   ├── server.js
│   ├── db.json
│   └── routes.json
│
└── apis/                      ← Microserviços reais
    └── endereco-api/          ← Proxy para a API ViaCEP (Node.js/Express)
        ├── README.md
        ├── package.json
        ├── .env.example
        ├── Dockerfile
        ├── docker-compose.yml
        └── src/
            ├── app.js
            ├── index.js
            └── routes/
                └── cep.js
```

---

## Sub-projetos

### 🟠 Mockoon

> Ferramenta visual (GUI + CLI) para criação de mocks de API, sem necessidade de codificação.

📂 Diretório: [`mockoon/`](./mockoon/README.md)

**Características:**
- Interface gráfica intuitiva
- CLI para uso em CI/CD
- Suporte a templates, variáveis de ambiente e regras de resposta
- Pode ser executado via Docker

**Quick Start:**
```bash
cd mockoon
npm install
npm start           # inicia o mock na porta 3001
```

---

### 🔵 WireMock

> Biblioteca Java para stubbing e mocking de serviços HTTP, amplamente usada em testes de integração.

📂 Diretório: [`wiremock/`](./wiremock/README.md)

**Características:**
- Integração nativa com JUnit 4 e JUnit 5
- Suporte a verificação de requisições
- Pode ser usado como servidor standalone
- Suporte a HTTPS e proxying

**Quick Start:**
```bash
cd wiremock
mvn test
```

---

### 🟢 JSON Server

> Cria uma REST API falsa em menos de 30 segundos a partir de um arquivo JSON.

📂 Diretório: [`json-server/`](./json-server/README.md)

**Características:**
- Zero configuração para casos simples
- Suporte a rotas customizadas
- Middleware Express para lógica adicional
- Ideal para front-end e prototipagem

**Quick Start:**
```bash
cd json-server
npm install
npm start           # inicia o mock na porta 3002
```

---

## Microserviços

### 🏠 endereço-api

> Microserviço Node.js/Express que centraliza consultas à API pública **ViaCEP**.

📂 Diretório: [`apis/endereco-api/`](./apis/endereco-api/README.md)

**Características:**
- Proxy inteligente para a API ViaCEP
- Validação de CEP (formato e existência)
- Respostas HTTP semânticas (200 / 400 / 404 / 503)
- Dockerizado com multi-stage build e health check
- Testes com Jest + Supertest

**Quick Start:**
```bash
cd apis/endereco-api
npm install
npm start           # inicia o serviço na porta 3003
```

**Ou via Docker Compose:**
```bash
cd apis/endereco-api
docker compose up --build
```

---

## Boas Práticas

### 🔒 Segurança
- Nunca exponha mocks com dados reais de produção
- Use `.env` para configurações sensíveis e adicione ao `.gitignore`
- Limite o acesso aos servidores de mock a ambientes de desenvolvimento/teste

### 📁 Organização
- Nomeie os arquivos de mock de forma descritiva (`viacep-mock.json`, não `mock1.json`)
- Agrupe mocks por serviço/domínio
- Versione os arquivos de mock junto com o código

### 🧪 Qualidade de Testes
- Cubra os cenários de sucesso **e** de erro
- Simule latência para testar timeouts e resiliência
- Use mocks nos testes unitários e de integração, não em produção
- Mantenha os dados de mock próximos à realidade (estrutura e tipos)

### 🔄 CI/CD
- Execute os mocks como serviço dentro do pipeline (Docker ou CLI)
- Valide as configurações dos mocks como parte do build

---

## Pré-requisitos

| Ferramenta | Versão Mínima | Download |
|-----------|---------------|----------|
| Java (JDK) | 17+ | [adoptium.net](https://adoptium.net) |
| Maven | 3.8+ | [maven.apache.org](https://maven.apache.org) |
| Node.js | 20+ | [nodejs.org](https://nodejs.org) |
| npm | 10+ | incluso no Node.js |
| Docker | 24+ | [docker.com](https://www.docker.com) |
| Docker Compose | v2+ | incluso no Docker Desktop |

---

## Contribuindo

1. Faça um *fork* do projeto
2. Crie uma *branch* para sua feature: `git checkout -b feature/nova-ferramenta`
3. Commit suas mudanças: `git commit -m 'feat: adiciona mock com MockServer'`
4. Push para a *branch*: `git push origin feature/nova-ferramenta`
5. Abra um *Pull Request*

### Convenção de Commits

Este projeto segue o padrão [Conventional Commits](https://www.conventionalcommits.org/):

```
feat: nova funcionalidade
fix: correção de bug
docs: atualização de documentação
test: adição/alteração de testes
chore: tarefas de manutenção
```

---

## Licença

Distribuído sob a licença MIT. Veja [`LICENSE`](./LICENSE) para mais informações.

---

<div align="center">
  Feito com ❤️ para a comunidade de qualidade de software
</div>