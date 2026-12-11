import { useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import Alerta from '../components/Alerta'
import Badge from '../components/Badge'
import Carregando from '../components/Carregando'
import FotoVistoria from '../components/FotoVistoria'
import PaginaTitulo from '../components/PaginaTitulo'
import { useAuth } from '../context/AuthContext'
import { useCarregar } from '../hooks/useCarregar'
import { api } from '../services/api'
import { data, dataHora, moeda } from '../services/formato'

export default function ContratoDetalhe() {
  const { id } = useParams()
  const { temPerfil } = useAuth()
  const contrato = useCarregar(() => api.get(`/contratos/${id}`), [id])
  const vistorias = useCarregar(() => api.get(`/vistorias?contrato_id=${id}`), [id])
  const financeiro = useCarregar(() => api.get(`/financeiro/contratos/${id}`), [id])
  const [valorPagamento, setValorPagamento] = useState('')
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')

  const c = contrato.dados
  const f = financeiro.dados

  function recarregarTudo() {
    contrato.recarregar()
    vistorias.recarregar()
    financeiro.recarregar()
  }

  async function acao(fn, mensagem) {
    setErro('')
    setSucesso('')
    try {
      await fn()
      setSucesso(mensagem)
    } catch (e) {
      setErro(e.message)
    } finally {
      recarregarTudo()
    }
  }

  const cancelar = () => {
    if (window.confirm('Cancelar este contrato? O veículo será liberado.')) {
      acao(() => api.post(`/contratos/${id}/cancelar`), 'Contrato cancelado.')
    }
  }
  const registrarPagamento = (e) => {
    e.preventDefault()
    acao(async () => {
      await api.post('/pagamentos', { contrato_id: Number(id), valor: Number(valorPagamento) })
      setValorPagamento('')
    }, 'Pagamento registrado como Pendente. Aguarda a confirmação do gestor ou administrador.')
  }
  const confirmar = (pagamentoId) => acao(() => api.post(`/pagamentos/${pagamentoId}/confirmar`), 'Pagamento confirmado.')

  if (contrato.carregando && !c) return <Carregando />
  if (contrato.erro) return <Alerta>{contrato.erro}</Alerta>

  const ativo = c.status === 'ATIVO'
  const retirado = Boolean(c.data_retirada)
  const atendente = temPerfil('ATENDENTE')
  const gestao = temPerfil('GESTOR', 'ADMINISTRADOR')

  return (
    <>
      <PaginaTitulo titulo={`Contrato #${c.id}`} subtitulo={`Gerado a partir do orçamento #${c.orcamento_id}`}>
        <Link to="/contratos" className="btn btn-secundario">Voltar</Link>
        {atendente && ativo && !retirado && <Link to={`/vistorias/nova?contrato=${c.id}&tipo=RETIRADA`} className="btn btn-primario">Vistoria de retirada</Link>}
        {atendente && ativo && retirado && <Link to={`/vistorias/nova?contrato=${c.id}&tipo=DEVOLUCAO`} className="btn btn-primario">Vistoria de devolução</Link>}
        {gestao && ativo && !retirado && <button className="btn btn-perigo" onClick={cancelar}>Cancelar contrato</button>}
      </PaginaTitulo>

      <div className="mb-4 space-y-2">
        <Alerta>{erro}</Alerta>
        <Alerta tipo="sucesso">{sucesso}</Alerta>
        {c.exige_seguro_caucao && <Alerta tipo="aviso">Condutor de maior risco: seguro ou caução exigido neste contrato.</Alerta>}
      </div>

      <div className="cartao mb-5 grid gap-5 text-sm sm:grid-cols-2 lg:grid-cols-4">
        <p><span className="rotulo">Cliente</span>{c.cliente_nome}</p>
        <p><span className="rotulo">Condutor</span>{c.condutor_nome}</p>
        <p><span className="rotulo">Veículo</span>{c.veiculo_placa} · {c.veiculo_modelo}</p>
        <p><span className="rotulo">Situação</span><Badge valor={c.status} /></p>
        <p><span className="rotulo">Período</span>{data(c.periodo_inicio)} a {data(c.periodo_fim)}</p>
        <p><span className="rotulo">Retirada efetiva</span>{c.data_retirada ? dataHora(c.data_retirada) : 'Aguardando vistoria de retirada'}</p>
        <p><span className="rotulo">Filial de retirada</span>{c.filial_retirada_nome}</p>
        <p><span className="rotulo">Filial de devolução prevista</span>{c.filial_devolucao_nome}</p>
      </div>

      <section className="cartao mb-5">
        <h2 className="mb-3">Vistorias</h2>
        {vistorias.carregando && !vistorias.dados ? <Carregando /> : (vistorias.dados ?? []).length === 0 ? (
          <p className="text-sm text-slate-400">Nenhuma vistoria registrada. As vistorias são imutáveis depois de salvas.</p>
        ) : (
          <div className="space-y-4">
            {vistorias.dados.map((v) => (
              <div key={v.id} className="rounded-lg border border-slate-200 p-4">
                <div className="mb-2 flex flex-wrap items-center gap-3 text-sm">
                  <Badge valor={v.tipo} />
                  <span>{dataHora(v.data_hora)}</span>
                  <span>{v.quilometragem.toLocaleString('pt-BR')} km</span>
                  <span>Combustível: {v.nivel_combustivel}</span>
                  {v.filial_devolucao_efetiva_nome && <span>Devolvido em: {v.filial_devolucao_efetiva_nome}</span>}
                </div>
                {v.observacoes_avarias && <p className="mb-2 text-sm text-slate-600">Avarias: {v.observacoes_avarias}</p>}
                <div className="flex flex-wrap gap-2">{v.fotos.map((url) => <FotoVistoria key={url} url={url} />)}</div>
              </div>
            ))}
          </div>
        )}
      </section>

      <section className="cartao">
        <h2 className="mb-3">Situação financeira</h2>
        {financeiro.carregando && !f ? <Carregando /> : f && (
          <>
            <div className="mb-4 grid gap-4 text-sm sm:grid-cols-4">
              <p><span className="rotulo">Valor do contrato</span>{moeda(f.valor_contrato)}</p>
              <p><span className="rotulo">Cobranças adicionais</span>{moeda(f.total_cobrancas)}</p>
              <p><span className="rotulo">Pago (confirmado)</span>{moeda(f.total_confirmado)}</p>
              <p><span className="rotulo">Saldo a receber</span><strong className={Number(f.saldo) > 0 ? 'text-red-600' : 'text-green-600'}>{moeda(f.saldo)}</strong></p>
            </div>

            {f.cobrancas.length > 0 && (
              <table className="tabela mb-4">
                <thead><tr><th>Cobrança</th><th>Valor</th><th>Situação</th><th>Aprovada por</th></tr></thead>
                <tbody>
                  {f.cobrancas.map((x) => (
                    <tr key={x.id}>
                      <td><Badge valor={x.tipo_divergencia} /></td>
                      <td>{x.valor == null ? 'A definir' : moeda(x.valor)}</td>
                      <td><Badge valor={x.status} /></td>
                      <td>{x.usuario_aprovacao_nome ? `${x.usuario_aprovacao_nome} em ${dataHora(x.data_aprovacao)}` : '-'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}

            <table className="tabela mb-4">
              <thead><tr><th>Pagamento</th><th>Valor</th><th>Situação</th><th>Confirmado por</th><th /></tr></thead>
              <tbody>
                {f.pagamentos.map((p) => (
                  <tr key={p.id}>
                    <td>#{p.id}</td>
                    <td>{moeda(p.valor)}</td>
                    <td><Badge valor={p.status} /></td>
                    <td>{p.usuario_confirmacao_nome ? `${p.usuario_confirmacao_nome} em ${dataHora(p.data_pagamento)}` : '-'}</td>
                    <td className="text-right">{gestao && p.status === 'PENDENTE' && <button className="btn btn-sucesso !py-1" onClick={() => confirmar(p.id)}>Confirmar recebimento</button>}</td>
                  </tr>
                ))}
                {f.pagamentos.length === 0 && <tr><td colSpan="5" className="py-4 text-center text-slate-400">Nenhum pagamento registrado.</td></tr>}
              </tbody>
            </table>

            {c.status !== 'CANCELADO' && (
              <form onSubmit={registrarPagamento} className="flex flex-wrap items-end gap-3 border-t border-slate-100 pt-4">
                <div>
                  <label className="rotulo">Registrar pagamento (R$)</label>
                  <input className="campo w-44" type="number" min="0.01" step="0.01" value={valorPagamento} onChange={(e) => setValorPagamento(e.target.value)} required />
                </div>
                <button className="btn btn-primario">Registrar</button>
                <p className="text-xs text-slate-400">O pagamento é feito presencialmente. Aqui só se registra o recebimento.</p>
              </form>
            )}
          </>
        )}
      </section>
    </>
  )
}
