import { useState } from 'react'
import Alerta from '../components/Alerta'
import Badge from '../components/Badge'
import Campo from '../components/Campo'
import Carregando from '../components/Carregando'
import PaginaTitulo from '../components/PaginaTitulo'
import { useCarregar } from '../hooks/useCarregar'
import { api } from '../services/api'
import { dataHora } from '../services/formato'

const VAZIO = { categoria_veiculo: '', categoria_cnh_exigida: 'B', idade_minima: '21', tempo_minimo_habilitacao_meses: '12' }

export default function Parametros() {
  const { dados, carregando, erro: erroLista, recarregar } = useCarregar(() => api.get('/parametros'), [])
  const [form, setForm] = useState(VAZIO)
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')
  const set = (campo) => (e) => setForm((f) => ({ ...f, [campo]: e.target.value }))

  async function salvar(e) {
    e.preventDefault()
    setErro('')
    setSucesso('')
    try {
      await api.post('/parametros', {
        ...form,
        idade_minima: Number(form.idade_minima),
        tempo_minimo_habilitacao_meses: Number(form.tempo_minimo_habilitacao_meses),
      })
      setSucesso('Nova versão ativa criada. A anterior virou histórico e as avaliações já feitas não mudam.')
      setForm(VAZIO)
      recarregar()
    } catch (ex) {
      setErro(ex.message)
    }
  }

  return (
    <>
      <PaginaTitulo titulo="Parâmetros de elegibilidade" subtitulo="Cada alteração cria uma nova versão ativa por categoria; as anteriores permanecem como histórico" />
      <div className="mb-4 space-y-2"><Alerta>{erro || erroLista}</Alerta><Alerta tipo="sucesso">{sucesso}</Alerta></div>
      <form onSubmit={salvar} className="cartao mb-5 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <h2 className="sm:col-span-2 lg:col-span-4">Nova versão de parâmetros</h2>
        <Campo rotulo="Categoria do veículo"><input className="campo" value={form.categoria_veiculo} onChange={set('categoria_veiculo')} placeholder="ECONOMICO" required /></Campo>
        <Campo rotulo="Categoria mínima da CNH"><input className="campo" value={form.categoria_cnh_exigida} onChange={set('categoria_cnh_exigida')} maxLength={5} required /></Campo>
        <Campo rotulo="Idade mínima (anos)"><input className="campo" type="number" min="0" value={form.idade_minima} onChange={set('idade_minima')} required /></Campo>
        <Campo rotulo="Tempo mínimo de habilitação (meses)"><input className="campo" type="number" min="0" value={form.tempo_minimo_habilitacao_meses} onChange={set('tempo_minimo_habilitacao_meses')} required /></Campo>
        <div className="sm:col-span-2 lg:col-span-4"><button className="btn btn-primario">Salvar nova versão</button></div>
      </form>
      <div className="cartao">
        {carregando && !dados ? <Carregando /> : (
          <table className="tabela">
            <thead><tr><th>Categoria</th><th>CNH mínima</th><th>Idade mínima</th><th>Habilitação mínima</th><th>Atualizado em</th><th>Versão</th></tr></thead>
            <tbody>
              {(dados ?? []).map((p) => (
                <tr key={p.id} className={p.ativo ? '' : 'text-slate-400'}>
                  <td className="font-medium">{p.categoria_veiculo}</td>
                  <td>{p.categoria_cnh_exigida}</td>
                  <td>{p.idade_minima} anos</td>
                  <td>{p.tempo_minimo_habilitacao_meses} meses</td>
                  <td>{dataHora(p.data_atualizacao)}</td>
                  <td><Badge valor={p.ativo ? 'ATIVO' : 'INATIVO'} rotulo={p.ativo ? 'Ativa' : 'Histórico'} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </>
  )
}
