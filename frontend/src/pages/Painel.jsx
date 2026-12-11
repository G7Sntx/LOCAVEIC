import { useState } from 'react'
import Alerta from '../components/Alerta'
import Campo from '../components/Campo'
import Carregando from '../components/Carregando'
import PaginaTitulo from '../components/PaginaTitulo'
import { useCarregar } from '../hooks/useCarregar'
import { api } from '../services/api'
import { moeda, qs } from '../services/formato'

function Indicador({ titulo, valor, destaque = '' }) {
  return (
    <div className="cartao">
      <p className="text-sm text-slate-500">{titulo}</p>
      <p className={`mt-2 text-3xl font-bold ${destaque}`}>{valor}</p>
    </div>
  )
}

export default function Painel() {
  const [filialId, setFilialId] = useState('')
  const [inicio, setInicio] = useState('')
  const [fim, setFim] = useState('')
  const filiais = useCarregar(() => api.get('/filiais'), [])
  const painel = useCarregar(() => api.get(`/painel${qs({ filial_id: filialId, inicio, fim })}`), [filialId, inicio, fim])
  const p = painel.dados

  return (
    <>
      <PaginaTitulo titulo="Painel de indicadores" subtitulo="Disponibilidade da frota, ocupação e faturamento por unidade e período" />
      <div className="cartao mb-5 grid gap-4 sm:grid-cols-3">
        <Campo rotulo="Unidade">
          <select className="campo" value={filialId} onChange={(e) => setFilialId(e.target.value)}>
            <option value="">Todas as filiais</option>
            {(filiais.dados ?? []).map((f) => (
              <option key={f.id} value={f.id}>{f.nome}</option>
            ))}
          </select>
        </Campo>
        <Campo rotulo="De" ajuda="Padrão: primeiro dia do mês">
          <input className="campo" type="date" value={inicio} onChange={(e) => setInicio(e.target.value)} />
        </Campo>
        <Campo rotulo="Até" ajuda="Padrão: hoje">
          <input className="campo" type="date" value={fim} onChange={(e) => setFim(e.target.value)} />
        </Campo>
      </div>

      <Alerta>{painel.erro}</Alerta>
      {painel.carregando && !p ? <Carregando /> : p && (
        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
          <Indicador titulo="Veículos disponíveis" valor={p.veiculos_disponiveis} destaque="text-green-600" />
          <Indicador titulo="Veículos alugados" valor={p.veiculos_alugados} destaque="text-primaria" />
          <Indicador titulo="Em manutenção" valor={p.veiculos_em_manutencao} destaque="text-orange-600" />
          <Indicador titulo="Taxa de ocupação" valor={`${Number(p.taxa_ocupacao).toLocaleString('pt-BR')}%`} />
          <div className="cartao sm:col-span-2 xl:col-span-4">
            <p className="text-sm text-slate-500">Faturamento confirmado no período</p>
            <p className="mt-2 text-3xl font-bold text-marinho">{moeda(p.faturamento)}</p>
            <p className="mt-1 text-xs text-slate-400">Considera apenas pagamentos com status Confirmado. Frota total: {p.total_veiculos} veículos.</p>
          </div>
        </div>
      )}
    </>
  )
}
