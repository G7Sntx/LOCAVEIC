import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import Alerta from '../components/Alerta'
import Badge from '../components/Badge'
import Carregando from '../components/Carregando'
import PaginaTitulo from '../components/PaginaTitulo'
import { useCarregar } from '../hooks/useCarregar'
import { api } from '../services/api'
import { data, moeda, qs } from '../services/formato'

export default function Contratos() {
  const navegar = useNavigate()
  const [status, setStatus] = useState('')
  const { dados, carregando, erro } = useCarregar(() => api.get(`/contratos${qs({ status })}`), [status])

  return (
    <>
      <PaginaTitulo titulo="Contratos" subtitulo="Gerados a partir de orçamentos aprovados" />
      <div className="cartao">
        <div className="mb-4 max-w-xs">
          <label className="rotulo">Situação</label>
          <select className="campo" value={status} onChange={(e) => setStatus(e.target.value)}>
            <option value="">Todas</option>
            <option value="ATIVO">Ativo</option>
            <option value="FINALIZADO">Finalizado</option>
            <option value="CANCELADO">Cancelado</option>
          </select>
        </div>
        <Alerta>{erro}</Alerta>
        {carregando && !dados ? <Carregando /> : (
          <div className="overflow-x-auto">
            <table className="tabela">
              <thead><tr><th>Nº</th><th>Cliente</th><th>Veículo</th><th>Período</th><th>Retirada</th><th>Valor</th><th>Situação</th></tr></thead>
              <tbody>
                {(dados ?? []).map((c) => (
                  <tr key={c.id} className="cursor-pointer" onClick={() => navegar(`/contratos/${c.id}`)}>
                    <td className="font-medium text-primaria">#{c.id}</td>
                    <td>{c.cliente_nome}<span className="block text-xs text-slate-500">{c.condutor_nome}</span></td>
                    <td>{c.veiculo_placa}<span className="block text-xs text-slate-500">{c.veiculo_modelo}</span></td>
                    <td>{data(c.periodo_inicio)} a {data(c.periodo_fim)}</td>
                    <td>{c.filial_retirada_nome}</td>
                    <td>{moeda(c.valor_total)}</td>
                    <td><Badge valor={c.status} /></td>
                  </tr>
                ))}
                {dados?.length === 0 && <tr><td colSpan="7" className="py-6 text-center text-slate-400">Nenhum contrato encontrado.</td></tr>}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </>
  )
}
