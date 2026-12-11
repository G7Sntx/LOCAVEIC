import { useState } from 'react'
import { api } from '../services/api'
import Alerta from './Alerta'
import FotoVistoria from './FotoVistoria'

/** Envia as fotos assim que são escolhidas e devolve a lista de URLs ao formulário. */
export default function FotosUpload({ fotos, onChange, maximo = 10 }) {
  const [enviando, setEnviando] = useState(false)
  const [erro, setErro] = useState('')

  async function escolher(evento) {
    const arquivos = Array.from(evento.target.files ?? [])
    evento.target.value = ''
    if (arquivos.length === 0) return
    if (fotos.length + arquivos.length > maximo) {
      setErro(`Envie no máximo ${maximo} fotos por vistoria.`)
      return
    }
    setErro('')
    setEnviando(true)
    try {
      const novas = []
      for (const arquivo of arquivos) {
        const { url } = await api.upload(arquivo)
        novas.push(url)
      }
      onChange([...fotos, ...novas])
    } catch (e) {
      setErro(e.message)
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="space-y-3">
      <div className="flex flex-wrap gap-3">
        {fotos.map((url) => (
          <div key={url} className="relative">
            <FotoVistoria url={url} />
            <button
              type="button"
              onClick={() => onChange(fotos.filter((f) => f !== url))}
              className="absolute -right-2 -top-2 h-6 w-6 rounded-full bg-red-600 text-xs font-bold text-white"
              aria-label="Remover foto"
            >
              ×
            </button>
          </div>
        ))}
      </div>
      <input type="file" accept="image/jpeg,image/png,image/webp" multiple onChange={escolher} disabled={enviando} className="text-sm" />
      {enviando && <p className="text-xs text-slate-500">Enviando fotos...</p>}
      <Alerta>{erro}</Alerta>
    </div>
  )
}
