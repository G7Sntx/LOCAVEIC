import { useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import Alerta from '../components/Alerta'
import Badge from '../components/Badge'
import Carregando from '../components/Carregando'
import PaginaTitulo from '../components/PaginaTitulo'
import { useAuth } from '../context/AuthContext'
import { useCarregar } from '../hooks/useCarregar'
import { api } from '../services/api'
import { data, dataHora, moeda } from '../services/formato'

function Item({ rotulo, children }) {
  return (
    <div>
      <p className="text-xs font-medium uppercase tracking-wide text-slate-500">{rotulo}</p>
      <div className="mt-0.5 text-sm">{children}</div>
    </div>
  )
}

export default function OrcamentoDetalhe() {
  const { id } = useParams()
  const { temPerfil } = useAuth()
  const { dados: o, carregando, erro, recarregar } = useCarregar(() => api.get(`/orcamentos/${id}`), [id])
  const [acaoErro, setAcaoErro] = useState('')
  const [ocupado, setOcupado] = useState(false)

  async function executar(acao) {
    setAcaoErro('')
    setOcupado(true)
    try {
      await api.post(`/orcamentos/${id}/${acao}`)
    } catch (e) {
      setAcaoErro(e.message)
    } finally {
      setOcupado(false)
      recarregar() // reflete expiração ou mudança de situação ocorrida durante a operação
    }
  }

  if (carregando && !o) return <Carregando />
  if (erro) return <Alerta>{erro}</Alerta>

  const reprovado = o.resultado_elegibilidade === 'REPROVADO'
  const atendente = temPerfil('ATENDENTE')

  return (
    <>
      <PaginaTitulo titulo={`Orçamento #${o.id}`} subtitulo={`Emitido em ${dataHora(o.data_emissao)} · válido até ${dataHora(o.data_validade)}`}>
        <Link to="/orcamentos" className="btn btn-secundario">Voltar</Link>
      </PaginaTitulo>

      <div className="mb-4 space-y-3">
        <Alerta>{acaoErro}</Alerta>
        {reprovado && (
          <Alerta tipo="erro">
            <p className="font-semibold">Condutor reprovado na avaliação de elegibilidade.</p>
            <ul className="mt-1 list-disc pl-5">{o.motivos_reprovacao.map((m) => <li key={m}>{m}</li>)}</ul>
          </Alerta>
        )}
        {!reprovado && o.exige_seguro_caucao && (
          <Alerta tipo="aviso">Condutor de maior risco (até 5 anos de habilitação): o contrato exige seguro ou caução.</Alerta>
        )}
        {o.status === 'EXPIRADO' && <Alerta tipo="aviso">Este orçamento expirou. Solicite um novo orçamento.</Alerta>}
      </div>

      <div className="cartao grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
        <Item rotulo="Cliente">{o.cliente_nome}</Item>
        <Item rotulo="Condutor">{o.condutor_nome}</Item>
        <Item rotulo="Categoria">{o.categoria_veiculo}</Item>
        <Item rotulo="Período">{data(o.periodo_inicio)} a {data(o.periodo_fim)} ({o.quantidade_diarias} {o.quantidade_diarias === 1 ? 'diária' : 'diárias'})</Item>
        <Item rotulo="Retirada">{o.filial_retirada_nome}</Item>
        <Item rotulo="Devolução prevista">{o.filial_devolucao_nome}</Item>
        <Item rotulo="Valor da diária">{moeda(o.valor_diaria_aplicada)}</Item>
        <Item rotulo="Valor estimado"><span className="text-lg font-bold">{moeda(o.valor_estimado)}</span></Item>
        <Item rotulo="Elegibilidade"><Badge valor={o.resultado_elegibilidade} /></Item>
        <Item rotulo="Situação"><Badge valor={o.status} /></Item>
        <Item rotulo="Seguro ou caução">{o.exige_seguro_caucao ? 'Exigido' : 'Não exigido'}</Item>
        <Item rotulo="Histórico declarado">{o.historico_declarado || '-'}</Item>
      </div>

      <div className="mt-5 flex flex-wrap gap-2">
        {atendente && o.status === 'PENDENTE' && (
          <>
            <button className="btn btn-sucesso" disabled={ocupado || reprovado} onClick={() => executar('aprovar')}>Aprovar orçamento</button>
            <button className="btn btn-secundario" disabled={ocupado} onClick={() => executar('reprovar')}>Cliente recusou</button>
          </>
        )}
        {atendente && o.status === 'APROVADO' && (
          <Link to={`/contratos/novo?orcamento=${o.id}`} className="btn btn-primario">Converter em contrato</Link>
        )}
        {o.status === 'CONVERTIDO' && o.contrato_id && (
          <Link to={`/contratos/${o.contrato_id}`} className="btn btn-primario">Ver contrato #{o.contrato_id}</Link>
        )}
      </div>
    </>
  )
}
