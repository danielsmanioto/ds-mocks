# 🟠 Mockoon — Mock da API ViaCEP

> Sub-projeto utilizando **Mockoon CLI** para simular a API ViaCEP localmente.

---

## O que é o Mockoon?

[Mockoon](https://mockoon.com) é uma ferramenta de código aberto que permite criar e executar  
servidores mock de API de forma rápida, sem necessidade de codificação.  
Disponível como **aplicação desktop (GUI)** e **CLI**.

---

## Estrutura

```
mockoon/
├── README.md
├── package.json                  ← scripts de conveniência
└── environments/
    └── viacep-mock.json          ← ambiente Mockoon com rotas da ViaCEP
```

---

## Pré-requisitos

- Node.js 18+
- npm 9+

---

## Instalação

```bash
# A partir do diretório mockoon/
npm install
```

Isso instalará o `@mockoon/cli` localmente como dependência de desenvolvimento.

---

## Executando o Mock

```bash
npm start
```

O servidor será iniciado na **porta 3001**.  
Você verá a saída:

```
Server started on port 3001
```

---

## Rotas Disponíveis

| Método | Rota | Descrição | Cenário |
|--------|------|-----------|---------|
| `GET` | `/ws/01001-000/json/` | CEP válido — São Paulo | ✅ Sucesso |
| `GET` | `/ws/20040-020/json/` | CEP válido — Rio de Janeiro | ✅ Sucesso |
| `GET` | `/ws/00000-000/json/` | CEP inválido | ⚠️ Erro (`{"erro": true}`) |
| `GET` | `/ws/:cep/json/` | Qualquer outro CEP | ⚠️ Erro (`{"erro": true}`) |
| `GET` | `/ws/status/503` | Simula indisponibilidade | ❌ 503 |

---

## Exemplos de Requisição

```bash
# CEP válido — São Paulo
curl http://localhost:3001/ws/01001-000/json/

# CEP válido — Rio de Janeiro
curl http://localhost:3001/ws/20040-020/json/

# CEP inválido
curl http://localhost:3001/ws/00000-000/json/

# Simular erro 503
curl http://localhost:3001/ws/status/503
```

---

## Usando a GUI do Mockoon

1. Baixe o Mockoon Desktop em [mockoon.com/download](https://mockoon.com/download/)
2. Abra o arquivo `environments/viacep-mock.json` via **File → Open environment**
3. Clique no botão ▶️ para iniciar o servidor

---

## Usando via Docker

```bash
docker run -d \
  -p 3001:3001 \
  -v $(pwd)/environments:/data \
  mockoon/cli:latest \
  --data /data/viacep-mock.json \
  --port 3001
```

---

## Dicas de Uso com Mockoon GUI

- Use **Rules** para retornar respostas diferentes com base nos headers ou body
- Configure **Latency** para simular lentidão de rede
- Use **Templating** com Handlebars para respostas dinâmicas
- Exporte o ambiente para compartilhar com o time via Git

---

## Referências

- [Documentação Mockoon](https://mockoon.com/docs/latest/about/)
- [Mockoon CLI no npm](https://www.npmjs.com/package/@mockoon/cli)
- [ViaCEP API](https://viacep.com.br)
