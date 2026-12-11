import { useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import Alerta from '../components/Alerta'
import Campo from '../components/Campo'
import { useAuth } from '../context/AuthContext'

export default function Login() {
  const { autenticado, entrar } = useAuth()
  const navegar = useNavigate()
  const [login, setLogin] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  if (autenticado) return <Navigate to="/" replace />

  async function enviar(evento) {
    evento.preventDefault()
    setErro('')
    setEnviando(true)
    try {
      await entrar(login, senha)
      navegar('/', { replace: true })
    } catch (e) {
      setErro(e.message)
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-marinho px-4">
      <form onSubmit={enviar} className="cartao w-full max-w-sm space-y-4">
        <div className="text-center">
          <h1 className="text-primaria">LocaVeic</h1>
          <p className="mt-1 text-sm text-slate-500">Gestão de locação de veículos</p>
        </div>
        <Alerta>{erro}</Alerta>
        <Campo rotulo="Login">
          <input className="campo" value={login} onChange={(e) => setLogin(e.target.value)} autoFocus required />
        </Campo>
        <Campo rotulo="Senha">
          <input className="campo" type="password" value={senha} onChange={(e) => setSenha(e.target.value)} required />
        </Campo>
        <button className="btn btn-primario w-full" disabled={enviando}>
          {enviando ? 'Entrando...' : 'Entrar'}
        </button>
      </form>
    </div>
  )
}
