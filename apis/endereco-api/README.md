# 🏠 endereço-api

> Microserviço Node.js/Express que centraliza consultas à API pública **ViaCEP**,  
> retornando dados de endereço a partir de um CEP brasileiro.

---

## Estrutura

```
endereco-api/
├── .env.example          ← variáveis de ambiente necessárias
├── Dockerfile            ← imagem Docker do serviço
├── docker-compose.yml    ← execução local via Docker Compose
├── package.json
└── src/
    ├── app.js            ← configuração do Express
    ├── index.js          ← ponto de entrada (servidor)
    └── routes/
        ├── cep.js        ← rota GET /cep/:cep
        └── __tests__/
            └── cep.test.js
```

---

## Variáveis de Ambiente

| Variável         | Padrão                       | Descrição                                      |
|------------------|------------------------------|------------------------------------------------|
| `PORT`           | `3003`                       | Porta em que o serviço escuta                  |
| `VIACEP_BASE_URL`| `https://viacep.com.br`      | URL base da API ViaCEP (útil para testes/mock) |

Copie o arquivo de exemplo e ajuste conforme necessário:

```bash
cp .env.example .env
```

---

## Pré-requisitos

- Node.js 20+
- npm 10+
- Docker e Docker Compose (para execução containerizada)

---

## Instalação e Execução Local

```bash
# A partir do diretório endereco-api/
npm install

# Executar com hot-reload (Node.js 20+)
npm run dev

# Ou em modo produção
npm start
```

O serviço estará disponível em **http://localhost:3003**.

---

## Execução via Docker Compose

```bash
# A partir do diretório endereco-api/
docker compose up --build
```

Para parar:

```bash
docker compose down
```

---

## Endpoints

### `GET /health`

Verificação de saúde do serviço.

**Resposta (200 OK):**
```json
{ "status": "ok" }
```

---

### `GET /cep/:cep`

Consulta o endereço associado a um CEP. Aceita CEP com ou sem hífen.

| Parâmetro | Tipo   | Exemplo      | Descrição                      |
|-----------|--------|--------------|--------------------------------|
| `cep`     | string | `01001-000`  | CEP com ou sem hífen (8 dígitos)|

**Resposta de sucesso (200 OK):**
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

**Respostas de erro:**

| HTTP | Situação                              |
|------|---------------------------------------|
| `400`| CEP com formato inválido (≠ 8 dígitos)|
| `404`| CEP válido, mas não encontrado        |
| `503`| API ViaCEP indisponível               |

---

## Exemplos de Requisição

```bash
# CEP válido — São Paulo
curl http://localhost:3003/cep/01001-000

# CEP válido sem hífen — Rio de Janeiro
curl http://localhost:3003/cep/20040020

# CEP não encontrado
curl http://localhost:3003/cep/00000-000

# CEP com formato inválido
curl http://localhost:3003/cep/1234

# Health check
curl http://localhost:3003/health
```

---

## Testes

```bash
npm test
```

Os testes utilizam **Jest** + **Supertest** e fazem mock do `fetch` global para isolar  
o serviço da API ViaCEP real.

---

## Referências

- [ViaCEP API](https://viacep.com.br)
- [Express.js](https://expressjs.com)
- [Jest](https://jestjs.io)
