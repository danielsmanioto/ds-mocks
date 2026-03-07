'use strict';

/**
 * Configuração e instância principal do aplicativo Express.
 *
 * Responsabilidades:
 *   - Registrar middlewares globais (JSON, CORS simples)
 *   - Montar as rotas de CEP
 *   - Expor o app para uso pelo servidor e pelos testes
 */

const express = require('express');
const cepRoutes = require('./routes/cep');

const app = express();

app.use(express.json());

app.get('/health', (_req, res) => {
  res.status(200).json({ status: 'ok' });
});

app.use('/cep', cepRoutes);

module.exports = app;
