import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import Alerta from '../components/Alerta'
import Badge from '../components/Badge'
import Carregando from '../components/Carregando'
import PaginaTitulo from '../components/PaginaTitulo'
import { useAuth } from '../context/AuthContext'
import { useCarregar } from '../hooks/useCarregar'
import { api } from '../services/api'
import { data, dataHora, moeda, qs } from '../services/formato'

const STATUS = ['PENDENTE', 'APROVADO', 'REPROVADO', 'CONVERTIDO', 'EXPIRADO']

export default function Orcamentos() {
  const { temPerfil } = useAuth()
  const navegar = useNavigate()
  const [status, setStatus] = useState('')
  const { dados, carregando, erro } = useCarregar(() => api.get(`/orcamentos${qs({ status })}`), [status])

  return (
    <>
      <PaginaTitulo titulo="Orçamentos" subtitulo="Solicitações avaliadas automaticamente; orçamentos pendentes expiram em 7 dias">
        {temPerfil('ATENDENTE') && <Link to="/orcamentos/novo" className="btn btn-primario">Novo orçamento</Link>}
      </PaginaTitulo>
      <div className="cartao">
        <div className="mb-4 max-w-xs">
          <label className="rotulo">Situação</label>
          <select className="campo" value={status} onChange={(e) => setStatus(e.target.value)}>
            <option value="">Todas</option>
            {STATUS.map((s) => <option key={s} value={s}>{s.charAt(0) + s.slice(1).toLowerCase()}</option>)}
          </select>
        </div>
        <Alerta>{erro}</Alerta>
        {carregando && !dados ? <Carregando /> : (
          <div className="overflow-x-auto">
            <table className="tabela">
              <thead><tr><th>Nº</th><th>Cliente / condutor</th><th>Categoria</th><th>Período</th><th>Valor</th><th>Elegibilidade</th><th>Situação</th><th>Validade</th></tr></thead>
              <tbody>
                {(dados ?? []).map((o) => (
                  <tr key={o.id} className="cursor-pointer" onClick={() => navegar(`/orcamentos/${o.id}`)}>
                    <td className="font-medium text-primaria">#{o.id}</td>
                    <td>{o.cliente_nome}<span className="block text-xs text-slate-500">{o.condutor_nome}</span></td>
                    <td>{o.categoria_veiculo}</td>
                    <td>{data(o.periodo_inicio)} a {data(o.periodo_fim)}</td>
                    <td>{moeda(o.valor_estimado)}</td>
                    <td><Badge valor={o.resultado_elegibilidade} /></td>
                    <td><Badge valor={o.status} /></td>
                    <td>{dataHora(o.data_validade)}</td>
                  </tr>
                ))}
                {dados?.length === 0 && <tr><td colSpan="8" className="py-6 text-center text-slate-400">Nenhum orçamento encontrado.</td></tr>}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </>
  )
}
