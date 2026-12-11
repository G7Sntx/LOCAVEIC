import { useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import Alerta from '../components/Alerta'
import Badge from '../components/Badge'
import Campo from '../components/Campo'
import Carregando from '../components/Carregando'
import FotosUpload from '../components/FotosUpload'
import PaginaTitulo from '../components/PaginaTitulo'
import { useAuth } from '../context/AuthContext'
import { useCarregar } from '../hooks/useCarregar'
import { api } from '../services/api'
import { NIVEIS_COMBUSTIVEL, moeda } from '../services/formato'

export default function VistoriaForm() {
  const [params] = useSearchParams()
  const contratoId = params.get('contrato')
  const tipo = params.get('tipo') === 'DEVOLUCAO' ? 'DEVOLUCAO' : 'RETIRADA'
  const { temPerfil } = useAuth()
  const contrato = useCarregar(() => api.get(`/contratos/${contratoId}`), [contratoId])
  const filiais = useCarregar(() => api.get('/filiais?apenas_ativas=true'), [])

  const [form, setForm] = useState({ quilometragem: '', nivel_combustivel: 'CHEIO', observacoes_avarias: '', filial_devolucao_efetiva_id: '' })
  const [fotos, setFotos] = useState([])
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)
  const [resultado, setResultado] = useState(null)
  const set = (campo) => (e) => setForm((atual) => ({ ...atual, [campo]: e.target.value }))

  if (!temPerfil('ATENDENTE')) return <Alerta>Somente o atendente registra vistorias.</Alerta>
  if (contrato.carregando && !contrato.dados) return <Carregando />
  if (contrato.erro) return <Alerta>{contrato.erro}</Alerta>
  const c = contrato.dados
  const devolucao = tipo === 'DEVOLUCAO'

  async function enviar(e) {
    e.preventDefault()
    setErro('')
    setEnviando(true)
    try {
      const corpo = {
        contrato_id: c.id,
        tipo,
        quilometragem: Number(form.quilometragem),
        nivel_combustivel: form.nivel_combustivel,
        observacoes_avarias: form.observacoes_avarias || null,
        filial_devolucao_efetiva_id: devolucao ? Number(form.filial_devolucao_efetiva_id) : null,
        fotos,
      }
      setResultado(await api.post('/vistorias', corpo))
    } catch (ex) {
      setErro(ex.message)
    } finally {
      setEnviando(false)
    }
  }

  if (resultado) {
    return (
      <>
        <PaginaTitulo titulo={`Vistoria de ${devolucao ? 'devolução' : 'retirada'} registrada`} subtitulo={`Contrato #${c.id} · ${c.veiculo_placa}`} />
        <div className="cartao space-y-4">
          <Alerta tipo="sucesso">Vistoria salva. Ela não poderá mais ser editada nem excluída.</Alerta>
          <div className="flex flex-wrap gap-4 text-sm">
            <span>Veículo: <Badge valor={resultado.status_veiculo} /></span>
            <span>Contrato: <Badge valor={resultado.status_contrato} /></span>
          </div>
          {devolucao && (
            <div>
              <h2 className="mb-2">Divergências em relação à retirada</h2>
              {resultado.divergencias.length === 0 ? <p className="text-sm text-green-700">Nenhuma divergência encontrada.</p> : (
                <ul className="space-y-2">
                  {resultado.divergencias.map((d) => (
                    <li key={d.tipo} className="flex flex-wrap items-center gap-3 rounded-lg bg-orange-50 px-3 py-2 text-sm">
                      <Badge valor={d.tipo} />
                      <span>{d.descricao}</span>
                      <span className="font-semibold">
                        {d.tipo === 'AVARIA' ? 'Valor a ser avaliado pelo gestor' : d.gera_cobranca ? moeda(d.valor) : 'Sem cobrança parametrizada'}
                      </span>
                    </li>
                  ))}
                </ul>
              )}
              {resultado.status_veiculo === 'EM_MANUTENCAO' && <p className="mt-2 text-sm text-orange-700">Avaria pendente: o veículo foi enviado para manutenção.</p>}
            </div>
          )}
          <Link to={`/contratos/${c.id}`} className="btn btn-primario">Voltar ao contrato</Link>
        </div>
      </>
    )
  }

  return (
    <>
      <PaginaTitulo titulo={`Vistoria de ${devolucao ? 'devolução' : 'retirada'}`} subtitulo={`Contrato #${c.id} · ${c.veiculo_placa} · ${c.veiculo_modelo}`}>
        <Link to={`/contratos/${c.id}`} className="btn btn-secundario">Cancelar</Link>
      </PaginaTitulo>
      <form onSubmit={enviar} className="cartao grid gap-4 sm:grid-cols-2">
        <div className="sm:col-span-2"><Alerta>{erro}</Alerta></div>
        <Campo rotulo="Quilometragem (km)">
          <input className="campo" type="number" min="0" value={form.quilometragem} onChange={set('quilometragem')} required />
        </Campo>
        <Campo rotulo="Nível de combustível">
          <select className="campo" value={form.nivel_combustivel} onChange={set('nivel_combustivel')}>
            {NIVEIS_COMBUSTIVEL.map((n) => <option key={n} value={n}>{n}</option>)}
          </select>
        </Campo>
        {devolucao && (
          <Campo rotulo="Filial em que o veículo foi devolvido" className="sm:col-span-2" ajuda={`Prevista no contrato: ${c.filial_devolucao_nome}`}>
            <select className="campo" value={form.filial_devolucao_efetiva_id} onChange={set('filial_devolucao_efetiva_id')} required>
              <option value="">Selecione</option>
              {(filiais.dados ?? []).map((f) => <option key={f.id} value={f.id}>{f.nome}</option>)}
            </select>
          </Campo>
        )}
        <Campo rotulo="Avarias observadas (opcional)" className="sm:col-span-2" ajuda={devolucao ? 'Descreva apenas o que aparece na devolução; avaria nova vai para avaliação do gestor.' : undefined}>
          <textarea className="campo" rows="3" maxLength={2000} value={form.observacoes_avarias} onChange={set('observacoes_avarias')} />
        </Campo>
        <div className="sm:col-span-2">
          <span className="rotulo">Fotos do veículo (de 1 a 10)</span>
          <FotosUpload fotos={fotos} onChange={setFotos} />
        </div>
        <div className="sm:col-span-2">
          <button className="btn btn-primario" disabled={enviando || fotos.length === 0}>{enviando ? 'Salvando...' : 'Salvar vistoria'}</button>
          <p className="mt-2 text-xs text-slate-400">Depois de salva, a vistoria não pode ser alterada.</p>
        </div>
      </form>
    </>
  )
}
