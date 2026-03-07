'use strict';

const request = require('supertest');
const app = require('../../app');

const VALID_ADDRESS = {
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
};

describe('GET /cep/:cep', () => {
  afterEach(() => {
    jest.restoreAllMocks();
  });

  it('retorna 200 com endereço quando CEP é válido', async () => {
    global.fetch = jest.fn().mockResolvedValue({
      ok: true,
      json: async () => VALID_ADDRESS,
    });

    const res = await request(app).get('/cep/01001-000');

    expect(res.status).toBe(200);
    expect(res.body).toMatchObject({
      cep: '01001-000',
      localidade: 'São Paulo',
      uf: 'SP',
    });
    expect(fetch).toHaveBeenCalledWith(
      expect.stringContaining('/ws/01001000/json/')
    );
  });

  it('aceita CEP sem hífen', async () => {
    global.fetch = jest.fn().mockResolvedValue({
      ok: true,
      json: async () => VALID_ADDRESS,
    });

    const res = await request(app).get('/cep/01001000');

    expect(res.status).toBe(200);
    expect(res.body.cep).toBe('01001-000');
  });

  it('retorna 404 quando a ViaCEP informa erro: true', async () => {
    global.fetch = jest.fn().mockResolvedValue({
      ok: true,
      json: async () => ({ erro: true }),
    });

    const res = await request(app).get('/cep/00000000');

    expect(res.status).toBe(404);
    expect(res.body).toHaveProperty('error');
  });

  it('retorna 400 para CEP com menos de 8 dígitos', async () => {
    const res = await request(app).get('/cep/1234');

    expect(res.status).toBe(400);
    expect(res.body).toHaveProperty('error');
  });

  it('retorna 400 para CEP com caracteres não numéricos', async () => {
    const res = await request(app).get('/cep/abcdefgh');

    expect(res.status).toBe(400);
    expect(res.body).toHaveProperty('error');
  });

  it('retorna 503 quando a ViaCEP está indisponível', async () => {
    global.fetch = jest
      .fn()
      .mockRejectedValue(new Error('Network error'));

    const res = await request(app).get('/cep/01001000');

    expect(res.status).toBe(503);
    expect(res.body).toHaveProperty('error');
  });

  it('repassa o status de erro HTTP da ViaCEP', async () => {
    global.fetch = jest.fn().mockResolvedValue({
      ok: false,
      status: 503,
    });

    const res = await request(app).get('/cep/01001000');

    expect(res.status).toBe(503);
    expect(res.body).toHaveProperty('error');
  });
});

describe('GET /health', () => {
  it('retorna 200 com status ok', async () => {
    const res = await request(app).get('/health');

    expect(res.status).toBe(200);
    expect(res.body).toEqual({ status: 'ok' });
  });
});
