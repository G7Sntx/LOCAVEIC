import assert from 'node:assert/strict'
import { beforeEach, test } from 'node:test'

// localStorage mínimo para o ambiente de teste (Node)
const memoria = new Map()
globalThis.localStorage = {
  getItem: (k) => (memoria.has(k) ? memoria.get(k) : null),
  setItem: (k, v) => memoria.set(k, String(v)),
  removeItem: (k) => memoria.delete(k),
}

const { ApiError, api, salvarAuth, getAuth } = await import('./api.js')

function resposta(status, corpo) {
  return {
    ok: status >= 200 && status < 300,
    status,
    json: async () => corpo,
    blob: async () => new Blob(['x']),
  }
}

beforeEach(() => memoria.clear())

test('envia o token de sessão no cabeçalho Authorization', async () => {
  salvarAuth({ token: 'abc', usuario: { id: 1 } })
  let chamada
  globalThis.fetch = async (url, opcoes) => {
    chamada = { url, opcoes }
    return resposta(200, { ok: true })
  }
  await api.get('/clientes')
  assert.equal(chamada.url, '/api/clientes')
  assert.equal(chamada.opcoes.headers.Authorization, 'Bearer abc')
})

test('post envia JSON', async () => {
  let chamada
  globalThis.fetch = async (url, opcoes) => {
    chamada = opcoes
    return resposta(201, { id: 7 })
  }
  const criado = await api.post('/orcamentos', { condutor_id: 1 })
  assert.equal(criado.id, 7)
  assert.equal(chamada.method, 'POST')
  assert.equal(chamada.headers['Content-Type'], 'application/json')
  assert.equal(chamada.body, JSON.stringify({ condutor_id: 1 }))
})

test('erro da API vira ApiError com a mensagem legível do servidor', async () => {
  globalThis.fetch = async () => resposta(400, { mensagem: 'O período final não pode ser anterior ao inicial.' })
  await assert.rejects(
    () => api.post('/orcamentos', {}),
    (erro) => erro instanceof ApiError && erro.status === 400 && /período final/.test(erro.message),
  )
})

test('401 fora do login limpa a sessão', async () => {
  salvarAuth({ token: 'expirado', usuario: { id: 1 } })
  globalThis.fetch = async () => resposta(401, { mensagem: 'Sessão inválida ou expirada. Entre novamente.' })
  await assert.rejects(() => api.get('/contratos'))
  assert.equal(getAuth(), null)
})

test('401 no próprio login não derruba nada e mostra a mensagem', async () => {
  globalThis.fetch = async () => resposta(401, { mensagem: 'Login ou senha inválidos.' })
  await assert.rejects(() => api.post('/auth/login', { login: 'x', senha: 'y' }), /Login ou senha inválidos/)
})

test('falha de rede gera mensagem amigável', async () => {
  globalThis.fetch = async () => {
    throw new TypeError('fetch failed')
  }
  await assert.rejects(() => api.get('/clientes'), /Não foi possível conectar ao servidor/)
})
