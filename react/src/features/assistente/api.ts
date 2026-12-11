import { api } from '../../shared/api/client'
import type { DataIso } from '../../shared/lib/datas'

/**
 * GET /assistente/plano?date=YYYY-MM-DD. O back monta o ranking da data, manda os
 * 2 primeiros para o Gemini e devolve a explicação em texto puro (não é JSON).
 */
export function buscarPlano(data: DataIso): Promise<string> {
  const params = new URLSearchParams({ date: data })
  return api.getTexto(`/assistente/plano?${params}`)
}
