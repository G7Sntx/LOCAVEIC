import { useState } from 'react'
import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { PERFIS } from '../services/formato'

const GESTAO = ['GESTOR', 'ADMINISTRADOR']

// Menu lateral: cada item declara os perfis que o enxergam (Quadro 1 do relatório)
const MENU = [
  { para: '/painel', rotulo: 'Painel', perfis: GESTAO },
  { para: '/clientes', rotulo: 'Clientes e condutores' },
  { para: '/orcamentos', rotulo: 'Orçamentos' },
  { para: '/contratos', rotulo: 'Contratos' },
  { para: '/avarias', rotulo: 'Avarias pendentes', perfis: GESTAO },
  { para: '/financeiro', rotulo: 'Financeiro' },
  { para: '/veiculos', rotulo: 'Veículos' },
  { para: '/tarifas', rotulo: 'Tarifas', perfis: GESTAO },
  { para: '/parametros', rotulo: 'Parâmetros de elegibilidade', perfis: GESTAO },
  { para: '/filiais', rotulo: 'Filiais', perfis: ['ADMINISTRADOR'] },
  { para: '/usuarios', rotulo: 'Usuários e perfis', perfis: ['ADMINISTRADOR'] },
]

export default function Layout() {
  const { usuario, sair, temPerfil } = useAuth()
  const navegar = useNavigate()
  const [menuAberto, setMenuAberto] = useState(false)

  const itens = MENU.filter((item) => !item.perfis || temPerfil(...item.perfis))

  function encerrar() {
    sair()
    navegar('/login')
  }

  return (
    <div className="min-h-screen">
      <header className="fixed inset-x-0 top-0 z-30 flex h-14 items-center justify-between bg-white px-4 shadow-sm ring-1 ring-slate-200">
        <div className="flex items-center gap-3">
          <button
            type="button"
            className="rounded-lg p-2 text-marinho hover:bg-slate-100 lg:hidden"
            onClick={() => setMenuAberto((aberto) => !aberto)}
            aria-label="Abrir menu"
          >
            ☰
          </button>
          <span className="text-xl font-bold text-primaria">LocaVeic</span>
        </div>
        <div className="flex items-center gap-3 text-sm">
          <div className="hidden text-right sm:block">
            <p className="font-semibold leading-tight">{usuario.nome}</p>
            <p className="text-xs text-slate-500">{PERFIS[usuario.perfil]}</p>
          </div>
          <button type="button" className="btn btn-secundario" onClick={encerrar}>
            Sair
          </button>
        </div>
      </header>

      <aside
        className={`fixed bottom-0 left-0 top-14 z-20 w-60 overflow-y-auto bg-marinho-claro p-3 transition-transform lg:translate-x-0 ${
          menuAberto ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        <nav className="space-y-1">
          {itens.map((item) => (
            <NavLink
              key={item.para}
              to={item.para}
              onClick={() => setMenuAberto(false)}
              className={({ isActive }) =>
                `block rounded-lg px-3 py-2 text-sm font-medium transition ${
                  isActive ? 'bg-primaria text-white' : 'text-slate-300 hover:bg-white/10'
                }`
              }
            >
              {item.rotulo}
            </NavLink>
          ))}
        </nav>
      </aside>

      <main className="px-4 pb-10 pt-20 lg:ml-60 lg:px-8">
        <Outlet />
      </main>
    </div>
  )
}
