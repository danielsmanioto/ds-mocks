'use strict';

/**
 * Servidor customizado que simula a API ViaCEP usando JSON Server.
 *
 * Rotas disponíveis:
 *   GET /ws/:cep/json/     → retorna o endereço ou {"erro": true}
 *   GET /ws/status/503     → simula indisponibilidade do serviço
 */

const jsonServer = require('json-server');
const path = require('path');

const PORT = process.env.PORT || 3002;

const server = jsonServer.create();
const router = jsonServer.router(path.join(__dirname, 'db.json'));
const middlewares = jsonServer.defaults({ logger: true });

const ENDERECOS = {
  '01001-000': {
    cep: '01001-000',
    logradouro: 'Praça da Sé',
    complemento: 'lado ímpar',
    bairro: 'Sé',
    localidade: 'São Paulo',
    uf: 'SP',
    ibge: '3550308',
    gia: '1004',
    ddd: '11',
    siafi: '7107',
  },
  '20040-020': {
    cep: '20040-020',
    logradouro: 'Avenida Rio Branco',
    complemento: '',
    bairro: 'Centro',
    localidade: 'Rio de Janeiro',
    uf: 'RJ',
    ibge: '3304557',
    gia: '',
    ddd: '21',
    siafi: '6001',
  },
};

server.use(middlewares);

/** Rota especial: simula erro 503 (serviço indisponível). */
server.get('/ws/status/503', (_req, res) => {
  res.status(503).json({ message: 'Service temporarily unavailable' });
});

/**
 * Rota principal: /ws/:cep/json/
 * Normaliza o CEP, busca no mapa de endereços e retorna o resultado ou {"erro": true}.
 */
server.get('/ws/:cep/json/', (req, res) => {
  const rawCep = req.params.cep;
  const normalizedCep = normalizeCep(rawCep);

  const endereco = ENDERECOS[normalizedCep];

  if (endereco) {
    return res.status(200).json(endereco);
  }

  return res.status(200).json({ erro: true });
});

server.use(router);

server.listen(PORT, () => {
  console.log(`JSON Server rodando na porta ${PORT}`);
  console.log('Rotas disponíveis:');
  console.log(`  GET http://localhost:${PORT}/ws/01001-000/json/  → São Paulo`);
  console.log(`  GET http://localhost:${PORT}/ws/20040-020/json/  → Rio de Janeiro`);
  console.log(`  GET http://localhost:${PORT}/ws/00000-000/json/  → erro: true`);
  console.log(`  GET http://localhost:${PORT}/ws/status/503       → 503`);
});

/**
 * Normaliza um CEP para o formato NNNNN-NNN.
 * Aceita CEP com ou sem hífen (ex.: "01001000" → "01001-000").
 *
 * @param {string} cep
 * @returns {string}
 */
function normalizeCep(cep) {
  const digits = cep.replace(/\D/g, '');
  if (digits.length === 8) {
    return `${digits.slice(0, 5)}-${digits.slice(5)}`;
  }
  return cep;
}
