import { useEffect, useState } from 'react'
import { api } from '../services/api'

/** Foto protegida: baixa com o token de sessão e exibe via URL local. */
export default function FotoVistoria({ url, className = 'h-20 w-28' }) {
  const [src, setSrc] = useState(null)
  const [falhou, setFalhou] = useState(false)

  useEffect(() => {
    let cancelado = false
    let objeto = null
    api
      .blobUrl(url)
      .then((u) => {
        objeto = u
        if (!cancelado) setSrc(u)
      })
      .catch(() => !cancelado && setFalhou(true))
    return () => {
      cancelado = true
      if (objeto) URL.revokeObjectURL(objeto)
    }
  }, [url])

  if (falhou) return <div className={`${className} flex items-center justify-center rounded-lg bg-slate-100 text-xs text-slate-400`}>sem imagem</div>
  if (!src) return <div className={`${className} animate-pulse rounded-lg bg-slate-100`} />
  return (
    <a href={src} target="_blank" rel="noreferrer">
      <img src={src} alt="Foto da vistoria" className={`${className} rounded-lg object-cover ring-1 ring-slate-200`} />
    </a>
  )
}
