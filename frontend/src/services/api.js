// Cliente HTTP da API. Envia o token de sessão e traduz erros em mensagens legíveis.

const BASE = '/api'
const CHAVE = 'locaveic_auth'

export class ApiError extends Error {
  constructor(mensagem, status) {
    super(mensagem)
    this.name = 'ApiError'
    this.status = status
  }
}

export function getAuth() {
  try {
    return JSON.parse(localStorage.getItem(CHAVE))
  } catch {
    return null
  }
}

export function salvarAuth(auth) {
  localStorage.setItem(CHAVE, JSON.stringify(auth))
}

export function limparAuth() {
  localStorage.removeItem(CHAVE)
}

async function resposta(metodo, caminho, corpo) {
  const headers = {}
  const auth = getAuth()
  if (auth?.token) headers.Authorization = `Bearer ${auth.token}`

  let body
  if (typeof FormData !== 'undefined' && corpo instanceof FormData) {
    body = corpo
  } else if (corpo !== undefined) {
    headers['Content-Type'] = 'application/json'
    body = JSON.stringify(corpo)
  }

  let resp
  try {
    resp = await fetch(`${BASE}${caminho}`, { method: metodo, headers, body })
  } catch {
    throw new ApiError('Não foi possível conectar ao servidor. Verifique sua conexão e tente novamente.', 0)
  }

  if (resp.status === 401 && !caminho.startsWith('/auth/login')) {
    limparAuth()
    if (typeof window !== 'undefined') window.dispatchEvent(new Event('locaveic:sessao-expirada'))
  }
  if (!resp.ok) {
    let mensagem = 'Não foi possível concluir a operação.'
    try {
      const erro = await resp.json()
      if (erro?.mensagem) mensagem = erro.mensagem
    } catch {
      /* corpo sem JSON: mantém a mensagem padrão */
    }
    throw new ApiError(mensagem, resp.status)
  }
  return resp
}

async function json(metodo, caminho, corpo) {
  const resp = await resposta(metodo, caminho, corpo)
  return resp.status === 204 ? null : resp.json()
}

export const api = {
  get: (caminho) => json('GET', caminho),
  post: (caminho, corpo) => json('POST', caminho, corpo ?? {}),
  put: (caminho, corpo) => json('PUT', caminho, corpo),
  patch: (caminho, corpo) => json('PATCH', caminho, corpo),
  /** Envia um arquivo (multipart) e devolve { url }. */
  upload: (arquivo) => {
    const form = new FormData()
    form.append('arquivo', arquivo)
    return json('POST', '/arquivos', form)
  },
  /** Baixa um recurso autenticado (foto) e devolve uma URL local para <img>. */
  async blobUrl(url) {
    const resp = await resposta('GET', url.replace(/^\/api/, ''))
    return URL.createObjectURL(await resp.blob())
  },
}
