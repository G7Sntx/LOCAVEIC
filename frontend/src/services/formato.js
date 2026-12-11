// Funções de apresentação: moeda, datas, rótulos e cores de situação.

export function moeda(valor) {
  const numero = Number(valor ?? 0)
  return numero.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })
}

/** Aceita "2026-12-08" (sem fuso) ou data e hora ISO. */
export function data(iso) {
  if (!iso) return '-'
  const soData = /^(\d{4})-(\d{2})-(\d{2})$/.exec(iso)
  if (soData) return `${soData[3]}/${soData[2]}/${soData[1]}`
  return new Date(iso).toLocaleDateString('pt-BR')
}

export function dataHora(iso) {
  if (!iso) return '-'
  return new Date(iso).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' })
}

/** Monta a query string ignorando valores vazios. */
export function qs(parametros = {}) {
  const partes = Object.entries(parametros)
    .filter(([, valor]) => valor !== undefined && valor !== null && valor !== '')
    .map(([chave, valor]) => `${encodeURIComponent(chave)}=${encodeURIComponent(valor)}`)
  return partes.length ? `?${partes.join('&')}` : ''
}

const CORES = {
  verde: 'bg-green-100 text-green-800',
  ambar: 'bg-amber-100 text-amber-800',
  laranja: 'bg-orange-100 text-orange-800',
  vermelho: 'bg-red-100 text-red-800',
  azul: 'bg-blue-100 text-blue-800',
  cinza: 'bg-slate-100 text-slate-700',
}

// Cores semânticas do Quadro 2 do relatório
const SITUACOES = {
  PENDENTE: ['Pendente', 'ambar'],
  PENDENTE_AVALIACAO: ['Pendente de avaliação', 'ambar'],
  APROVADO: ['Aprovado', 'verde'],
  APROVADA: ['Aprovada', 'verde'],
  GERADA: ['Gerada', 'verde'],
  CONFIRMADO: ['Confirmado', 'verde'],
  ATIVO: ['Ativo', 'verde'],
  DISPONIVEL: ['Disponível', 'verde'],
  REPROVADO: ['Reprovado', 'vermelho'],
  CANCELADO: ['Cancelado', 'vermelho'],
  INATIVO: ['Inativo', 'cinza'],
  CONVERTIDO: ['Convertido', 'azul'],
  FINALIZADO: ['Finalizado', 'azul'],
  ALUGADO: ['Alugado', 'azul'],
  EXPIRADO: ['Expirado', 'cinza'],
  EM_MANUTENCAO: ['Em manutenção', 'laranja'],
  AVARIA: ['Avaria', 'laranja'],
  KM_EXCEDENTE: ['Km excedente', 'laranja'],
  COMBUSTIVEL: ['Combustível', 'laranja'],
  RETIRADA: ['Retirada', 'azul'],
  DEVOLUCAO: ['Devolução', 'azul'],
}

export function situacao(valor) {
  const [rotulo, cor] = SITUACOES[valor] ?? [valor ?? '-', 'cinza']
  return { rotulo, classes: CORES[cor] }
}

export const PERFIS = {
  ATENDENTE: 'Atendente',
  GESTOR: 'Gestor',
  ADMINISTRADOR: 'Administrador',
}

export const NIVEIS_COMBUSTIVEL = ['VAZIO', '1/4', '1/2', '3/4', 'CHEIO']

export const STATUS_VEICULO = ['DISPONIVEL', 'ALUGADO', 'EM_MANUTENCAO']
