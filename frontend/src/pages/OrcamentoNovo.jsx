import { useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import Alerta from '../components/Alerta'
import Campo from '../components/Campo'
import Carregando from '../components/Carregando'
import PaginaTitulo from '../components/PaginaTitulo'
import { useAuth } from '../context/AuthContext'
import { useCarregar } from '../hooks/useCarregar'
import { api } from '../services/api'
import { qs } from '../services/formato'

export default function OrcamentoNovo() {
  const { temPerfil } = useAuth()
  const navegar = useNavigate()
  const [clienteId, setClienteId] = useState('')
  const [form, setForm] = useState({
    condutor_id: '',
    categoria_veiculo: '',
    periodo_inicio: '',
    periodo_fim: '',
    filial_retirada_id: '',
    filial_devolucao_id: '',
    historico_declarado: '',
  })
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  const clientes = useCarregar(() => api.get('/clientes'), [])
  const condutores = useCarregar(() => (clienteId ? api.get(`/condutores${qs({ cliente_id: clienteId })}`) : Promise.resolve([])), [clienteId])
  const filiais = useCarregar(() => api.get('/filiais?apenas_ativas=true'), [])
  const tarifas = useCarregar(() => api.get('/tarifas'), [])

  // Categorias que possuem tarifa ativa
  const categorias = useMemo(
    () => [...new Set((tarifas.dados ?? []).filter((t) => t.ativo).map((t) => t.categoria_veiculo))],
    [tarifas.dados],
  )
  const set = (campo) => (e) => setForm((atual) => ({ ...atual, [campo]: e.target.value }))

  if (!temPerfil('ATENDENTE')) return <Alerta>Somente o atendente pode solicitar orçamentos.</Alerta>
  if (clientes.carregando && !clientes.dados) return <Carregando />

  async function enviar(e) {
    e.preventDefault()
    setErro('')
    setEnviando(true)
    try {
      const corpo = {
        ...form,
        condutor_id: Number(form.condutor_id),
        filial_retirada_id: Number(form.filial_retirada_id),
        filial_devolucao_id: Number(form.filial_devolucao_id),
        historico_declarado: form.historico_declarado || null,
      }
      const criado = await api.post('/orcamentos', corpo)
      navegar(`/orcamentos/${criado.id}`)
    } catch (ex) {
      setErro(ex.message)
    } finally {
      setEnviando(false)
    }
  }

  return (
    <>
      <PaginaTitulo titulo="Novo orçamento" subtitulo="O sistema avalia a elegibilidade do condutor e calcula o valor estimado ao enviar" />
      <form onSubmit={enviar} className="cartao grid gap-4 sm:grid-cols-2">
        <div className="sm:col-span-2"><Alerta>{erro}</Alerta></div>
        <Campo rotulo="Cliente">
          <select className="campo" value={clienteId} onChange={(e) => { setClienteId(e.target.value); setForm((f) => ({ ...f, condutor_id: '' })) }} required>
            <option value="">Selecione</option>
            {(clientes.dados ?? []).map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
          </select>
        </Campo>
        <Campo rotulo="Condutor" ajuda={clienteId && condutores.dados?.length === 0 ? 'Este cliente ainda não tem condutor cadastrado.' : undefined}>
          <select className="campo" value={form.condutor_id} onChange={set('condutor_id')} required disabled={!clienteId}>
            <option value="">Selecione</option>
            {(condutores.dados ?? []).map((c) => <option key={c.id} value={c.id}>{c.nome} (CNH {c.categoria_cnh})</option>)}
          </select>
        </Campo>
        <Campo rotulo="Categoria do veículo">
          <select className="campo" value={form.categoria_veiculo} onChange={set('categoria_veiculo')} required>
            <option value="">Selecione</option>
            {categorias.map((c) => <option key={c} value={c}>{c}</option>)}
          </select>
        </Campo>
        <div className="grid grid-cols-2 gap-4">
          <Campo rotulo="Início"><input className="campo" type="date" value={form.periodo_inicio} onChange={set('periodo_inicio')} required /></Campo>
          <Campo rotulo="Fim"><input className="campo" type="date" value={form.periodo_fim} min={form.periodo_inicio} onChange={set('periodo_fim')} required /></Campo>
        </div>
        <Campo rotulo="Filial de retirada">
          <select className="campo" value={form.filial_retirada_id} onChange={set('filial_retirada_id')} required>
            <option value="">Selecione</option>
            {(filiais.dados ?? []).map((f) => <option key={f.id} value={f.id}>{f.nome}</option>)}
          </select>
        </Campo>
        <Campo rotulo="Filial de devolução prevista">
          <select className="campo" value={form.filial_devolucao_id} onChange={set('filial_devolucao_id')} required>
            <option value="">Selecione</option>
            {(filiais.dados ?? []).map((f) => <option key={f.id} value={f.id}>{f.nome}</option>)}
          </select>
        </Campo>
        <Campo rotulo="Histórico declarado de multas e sinistros (opcional)" ajuda="Apenas consulta: não reprova automaticamente." className="sm:col-span-2">
          <textarea className="campo" rows="3" value={form.historico_declarado} onChange={set('historico_declarado')} maxLength={2000} />
        </Campo>
        <div className="sm:col-span-2">
          <button className="btn btn-primario" disabled={enviando}>{enviando ? 'Avaliando...' : 'Solicitar orçamento'}</button>
        </div>
      </form>
    </>
  )
}
