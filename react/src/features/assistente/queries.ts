import { useMutation } from '@tanstack/react-query'
import { buscarPlano } from './api'

/**
 * Por que useMutation, se a requisição é um GET?
 *
 * useQuery serve para dado de servidor que deve ficar SINCRONIZADO sozinho: ele
 * dispara ao montar o componente, ao trocar a chave (a data), ao voltar o foco
 * para a aba e ao ser invalidado. Para o assistente isso seria ruim: cada chamada
 * ao Gemini é lenta e paga, e só deve acontecer quando o usuário clicar.
 *
 * useMutation só roda quando alguém chama mutate(). Ele ainda dá isPending,
 * isError e data, sem guardar nada no cache global. `variables` guarda a data
 * enviada no último mutate, o que permite saber de que dia é a explicação.
 */
export function usePlanoAssistente() {
  return useMutation({ mutationFn: buscarPlano })
}
