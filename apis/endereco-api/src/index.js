'use strict';

require('dotenv').config();

const app = require('./app');

const PORT = process.env.PORT || 3003;

app.listen(PORT, () => {
  console.log(`endereço-api rodando na porta ${PORT}`);
  console.log('Rotas disponíveis:');
  console.log(`  GET http://localhost:${PORT}/health`);
  console.log(`  GET http://localhost:${PORT}/cep/:cep`);
});
