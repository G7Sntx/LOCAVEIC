/** Rótulo cinza + controle de formulário. */
export default function Campo({ rotulo, ajuda, children, className = '' }) {
  return (
    <label className={`block ${className}`}>
      <span className="rotulo">{rotulo}</span>
      {children}
      {ajuda && <span className="mt-1 block text-xs text-slate-400">{ajuda}</span>}
    </label>
  )
}
