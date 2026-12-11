import { useState } from 'react'
import { Link } from 'react-router-dom'
import Alerta from '../components/Alerta'
import Badge from '../components/Badge'
import Carregando from '../components/Carregando'
import PaginaTitulo from '../components/PaginaTitulo'
import { useCarregar } from '../hooks/useCarregar'
import { api } from '../services/api'
import { dataHora } from '../services/formato'

/** Avarias da devolução aguardando o valor definido por gestor ou administrador (RN-08). */
export default function Avarias() {
  const { dados, carregando, erro, recarregar } = useCarregar(() => api.get('/cobrancas?status=PENDENTE_AVALIACAO'), [])
  const [valores, setValores] = useState({})
  const [mensagem, setMensagem] = useState('')
  const [falha, setFalha] = useState('')

  async function aprovar(id) {
    setMensagem('')
    setFalha('')
    try {
      await api.post(`/cobrancas/${id}/aprovar`, { valor: Number(valores[id]) })
      setMensagem('Valor aprovado e cobrança gerada. Seu usuário e a data ficaram registrados.')
      recarregar()
    } catch (e) {
      setFalha(e.message)
    }
  }

  return (
    <>
      <PaginaTitulo titulo="Avarias pendentes de avaliação" subtitulo="O valor da avaria depende de avaliação e aprovação humana antes de a cobrança ser gerada" />
      <div className="mb-4 space-y-2">
        <Alerta>{erro || falha}</Alerta>
        <Alerta tipo="sucesso">{mensagem}</Alerta>
      </div>
      <div className="cartao">
        {carregando && !dados ? <Carregando /> : (
          <table className="tabela">
            <thead><tr><th>Contrato</th><th>Cliente</th><th>Veículo</th><th>Registrada em</th><th>Situação</th><th>Valor aprovado (R$)</th><th /></tr></thead>
            <tbody>
              {(dados ?? []).map((c) => (
                <tr key={c.id}>
                  <td><Link className="font-medium text-primaria hover:underline" to={`/contratos/${c.contrato_id}`}>#{c.contrato_id}</Link></td>
                  <td>{c.cliente_nome}</td>
                  <td>{c.veiculo_placa}</td>
                  <td>{dataHora(c.data_geracao)}</td>
                  <td><Badge valor={c.status} /></td>
                  <td><input className="campo w-32" type="number" min="0" step="0.01" value={valores[c.id] ?? ''} onChange={(e) => setValores((v) => ({ ...v, [c.id]: e.target.value }))} /></td>
                  <td className="text-right"><button className="btn btn-sucesso !py-1" disabled={valores[c.id] === undefined || valores[c.id] === ''} onClick={() => aprovar(c.id)}>Aprovar valor</button></td>
                </tr>
              ))}
              {dados?.length === 0 && <tr><td colSpan="7" className="py-6 text-center text-slate-400">Nenhuma avaria pendente.</td></tr>}
            </tbody>
          </table>
        )}
      </div>
    </>
  )
}
