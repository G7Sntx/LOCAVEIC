import { useState } from 'react'
import Alerta from '../components/Alerta'
import Badge from '../components/Badge'
import Campo from '../components/Campo'
import Carregando from '../components/Carregando'
import PaginaTitulo from '../components/PaginaTitulo'
import { useCarregar } from '../hooks/useCarregar'
import { api } from '../services/api'
import { dataHora, moeda } from '../services/formato'

const VAZIO = { categoria_veiculo: '', valor_diaria: '', vigencia_inicio: '', vigencia_fim: '' }
const paraInput = (iso) => (iso ? iso.slice(0, 16) : '')

export default function Tarifas() {
  const { dados, carregando, erro: erroLista, recarregar } = useCarregar(() => api.get('/tarifas'), [])
  const [form, setForm] = useState(VAZIO)
  const [editando, setEditando] = useState(null)
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')
  const set = (campo) => (e) => setForm((f) => ({ ...f, [campo]: e.target.value }))

  async function salvar(e) {
    e.preventDefault()
    setErro('')
    setSucesso('')
    try {
      const corpo = { ...form, valor_diaria: Number(form.valor_diaria) }
      if (editando) await api.put(`/tarifas/${editando}`, corpo)
      else await api.post('/tarifas', corpo)
      setSucesso('Tarifa salva. Orçamentos já emitidos não são afetados.')
      setForm(VAZIO)
      setEditando(null)
      recarregar()
    } catch (ex) {
      setErro(ex.message)
    }
  }

  async function alternar(t) {
    setErro('')
    setSucesso('')
    try {
      await api.patch(`/tarifas/${t.id}/ativo`, { ativo: !t.ativo })
      recarregar()
    } catch (ex) {
      setErro(ex.message)
    }
  }

  return (
    <>
      <PaginaTitulo titulo="Tarifas de locação" subtitulo="Valor da diária por categoria. Não é permitido ter vigências ativas sobrepostas na mesma categoria" />
      <div className="mb-4 space-y-2"><Alerta>{erro || erroLista}</Alerta><Alerta tipo="sucesso">{sucesso}</Alerta></div>
      <form onSubmit={salvar} className="cartao mb-5 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <h2 className="sm:col-span-2 lg:col-span-4">{editando ? 'Editar tarifa' : 'Nova tarifa'}</h2>
        <Campo rotulo="Categoria do veículo"><input className="campo" value={form.categoria_veiculo} onChange={set('categoria_veiculo')} placeholder="ECONOMICO" required /></Campo>
        <Campo rotulo="Valor da diária (R$)"><input className="campo" type="number" min="0.01" step="0.01" value={form.valor_diaria} onChange={set('valor_diaria')} required /></Campo>
        <Campo rotulo="Início da vigência"><input className="campo" type="datetime-local" value={form.vigencia_inicio} onChange={set('vigencia_inicio')} required /></Campo>
        <Campo rotulo="Fim da vigência"><input className="campo" type="datetime-local" value={form.vigencia_fim} onChange={set('vigencia_fim')} required /></Campo>
        <div className="flex gap-2 sm:col-span-2 lg:col-span-4">
          <button className="btn btn-primario">Salvar tarifa</button>
          {editando && <button type="button" className="btn btn-secundario" onClick={() => { setForm(VAZIO); setEditando(null) }}>Cancelar edição</button>}
        </div>
      </form>
      <div className="cartao">
        {carregando && !dados ? <Carregando /> : (
          <table className="tabela">
            <thead><tr><th>Categoria</th><th>Diária</th><th>Vigência</th><th>Situação</th><th /></tr></thead>
            <tbody>
              {(dados ?? []).map((t) => (
                <tr key={t.id}>
                  <td className="font-medium">{t.categoria_veiculo}</td>
                  <td>{moeda(t.valor_diaria)}</td>
                  <td>{dataHora(t.vigencia_inicio)} até {dataHora(t.vigencia_fim)}</td>
                  <td><Badge valor={t.ativo ? 'ATIVO' : 'INATIVO'} /></td>
                  <td className="space-x-3 text-right">
                    <button className="text-slate-500 hover:underline" onClick={() => { setForm({ categoria_veiculo: t.categoria_veiculo, valor_diaria: String(t.valor_diaria), vigencia_inicio: paraInput(t.vigencia_inicio), vigencia_fim: paraInput(t.vigencia_fim) }); setEditando(t.id) }}>Editar</button>
                    <button className={t.ativo ? 'text-red-600 hover:underline' : 'text-green-700 hover:underline'} onClick={() => alternar(t)}>{t.ativo ? 'Desativar' : 'Reativar'}</button>
                  </td>
                </tr>
              ))}
              {dados?.length === 0 && <tr><td colSpan="5" className="py-6 text-center text-slate-400">Nenhuma tarifa cadastrada.</td></tr>}
            </tbody>
          </table>
        )}
      </div>
    </>
  )
}
