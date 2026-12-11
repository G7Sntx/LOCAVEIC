import { Navigate, Route, Routes } from 'react-router-dom'
import Layout from './components/Layout'
import RotaProtegida from './components/RotaProtegida'
import { useAuth } from './context/AuthContext'
import Avarias from './pages/Avarias'
import Clientes from './pages/Clientes'
import ContratoDetalhe from './pages/ContratoDetalhe'
import ContratoNovo from './pages/ContratoNovo'
import Contratos from './pages/Contratos'
import Filiais from './pages/Filiais'
import Financeiro from './pages/Financeiro'
import Login from './pages/Login'
import OrcamentoDetalhe from './pages/OrcamentoDetalhe'
import OrcamentoNovo from './pages/OrcamentoNovo'
import Orcamentos from './pages/Orcamentos'
import Painel from './pages/Painel'
import Parametros from './pages/Parametros'
import Tarifas from './pages/Tarifas'
import Usuarios from './pages/Usuarios'
import Veiculos from './pages/Veiculos'
import VistoriaForm from './pages/VistoriaForm'

const GESTAO = ['GESTOR', 'ADMINISTRADOR']

function Inicio() {
  const { temPerfil } = useAuth()
  return <Navigate to={temPerfil(...GESTAO) ? '/painel' : '/orcamentos'} replace />
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />

      <Route element={<RotaProtegida />}>
        <Route element={<Layout />}>
          <Route index element={<Inicio />} />
          <Route path="clientes" element={<Clientes />} />
          <Route path="orcamentos" element={<Orcamentos />} />
          <Route path="orcamentos/novo" element={<OrcamentoNovo />} />
          <Route path="orcamentos/:id" element={<OrcamentoDetalhe />} />
          <Route path="contratos" element={<Contratos />} />
          <Route path="contratos/novo" element={<ContratoNovo />} />
          <Route path="contratos/:id" element={<ContratoDetalhe />} />
          <Route path="vistorias/nova" element={<VistoriaForm />} />
          <Route path="financeiro" element={<Financeiro />} />
          <Route path="veiculos" element={<Veiculos />} />

          <Route element={<RotaProtegida perfis={GESTAO} />}>
            <Route path="painel" element={<Painel />} />
            <Route path="avarias" element={<Avarias />} />
            <Route path="tarifas" element={<Tarifas />} />
            <Route path="parametros" element={<Parametros />} />
          </Route>

          <Route element={<RotaProtegida perfis={['ADMINISTRADOR']} />}>
            <Route path="filiais" element={<Filiais />} />
            <Route path="usuarios" element={<Usuarios />} />
          </Route>
        </Route>
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
