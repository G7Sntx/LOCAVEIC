import { useState } from 'react'
import Alerta from '../components/Alerta'
import Campo from '../components/Campo'
import Carregando from '../components/Carregando'
import PaginaTitulo from '../components/PaginaTitulo'
import { useAuth } from '../context/AuthContext'
import { useCarregar } from '../hooks/useCarregar'
import { api } from '../services/api'
import { data, qs } from '../services/formato'

const CLIENTE_VAZIO = { nome: '', documento: '', telefone: '', email: '' }
const CONDUTOR_VAZIO = {
  nome: '',
  categoria_cnh: 'B',
  numero_registro_cnh: '',
  data_validade_cnh: '',
  data_primeira_habilitacao: '',
  data_nascimento: '',
}

export default function Clientes() {
  const { temPerfil } = useAuth()
  const podeEditar = temPerfil('ATENDENTE') // cadastro é exclusivo do atendente
  const [busca, setBusca] = useState('')
  const [selecionado, setSelecionado] = useState(null)
  const [cliente, setCliente] = useState(CLIENTE_VAZIO)
  const [clienteId, setClienteId] = useState(null)
  const [condutor, setCondutor] = useState(CONDUTOR_VAZIO)
  const [condutorId, setCondutorId] = useState(null)
  const [mostrarCliente, setMostrarCliente] = useState(false)
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')

  const clientes = useCarregar(() => api.get(`/clientes${qs({ busca })}`), [busca])
  const condutores = useCarregar(
    () => (selecionado ? api.get(`/condutores${qs({ cliente_id: selecionado.id })}`) : Promise.resolve([])),
    [selecionado?.id],
  )

  function avisar(mensagem) {
    setErro('')
    setSucesso(mensagem)
  }

  async function salvarCliente(e) {
    e.preventDefault()
    setErro('')
    setSucesso('')
    try {
      const corpo = { ...cliente, email: cliente.email || null }
      const salvo = clienteId ? await api.put(`/clientes/${clienteId}`, corpo) : await api.post('/clientes', corpo)
      avisar(`Cliente ${salvo.nome} salvo com sucesso.`)
      setCliente(CLIENTE_VAZIO)
      setClienteId(null)
      setMostrarCliente(false)
      setSelecionado(salvo)
      clientes.recarregar()
    } catch (ex) {
      setErro(ex.message)
    }
  }

  async function salvarCondutor(e) {
    e.preventDefault()
    setErro('')
    setSucesso('')
    try {
      const corpo = { ...condutor, cliente_id: selecionado.id }
      if (condutorId) await api.put(`/condutores/${condutorId}`, corpo)
      else await api.post('/condutores', corpo)
      avisar(`Condutor ${condutor.nome} salvo com sucesso.`)
      setCondutor(CONDUTOR_VAZIO)
      setCondutorId(null)
      condutores.recarregar()
    } catch (ex) {
      setErro(ex.message)
    }
  }

  function editarCliente(c) {
    setCliente({ nome: c.nome, documento: c.documento, telefone: c.telefone, email: c.email ?? '' })
    setClienteId(c.id)
    setMostrarCliente(true)
  }

  function editarCondutor(c) {
    setCondutor({
      nome: c.nome,
      categoria_cnh: c.categoria_cnh,
      numero_registro_cnh: c.numero_registro_cnh,
      data_validade_cnh: c.data_validade_cnh,
      data_primeira_habilitacao: c.data_primeira_habilitacao,
      data_nascimento: c.data_nascimento,
    })
    setCondutorId(c.id)
  }

  const set = (setter, campo) => (e) => setter((atual) => ({ ...atual, [campo]: e.target.value }))

  return (
    <>
      <PaginaTitulo titulo="Clientes e condutores" subtitulo="Cadastro de clientes e dos condutores habilitados a dirigir">
        {podeEditar && (
          <button className="btn btn-primario" onClick={() => { setCliente(CLIENTE_VAZIO); setClienteId(null); setMostrarCliente((v) => !v) }}>
            {mostrarCliente ? 'Fechar' : 'Novo cliente'}
          </button>
        )}
      </PaginaTitulo>
      <div className="mb-4 space-y-2">
        <Alerta>{erro}</Alerta>
        <Alerta tipo="sucesso">{sucesso}</Alerta>
      </div>

      {mostrarCliente && podeEditar && (
        <form onSubmit={salvarCliente} className="cartao mb-5 grid gap-4 sm:grid-cols-2">
          <h2 className="sm:col-span-2">{clienteId ? 'Editar cliente' : 'Novo cliente'}</h2>
          <Campo rotulo="Nome"><input className="campo" value={cliente.nome} onChange={set(setCliente, 'nome')} required /></Campo>
          <Campo rotulo="Documento (CPF/CNPJ)"><input className="campo" value={cliente.documento} onChange={set(setCliente, 'documento')} required /></Campo>
          <Campo rotulo="Telefone"><input className="campo" value={cliente.telefone} onChange={set(setCliente, 'telefone')} required /></Campo>
          <Campo rotulo="E-mail (opcional)"><input className="campo" type="email" value={cliente.email} onChange={set(setCliente, 'email')} /></Campo>
          <div className="sm:col-span-2"><button className="btn btn-primario">Salvar cliente</button></div>
        </form>
      )}

      <div className="grid gap-5 xl:grid-cols-2">
        <section className="cartao">
          <div className="mb-3 flex items-center justify-between gap-3">
            <h2>Clientes</h2>
            <input className="campo max-w-56" placeholder="Buscar por nome ou documento" value={busca} onChange={(e) => setBusca(e.target.value)} />
          </div>
          {clientes.carregando && !clientes.dados ? <Carregando /> : (
            <table className="tabela">
              <thead><tr><th>Nome</th><th>Documento</th><th>Telefone</th><th /></tr></thead>
              <tbody>
                {(clientes.dados ?? []).map((c) => (
                  <tr key={c.id} className={selecionado?.id === c.id ? 'bg-blue-50' : ''}>
                    <td className="font-medium">{c.nome}</td>
                    <td>{c.documento}</td>
                    <td>{c.telefone}</td>
                    <td className="space-x-2 text-right">
                      <button className="text-primaria hover:underline" onClick={() => setSelecionado(c)}>Condutores</button>
                      {podeEditar && <button className="text-slate-500 hover:underline" onClick={() => editarCliente(c)}>Editar</button>}
                    </td>
                  </tr>
                ))}
                {clientes.dados?.length === 0 && <tr><td colSpan="4" className="py-6 text-center text-slate-400">Nenhum cliente encontrado.</td></tr>}
              </tbody>
            </table>
          )}
        </section>

        <section className="cartao">
          <h2 className="mb-3">{selecionado ? `Condutores de ${selecionado.nome}` : 'Condutores'}</h2>
          {!selecionado ? (
            <p className="text-sm text-slate-400">Selecione um cliente para ver e cadastrar condutores.</p>
          ) : (
            <>
              <table className="tabela mb-5">
                <thead><tr><th>Nome</th><th>CNH</th><th>Validade</th><th>1ª habilitação</th><th /></tr></thead>
                <tbody>
                  {(condutores.dados ?? []).map((c) => (
                    <tr key={c.id}>
                      <td className="font-medium">{c.nome}</td>
                      <td>{c.categoria_cnh} · {c.numero_registro_cnh}</td>
                      <td>{data(c.data_validade_cnh)}</td>
                      <td>{data(c.data_primeira_habilitacao)}</td>
                      <td className="text-right">{podeEditar && <button className="text-slate-500 hover:underline" onClick={() => editarCondutor(c)}>Editar</button>}</td>
                    </tr>
                  ))}
                  {condutores.dados?.length === 0 && <tr><td colSpan="5" className="py-4 text-center text-slate-400">Nenhum condutor cadastrado.</td></tr>}
                </tbody>
              </table>

              {podeEditar && (
                <form onSubmit={salvarCondutor} className="grid gap-4 border-t border-slate-100 pt-4 sm:grid-cols-2">
                  <h3 className="font-bold sm:col-span-2">{condutorId ? 'Editar condutor' : 'Novo condutor'}</h3>
                  <Campo rotulo="Nome completo" className="sm:col-span-2"><input className="campo" value={condutor.nome} onChange={set(setCondutor, 'nome')} required /></Campo>
                  <Campo rotulo="Categoria da CNH"><input className="campo" value={condutor.categoria_cnh} onChange={set(setCondutor, 'categoria_cnh')} maxLength={5} required /></Campo>
                  <Campo rotulo="Nº de registro da CNH"><input className="campo" value={condutor.numero_registro_cnh} onChange={set(setCondutor, 'numero_registro_cnh')} required /></Campo>
                  <Campo rotulo="Validade da CNH"><input className="campo" type="date" value={condutor.data_validade_cnh} onChange={set(setCondutor, 'data_validade_cnh')} required /></Campo>
                  <Campo rotulo="Primeira habilitação"><input className="campo" type="date" value={condutor.data_primeira_habilitacao} onChange={set(setCondutor, 'data_primeira_habilitacao')} required /></Campo>
                  <Campo rotulo="Data de nascimento"><input className="campo" type="date" value={condutor.data_nascimento} onChange={set(setCondutor, 'data_nascimento')} required /></Campo>
                  <div className="flex gap-2 sm:col-span-2">
                    <button className="btn btn-primario">Salvar condutor</button>
                    {condutorId && <button type="button" className="btn btn-secundario" onClick={() => { setCondutor(CONDUTOR_VAZIO); setCondutorId(null) }}>Cancelar edição</button>}
                  </div>
                </form>
              )}
            </>
          )}
        </section>
      </div>
    </>
  )
}
