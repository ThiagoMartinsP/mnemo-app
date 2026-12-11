import { ApiError } from './errors'

/**
 * Formato da resposta esperada. Quase tudo no back é JSON, mas GET /assistente/plano
 * devolve texto puro (produces = "text/plain"). O formato decide duas coisas:
 *  - o header Accept: é a negociação de conteúdo. Se ele não for compatível com o
 *    "produces" do endpoint, o Spring recusa com 406 Not Acceptable;
 *  - a leitura do corpo: JSON.parse em uma frase comum lançaria SyntaxError.
 */
type Formato = 'json' | 'texto'

const ACCEPT: Record<Formato, string> = {
  json: 'application/json',
  texto: 'text/plain',
}

/**
 * Wrapper fino sobre fetch. Responsabilidades:
 *  - serializar/desserializar JSON (ou devolver o texto cru, no formato 'texto');
 *  - transformar status fora de 2xx em ApiError (fetch, sozinho, só rejeita
 *    em falha de rede; um 500 "resolve" normalmente);
 *  - usar URLs relativas: em dev o proxy do Vite encaminha para o Spring.
 */
async function request<T>(path: string, init?: RequestInit, formato: Formato = 'json'): Promise<T> {
  const res = await fetch(path, {
    ...init,
    headers: {
      Accept: ACCEPT[formato],
      ...(init?.body !== undefined ? { 'Content-Type': 'application/json' } : {}),
      ...init?.headers,
    },
  })

  const texto = await res.text()
  const corpo: unknown = formato === 'texto' ? texto : texto ? JSON.parse(texto) : undefined

  if (!res.ok) throw new ApiError(res.status, corpo)
  return corpo as T
}

export const api = {
  get: <T>(path: string) => request<T>(path),
  /** GET de endpoint que responde text/plain. Devolve o corpo como string, sem parse. */
  getTexto: (path: string) => request<string>(path, undefined, 'texto'),
  post: <T>(path: string, body?: unknown) =>
    request<T>(path, {
      method: 'POST',
      body: body === undefined ? undefined : JSON.stringify(body),
    }),
}
