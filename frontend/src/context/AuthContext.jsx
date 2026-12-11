import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { api, getAuth, limparAuth, salvarAuth } from '../services/api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [auth, setAuth] = useState(() => getAuth())

  const sair = useCallback(() => {
    limparAuth()
    setAuth(null)
  }, [])

  // O serviço de API dispara este evento quando o servidor responde 401
  useEffect(() => {
    window.addEventListener('locaveic:sessao-expirada', sair)
    return () => window.removeEventListener('locaveic:sessao-expirada', sair)
  }, [sair])

  const entrar = useCallback(async (login, senha) => {
    const dados = await api.post('/auth/login', { login, senha })
    salvarAuth(dados)
    setAuth(dados)
    return dados.usuario
  }, [])

  const valor = useMemo(() => {
    const usuario = auth?.usuario ?? null
    return {
      usuario,
      autenticado: Boolean(usuario),
      entrar,
      sair,
      /** Verdadeiro se o usuário tem um dos perfis informados (sem argumentos: qualquer perfil). */
      temPerfil: (...perfis) => Boolean(usuario) && (perfis.length === 0 || perfis.includes(usuario.perfil)),
    }
  }, [auth, entrar, sair])

  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const contexto = useContext(AuthContext)
  if (!contexto) throw new Error('useAuth deve ser usado dentro de AuthProvider')
  return contexto
}
