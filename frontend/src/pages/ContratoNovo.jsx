import { useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import Alerta from '../components/Alerta'
import Badge from '../components/Badge'
import Carregando from '../components/Carregando'
import PaginaTitulo from '../components/PaginaTitulo'
import { useAuth } from '../context/AuthContext'
import { useCarregar } from '../hooks/useCarregar'
import { api } from '../services/api'
import { data, moeda, qs } from '../services/formato'

/** Converte um orçamento aprovado em contrato escolhendo o veículo disponível no período. */
export default function ContratoNovo() {
  const [params] = useSearchParams()
  const orcamentoId = params.get('orcamento')
  const { temPerfil } = useAuth()
  const navegar = useNavigate()
  const [veiculoId, setVeiculoId] = useState('')
  const [apenasFilial, setApenasFilial] = useState(true)
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  const orcamento = useCarregar(() => (orcamentoId ? api.get(`/orcamentos/${orcamentoId}`) : Promise.resolve(null)), [orcamentoId])
  const o = orcamento.dados
  const veiculos = useCarregar(
    () => (o
      ? api.get(`/veiculos/disponiveis${qs({
          categoria: o.categoria_veiculo,
          inicio: o.periodo_inicio,
          fim: o.periodo_fim,
          filial_id: apenasFilial ? o.filial_retirada_id : '',
        })}`)
      : Promise.resolve([])),
    [o?.id, apenasFilial],
  )

  if (!temPerfil('ATENDENTE')) return <Alerta>Somente o atendente pode converter orçamentos em contratos.</Alerta>
  if (!orcamentoId) return <Alerta>Escolha um orçamento aprovado para converter em contrato.</Alerta>
  if (orcamento.carregando && !o) return <Carregando />
  if (orcamento.erro) return <Alerta>{orcamento.erro}</Alerta>

  async function enviar(e) {
    e.preventDefault()
    setErro('')
    setEnviando(true)
    try {
      const contrato = await api.post('/contratos', { orcamento_id: o.id, veiculo_id: Number(veiculoId) })
      navegar(`/contratos/${contrato.id}`)
    } catch (ex) {
      setErro(ex.message)
    } finally {
      setEnviando(false)
    }
  }

  return (
    <>
      <PaginaTitulo titulo="Converter orçamento em contrato" subtitulo={`Orçamento #${o.id}`}>
        <Link to={`/orcamentos/${o.id}`} className="btn btn-secundario">Voltar ao orçamento</Link>
      </PaginaTitulo>
      {o.status !== 'APROVADO' && <div className="mb-4"><Alerta tipo="aviso">Só orçamentos aprovados podem virar contrato. Situação atual: <Badge valor={o.status} /></Alerta></div>}

      <form onSubmit={enviar} className="cartao space-y-5">
        <div className="grid gap-4 text-sm sm:grid-cols-3">
          <p><span className="rotulo">Cliente</span>{o.cliente_nome}</p>
          <p><span className="rotulo">Categoria</span>{o.categoria_veiculo}</p>
          <p><span className="rotulo">Período</span>{data(o.periodo_inicio)} a {data(o.periodo_fim)}</p>
          <p><span className="rotulo">Retirada</span>{o.filial_retirada_nome}</p>
          <p><span className="rotulo">Devolução prevista</span>{o.filial_devolucao_nome}</p>
          <p><span className="rotulo">Valor</span><strong>{moeda(o.valor_estimado)}</strong></p>
        </div>

        <Alerta>{erro}</Alerta>
        <div>
          <div className="mb-2 flex items-center justify-between">
            <h2>Veículos disponíveis no período</h2>
            <label className="flex items-center gap-2 text-sm">
              <input type="checkbox" checked={apenasFilial} onChange={(e) => setApenasFilial(e.target.checked)} />
              Somente da filial de retirada
            </label>
          </div>
          {veiculos.carregando ? <Carregando /> : (
            <div className="grid gap-3 sm:grid-cols-2 xl:grid-cols-3">
              {(veiculos.dados ?? []).map((v) => (
                <label key={v.id} className={`cursor-pointer rounded-xl border p-4 transition ${Number(veiculoId) === v.id ? 'border-primaria bg-blue-50 ring-2 ring-primaria/30' : 'border-slate-200 hover:bg-slate-50'}`}>
                  <input type="radio" name="veiculo" className="mr-2" checked={Number(veiculoId) === v.id} onChange={() => setVeiculoId(String(v.id))} />
                  <span className="font-semibold">{v.placa}</span>
                  <span className="block text-sm text-slate-600">{v.modelo}</span>
                  <span className="block text-xs text-slate-500">{v.filial_nome}</span>
                </label>
              ))}
              {veiculos.dados?.length === 0 && <p className="text-sm text-slate-500 sm:col-span-3">Nenhum veículo da categoria {o.categoria_veiculo} está livre neste período.</p>}
            </div>
          )}
        </div>
        <button className="btn btn-primario" disabled={enviando || !veiculoId || o.status !== 'APROVADO'}>
          {enviando ? 'Gerando contrato...' : 'Gerar contrato'}
        </button>
      </form>
    </>
  )
}
