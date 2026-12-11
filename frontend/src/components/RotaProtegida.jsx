import { Navigate, Outlet } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import Alerta from './Alerta'

/** Exige sessão e, opcionalmente, um dos perfis informados. */
export default function RotaProtegida({ perfis = [] }) {
  const { autenticado, temPerfil } = useAuth()
  if (!autenticado) return <Navigate to="/login" replace />
  if (perfis.length > 0 && !temPerfil(...perfis)) {
    return <Alerta>Seu perfil não tem permissão para acessar esta tela.</Alerta>
  }
  return <Outlet />
}
