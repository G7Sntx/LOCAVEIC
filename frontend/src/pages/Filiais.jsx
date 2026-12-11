import { useState } from 'react'
import Alerta from '../components/Alerta'
import Badge from '../components/Badge'
import Campo from '../components/Campo'
import Carregando from '../components/Carregando'
import PaginaTitulo from '../components/PaginaTitulo'
import { useCarregar } from '../hooks/useCarregar'
import { api } from '../services/api'

const VAZIO = { nome: '', endereco: '', cidade: '' }

export default function Filiais() {
  const { dados, carregando, erro: erroLista, recarregar } = useCarregar(() => api.get('/filiais'), [])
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
      if (editando) await api.put(`/filiais/${editando}`, form)
      else await api.post('/filiais', form)
      setSucesso('Filial salva com sucesso.')
      setForm(VAZIO)
      setEditando(null)
      recarregar()
    } catch (ex) {
      setErro(ex.message)
    }
  }

  async function alternar(f) {
    setErro('')
    setSucesso('')
    try {
      await api.patch(`/filiais/${f.id}/ativo`, { ativo: !f.ativo })
      setSucesso(f.ativo ? 'Filial desativada. O histórico foi preservado.' : 'Filial reativada.')
      recarregar()
    } catch (ex) {
      setErro(ex.message)
    }
  }

  return (
    <>
      <PaginaTitulo titulo="Filiais" subtitulo="Filiais desativadas não aparecem em novas retiradas e devoluções, mas o histórico é mantido" />
      <div className="mb-4 space-y-2"><Alerta>{erro || erroLista}</Alerta><Alerta tipo="sucesso">{sucesso}</Alerta></div>
      <form onSubmit={salvar} className="cartao mb-5 grid gap-4 sm:grid-cols-3">
        <h2 className="sm:col-span-3">{editando ? 'Editar filial' : 'Nova filial'}</h2>
        <Campo rotulo="Nome"><input className="campo" value={form.nome} onChange={set('nome')} required /></Campo>
        <Campo rotulo="Endereço"><input className="campo" value={form.endereco} onChange={set('endereco')} required /></Campo>
        <Campo rotulo="Cidade"><input className="campo" value={form.cidade} onChange={set('cidade')} required /></Campo>
        <div className="flex gap-2 sm:col-span-3">
          <button className="btn btn-primario">Salvar filial</button>
          {editando && <button type="button" className="btn btn-secundario" onClick={() => { setForm(VAZIO); setEditando(null) }}>Cancelar edição</button>}
        </div>
      </form>
      <div className="cartao">
        {carregando && !dados ? <Carregando /> : (
          <table className="tabela">
            <thead><tr><th>Nome</th><th>Endereço</th><th>Cidade</th><th>Situação</th><th /></tr></thead>
            <tbody>
              {(dados ?? []).map((f) => (
                <tr key={f.id}>
                  <td className="font-medium">{f.nome}</td>
                  <td>{f.endereco}</td>
                  <td>{f.cidade}</td>
                  <td><Badge valor={f.ativo ? 'ATIVO' : 'INATIVO'} /></td>
                  <td className="space-x-3 text-right">
                    <button className="text-slate-500 hover:underline" onClick={() => { setForm({ nome: f.nome, endereco: f.endereco, cidade: f.cidade }); setEditando(f.id) }}>Editar</button>
                    <button className={f.ativo ? 'text-red-600 hover:underline' : 'text-green-700 hover:underline'} onClick={() => alternar(f)}>{f.ativo ? 'Desativar' : 'Reativar'}</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </>
  )
}
