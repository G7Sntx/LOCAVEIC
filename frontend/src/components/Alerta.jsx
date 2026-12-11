const ESTILOS = {
  erro: 'border-red-200 bg-red-50 text-red-800',
  sucesso: 'border-green-200 bg-green-50 text-green-800',
  aviso: 'border-amber-200 bg-amber-50 text-amber-800',
  info: 'border-blue-200 bg-blue-50 text-blue-800',
}

/** Caixa de mensagem. Mensagens de rejeição e validação aparecem aqui, em vermelho (Usabilidade.NF-04). */
export default function Alerta({ tipo = 'erro', children }) {
  if (!children) return null
  return (
    <div role={tipo === 'erro' ? 'alert' : 'status'} className={`rounded-lg border px-4 py-3 text-sm ${ESTILOS[tipo]}`}>
      {children}
    </div>
  )
}
