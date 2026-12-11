import { useCallback, useEffect, useState } from 'react'

/**
 * Executa uma função assíncrona de leitura quando as dependências mudam.
 * Devolve { dados, carregando, erro, recarregar }.
 */
export function useCarregar(buscar, dependencias = []) {
  const [dados, setDados] = useState(null)
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState('')

  const executar = useCallback(async () => {
    setCarregando(true)
    setErro('')
    try {
      setDados(await buscar())
    } catch (e) {
      setErro(e.message)
    } finally {
      setCarregando(false)
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, dependencias)

  useEffect(() => {
    executar()
  }, [executar])

  return { dados, carregando, erro, recarregar: executar }
}
