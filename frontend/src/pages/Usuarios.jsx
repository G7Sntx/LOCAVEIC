import { useState } from 'react'
import Alerta from '../components/Alerta'
import Badge from '../components/Badge'
import Campo from '../components/Campo'
import Carregando from '../components/Carregando'
import PaginaTitulo from '../components/PaginaTitulo'
import { useCarregar } from '../hooks/useCarregar'
import { api } from '../services/api'
import { PERFIS } from '../services/formato'

const VAZIO = { nome: '', login: '', senha: '', perfil: 'ATENDENTE', filial_id: '' }

export default function Usuarios() {
  const usuarios = useCarregar(() => api.get('/usuarios'), [])
  const filiais = useCarregar(() => api.get('/filiais?apenas_ativas=true'), [])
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
      const corpo = { ...form, filial_id: form.filial_id ? Number(form.filial_id) : null, senha: form.senha || null }
      if (editando) await api.put(`/usuarios/${editando}`, corpo)
      else await api.post('/usuarios', corpo)
      setSucesso('Usuário salvo com sucesso.')
      setForm(VAZIO)
      setEditando(null)
      usuarios.recarregar()
    } catch (ex) {
      setErro(ex.message)
    }
  }

  async function alternar(u) {
    setErro('')
    setSucesso('')
    try {
      await api.patch(`/usuarios/${u.id}/ativo`, { ativo: !u.ativo })
      setSucesso(u.ativo ? 'Usuário desativado: não consegue mais entrar, e o histórico foi preservado.' : 'Usuário reativado.')
      usuarios.recarregar()
    } catch (ex) {
      setErro(ex.message)
    }
  }

  return (
    <>
      <PaginaTitulo titulo="Usuários e perfis" subtitulo="Usuários desativados não conseguem entrar, mas permanecem no histórico das operações" />
      <div className="mb-4 space-y-2"><Alerta>{erro || usuarios.erro}</Alerta><Alerta tipo="sucesso">{sucesso}</Alerta></div>
      <form onSubmit={salvar} className="cartao mb-5 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        <h2 className="sm:col-span-2 lg:col-span-3">{editando ? 'Editar usuário' : 'Novo usuário'}</h2>
        <Campo rotulo="Nome"><input className="campo" value={form.nome} onChange={set('nome')} required /></Campo>
        <Campo rotulo="Login"><input className="campo" value={form.login} onChange={set('login')} required /></Campo>
        <Campo rotulo={editando ? 'Nova senha (deixe em branco para manter)' : 'Senha (mínimo de 6 caracteres)'}>
          <input className="campo" type="password" value={form.senha} onChange={set('senha')} required={!editando} minLength={editando ? undefined : 6} />
        </Campo>
        <Campo rotulo="Perfil">
          <select className="campo" value={form.perfil} onChange={set('perfil')}>
            {Object.entries(PERFIS).map(([valor, rotulo]) => <option key={valor} value={valor}>{rotulo}</option>)}
          </select>
        </Campo>
        <Campo rotulo="Filial de lotação (opcional)">
          <select className="campo" value={form.filial_id} onChange={set('filial_id')}>
            <option value="">Sem filial</option>
            {(filiais.dados ?? []).map((f) => <option key={f.id} value={f.id}>{f.nome}</option>)}
          </select>
        </Campo>
        <div className="flex items-end gap-2">
          <button className="btn btn-primario">Salvar usuário</button>
          {editando && <button type="button" className="btn btn-secundario" onClick={() => { setForm(VAZIO); setEditando(null) }}>Cancelar</button>}
        </div>
      </form>
      <div className="cartao">
        {usuarios.carregando && !usuarios.dados ? <Carregando /> : (
          <table className="tabela">
            <thead><tr><th>Nome</th><th>Login</th><th>Perfil</th><th>Filial</th><th>Situação</th><th /></tr></thead>
            <tbody>
              {(usuarios.dados ?? []).map((u) => (
                <tr key={u.id}>
                  <td className="font-medium">{u.nome}</td>
                  <td>{u.login}</td>
                  <td>{PERFIS[u.perfil]}</td>
                  <td>{u.filial_nome ?? '-'}</td>
                  <td><Badge valor={u.ativo ? 'ATIVO' : 'INATIVO'} /></td>
                  <td className="space-x-3 text-right">
                    <button className="text-slate-500 hover:underline" onClick={() => { setForm({ nome: u.nome, login: u.login, senha: '', perfil: u.perfil, filial_id: u.filial_id ? String(u.filial_id) : '' }); setEditando(u.id) }}>Editar</button>
                    <button className={u.ativo ? 'text-red-600 hover:underline' : 'text-green-700 hover:underline'} onClick={() => alternar(u)}>{u.ativo ? 'Desativar' : 'Reativar'}</button>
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
