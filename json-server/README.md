# 🟢 JSON Server — Mock da API ViaCEP

> Sub-projeto utilizando **JSON Server** com Express para simular a API ViaCEP localmente.

---

## O que é o JSON Server?

[JSON Server](https://github.com/typicode/json-server) é uma biblioteca Node.js que cria  
uma REST API totalmente funcional a partir de um arquivo JSON simples, sem necessidade de  
nenhuma configuração adicional para casos básicos.

---

## Estrutura

```
json-server/
├── README.md
├── package.json          ← dependências e scripts
├── server.js             ← servidor customizado com roteamento para a ViaCEP
├── db.json               ← dados de endereços mockados
└── routes.json           ← mapeamento de rotas customizadas
```

---

## Pré-requisitos

- Node.js 18+
- npm 9+

---

## Instalação

```bash
# A partir do diretório json-server/
npm install
```

---

## Executando o Mock

```bash
npm start
```

O servidor será iniciado na **porta 3002**.

---

## Rotas Disponíveis

| Método | Rota | Descrição | Status |
|--------|------|-----------|--------|
| `GET` | `/ws/01001-000/json/` | Endereço de São Paulo | `200 OK` |
| `GET` | `/ws/20040-020/json/` | Endereço do Rio de Janeiro | `200 OK` |
| `GET` | `/ws/00000-000/json/` | CEP inválido | `200 OK` + `{"erro": true}` |
| `GET` | `/ws/status/503` | Simula indisponibilidade | `503` |
| `GET` | `/ws/:cep/json/` | Qualquer outro CEP | `200 OK` + `{"erro": true}` |

---

## Exemplos de Requisição

```bash
# CEP válido — São Paulo
curl http://localhost:3002/ws/01001-000/json/

# CEP válido — Rio de Janeiro
curl http://localhost:3002/ws/20040-020/json/

# CEP inválido
curl http://localhost:3002/ws/00000-000/json/

# Simular 503
curl http://localhost:3002/ws/status/503
```

---

## Resposta Esperada

### CEP Válido (`200 OK`)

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

### CEP Inválido (`200 OK` com `erro: true`)

```json
{
  "erro": true
}
```

---

## Referências

- [Documentação JSON Server](https://github.com/typicode/json-server)
- [ViaCEP API](https://viacep.com.br)
