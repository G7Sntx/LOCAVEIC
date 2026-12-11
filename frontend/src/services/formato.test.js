import assert from 'node:assert/strict'
import { test } from 'node:test'
import { data, moeda, qs, situacao } from './formato.js'

test('moeda formata em reais', () => {
  assert.match(moeda(120), /R\$\s?120,00/)
  assert.match(moeda('1234.5'), /R\$\s?1\.234,50/)
  assert.match(moeda(null), /R\$\s?0,00/)
})

test('data de calendário não sofre deslocamento de fuso', () => {
  assert.equal(data('2026-12-08'), '08/12/2026')
  assert.equal(data(null), '-')
})

test('qs ignora valores vazios e codifica os demais', () => {
  assert.equal(qs({ a: 1, b: '', c: null, d: undefined }), '?a=1')
  assert.equal(qs({ busca: 'maria souza' }), '?busca=maria%20souza')
  assert.equal(qs({}), '')
})

test('situacao devolve rótulo legível e cor semântica', () => {
  assert.equal(situacao('EM_MANUTENCAO').rotulo, 'Em manutenção')
  assert.match(situacao('REPROVADO').classes, /red/)
  assert.match(situacao('CONFIRMADO').classes, /green/)
  assert.equal(situacao('DESCONHECIDO').rotulo, 'DESCONHECIDO')
})
