'use strict';

/**
 * Rotas de consulta de CEP via ViaCEP.
 *
 * GET /cep/:cep
 *   Recebe um CEP (com ou sem hífen) e devolve o endereço retornado pela ViaCEP.
 *   Em caso de CEP inválido a ViaCEP retorna {"erro": true} com HTTP 200;
 *   esse payload é repassado ao cliente com HTTP 404.
 */

const { Router } = require('express');

const router = Router();

const VIACEP_BASE_URL =
  process.env.VIACEP_BASE_URL || 'https://viacep.com.br';

/**
 * Normaliza um CEP para o formato NNNNNNNN (somente dígitos).
 * A ViaCEP aceita CEPs com ou sem hífen; usamos sempre sem hífen.
 *
 * @param {string} cep
 * @returns {string}
 */
function normalizeCep(cep) {
  return cep.replace(/\D/g, '');
}

/**
 * Valida se o CEP possui exatamente 8 dígitos.
 *
 * @param {string} digits
 * @returns {boolean}
 */
function isValidCep(digits) {
  return /^\d{8}$/.test(digits);
}

router.get('/:cep', async (req, res) => {
  const rawCep = req.params.cep;
  const digits = normalizeCep(rawCep);

  if (!isValidCep(digits)) {
    return res
      .status(400)
      .json({ error: 'CEP inválido. Informe 8 dígitos numéricos.' });
  }

  const url = `${VIACEP_BASE_URL}/ws/${digits}/json/`;

  let response;
  try {
    response = await fetch(url);
  } catch (err) {
    console.error('Erro ao conectar com a ViaCEP:', err.message);
    return res
      .status(503)
      .json({ error: 'Serviço ViaCEP indisponível. Tente novamente.' });
  }

  if (!response.ok) {
    return res
      .status(response.status)
      .json({ error: `ViaCEP retornou status ${response.status}.` });
  }

  const data = await response.json();

  if (data.erro) {
    return res.status(404).json({ error: 'CEP não encontrado.' });
  }

  return res.status(200).json(data);
});

module.exports = router;
