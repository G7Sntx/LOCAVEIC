import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import Alerta from '../components/Alerta'
import Badge from '../components/Badge'
import Campo from '../components/Campo'
import Carregando from '../components/Carregando'
import PaginaTitulo from '../components/PaginaTitulo'
import { useCarregar } from '../hooks/useCarregar'
import { api } from '../services/api'
import { moeda, qs } from '../services/formato'

/** Situação financeira consolidada por contrato, com filtro por cliente. */
export default function Financeiro() {
  const navegar = useNavigate()
  const [clienteId, setClienteId] = useState('')
  const clientes = useCarregar(() => api.get('/clientes'), [])
  const { dados, carregando, erro } = useCarregar(() => api.get(`/financeiro/contratos${qs({ cliente_id: clienteId })}`), [clienteId])

  const totais = (dados ?? []).reduce(
    (t, f) => ({ saldo: t.saldo + Number(f.saldo), confirmado: t.confirmado + Number(f.total_confirmado), pendente: t.pendente + Number(f.total_pendente) }),
    { saldo: 0, confirmado: 0, pendente: 0 },
  )

  return (
    <>
      <PaginaTitulo titulo="Financeiro" subtitulo="Saldo = valor do contrato + cobranças geradas − pagamentos confirmados. Abra o contrato para registrar ou confirmar pagamentos." />
      <div className="cartao">
        <Campo rotulo="Cliente" className="mb-4 max-w-xs">
          <select className="campo" value={clienteId} onChange={(e) => setClienteId(e.target.value)}>
            <option value="">Todos os clientes</option>
            {(clientes.dados ?? []).map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
          </select>
        </Campo>
        <Alerta>{erro}</Alerta>
        {carregando && !dados ? <Carregando /> : (
          <>
            <div className="mb-4 flex flex-wrap gap-6 text-sm">
              <span>Recebido: <strong className="text-green-700">{moeda(totais.confirmado)}</strong></span>
              <span>Aguardando confirmação: <strong className="text-amber-700">{moeda(totais.pendente)}</strong></span>
              <span>Saldo a receber: <strong className="text-red-700">{moeda(totais.saldo)}</strong></span>
            </div>
            <div className="overflow-x-auto">
              <table className="tabela">
                <thead><tr><th>Contrato</th><th>Cliente</th><th>Veículo</th><th>Situação</th><th>Contrato</th><th>Cobranças</th><th>Confirmado</th><th>Pendente</th><th>Saldo</th></tr></thead>
                <tbody>
                  {(dados ?? []).map((f) => (
                    <tr key={f.contrato_id} className="cursor-pointer" onClick={() => navegar(`/contratos/${f.contrato_id}`)}>
                      <td className="font-medium text-primaria">#{f.contrato_id}</td>
                      <td>{f.cliente_nome}</td>
                      <td>{f.veiculo_placa}</td>
                      <td><Badge valor={f.status_contrato} /></td>
                      <td>{moeda(f.valor_contrato)}</td>
                      <td>{moeda(f.total_cobrancas)}</td>
                      <td>{moeda(f.total_confirmado)}</td>
                      <td>{moeda(f.total_pendente)}</td>
                      <td className="font-semibold">{moeda(f.saldo)}</td>
                    </tr>
                  ))}
                  {dados?.length === 0 && <tr><td colSpan="9" className="py-6 text-center text-slate-400">Nenhum contrato encontrado.</td></tr>}
                </tbody>
              </table>
            </div>
          </>
        )}
      </div>
    </>
  )
}
