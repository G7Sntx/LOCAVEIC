import { situacao } from '../services/formato'

/** Etiqueta colorida de situação (Aprovado, Pendente, Em manutenção...). */
export default function Badge({ valor, rotulo }) {
  const { rotulo: padrao, classes } = situacao(valor)
  return (
    <span className={`inline-block whitespace-nowrap rounded-full px-2.5 py-0.5 text-xs font-semibold ${classes}`}>
      {rotulo ?? padrao}
    </span>
  )
}
