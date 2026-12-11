import { useState } from 'react'
import Alerta from '../components/Alerta'
import Badge from '../components/Badge'
import Campo from '../components/Campo'
import Carregando from '../components/Carregando'
import PaginaTitulo from '../components/PaginaTitulo'
import { useAuth } from '../context/AuthContext'
import { useCarregar } from '../hooks/useCarregar'
import { api } from '../services/api'
import { STATUS_VEICULO, qs, situacao } from '../services/formato'

const VAZIO = { placa: '', modelo: '', categoria: '', filial_id: '' }

export default function Veiculos() {
  const { temPerfil } = useAuth()
  const podeCadastrar = temPerfil('ADMINISTRADOR', 'ATENDENTE')
  const admin = temPerfil('ADMINISTRADOR')
  const gestao = temPerfil('GESTOR', 'ADMINISTRADOR')
  const [filtros, setFiltros] = useState({ filial_id: '', status: '', categoria: '' })
  const [form, setForm] = useState(VAZIO)
  const [editando, setEditando] = useState(null)
  const [mostrar, setMostrar] = useState(false)
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')

  const filiais = useCarregar(() => api.get('/filiais'), [])
  const veiculos = useCarregar(() => api.get(`/veiculos${qs(filtros)}`), [filtros.filial_id, filtros.status, filtros.categoria])
  const set = (campo) => (e) => setForm((f) => ({ ...f, [campo]: e.target.value }))

  async function salvar(e) {
    e.preventDefault()
    setErro('')
    setSucesso('')
    try {
      const corpo = { ...form, filial_id: Number(form.filial_id) }
      if (editando) await api.put(`/veiculos/${editando}`, corpo)
      else await api.post('/veiculos', corpo)
      setSucesso('Veículo salvo com sucesso.')
      setForm(VAZIO)
      setEditando(null)
      setMostrar(false)
      veiculos.recarregar()
    } catch (ex) {
      setErro(ex.message)
    }
  }

  async function concluirManutencao(id) {
    setErro('')
    setSucesso('')
    try {
      await api.post(`/veiculos/${id}/concluir-manutencao`)
      setSucesso('Manutenção concluída. O veículo voltou a ficar disponível.')
      veiculos.recarregar()
    } catch (ex) {
      setErro(ex.message)
    }
  }

  function editar(v) {
    setForm({ placa: v.placa, modelo: v.modelo, categoria: v.categoria, filial_id: String(v.filial_id) })
    setEditando(v.id)
    setMostrar(true)
  }

  return (
    <>
      <PaginaTitulo titulo="Veículos" subtitulo="Frota, localização atual e situação de disponibilidade">
        {podeCadastrar && <button className="btn btn-primario" onClick={() => { setForm(VAZIO); setEditando(null); setMostrar((m) => !m) }}>{mostrar ? 'Fechar' : 'Novo veículo'}</button>}
      </PaginaTitulo>
      <div className="mb-4 space-y-2"><Alerta>{erro}</Alerta><Alerta tipo="sucesso">{sucesso}</Alerta></div>

      {mostrar && podeCadastrar && (
        <form onSubmit={salvar} className="cartao mb-5 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          <h2 className="sm:col-span-2 lg:col-span-4">{editando ? 'Editar veículo' : 'Novo veículo'}</h2>
          <Campo rotulo="Placa"><input className="campo" value={form.placa} onChange={set('placa')} placeholder="ABC-1D23" required /></Campo>
          <Campo rotulo="Modelo"><input className="campo" value={form.modelo} onChange={set('modelo')} required /></Campo>
          <Campo rotulo="Categoria"><input className="campo" value={form.categoria} onChange={set('categoria')} placeholder="ECONOMICO" required /></Campo>
          <Campo rotulo="Filial">
            <select className="campo" value={form.filial_id} onChange={set('filial_id')} required>
              <option value="">Selecione</option>
              {(filiais.dados ?? []).filter((f) => f.ativo).map((f) => <option key={f.id} value={f.id}>{f.nome}</option>)}
            </select>
          </Campo>
          <div className="sm:col-span-2 lg:col-span-4"><button className="btn btn-primario">Salvar veículo</button></div>
        </form>
      )}

      <div className="cartao">
        <div className="mb-4 grid gap-4 sm:grid-cols-3">
          <Campo rotulo="Filial">
            <select className="campo" value={filtros.filial_id} onChange={(e) => setFiltros((f) => ({ ...f, filial_id: e.target.value }))}>
              <option value="">Todas</option>
              {(filiais.dados ?? []).map((f) => <option key={f.id} value={f.id}>{f.nome}</option>)}
            </select>
          </Campo>
          <Campo rotulo="Situação">
            <select className="campo" value={filtros.status} onChange={(e) => setFiltros((f) => ({ ...f, status: e.target.value }))}>
              <option value="">Todas</option>
              {STATUS_VEICULO.map((s) => <option key={s} value={s}>{situacao(s).rotulo}</option>)}
            </select>
          </Campo>
          <Campo rotulo="Categoria">
            <input className="campo" value={filtros.categoria} onChange={(e) => setFiltros((f) => ({ ...f, categoria: e.target.value }))} placeholder="Ex.: SUV" />
          </Campo>
        </div>
        {veiculos.carregando && !veiculos.dados ? <Carregando /> : (
          <table className="tabela">
            <thead><tr><th>Placa</th><th>Modelo</th><th>Categoria</th><th>Filial atual</th><th>Situação</th><th /></tr></thead>
            <tbody>
              {(veiculos.dados ?? []).map((v) => (
                <tr key={v.id}>
                  <td className="font-medium">{v.placa}</td>
                  <td>{v.modelo}</td>
                  <td>{v.categoria}</td>
                  <td>{v.filial_nome}</td>
                  <td><Badge valor={v.status_disponibilidade} /></td>
                  <td className="space-x-3 text-right">
                    {gestao && v.status_disponibilidade === 'EM_MANUTENCAO' && <button className="text-green-700 hover:underline" onClick={() => concluirManutencao(v.id)}>Concluir manutenção</button>}
                    {admin && <button className="text-slate-500 hover:underline" onClick={() => editar(v)}>Editar</button>}
                  </td>
                </tr>
              ))}
              {veiculos.dados?.length === 0 && <tr><td colSpan="6" className="py-6 text-center text-slate-400">Nenhum veículo encontrado.</td></tr>}
            </tbody>
          </table>
        )}
      </div>
    </>
  )
}
