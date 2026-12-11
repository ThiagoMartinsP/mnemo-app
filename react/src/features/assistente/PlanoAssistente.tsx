import { ApiError, mensagemAmigavel } from '../../shared/api/errors'
import { isoParaBr, type DataIso } from '../../shared/lib/datas'
import { Button } from '../../shared/ui/Button'
import { Card } from '../../shared/ui/Card'
import { usePlanoAssistente } from './queries'

function mensagemDeErro(erro: unknown): string {
  // 503 é o que o back devolve quando a chamada ao Gemini falha (chave, cota, rede).
  // A mensagem genérica ("confira os campos") não faz sentido aqui: não há campos.
  if (erro instanceof ApiError && erro.status === 503) {
    return 'O assistente está indisponível agora. Tente de novo em instantes.'
  }
  return mensagemAmigavel(erro)
}

export function PlanoAssistente({ data }: { data: DataIso }) {
  const plano = usePlanoAssistente()
  // A explicação vale só para a data em que foi pedida. Se o usuário trocar a data,
  // ela sai da tela em vez de explicar um ranking que não é o que está sendo exibido.
  const ehDaDataAtual = plano.variables === data

  let corpo
  if (plano.isPending) {
    corpo = <p className="assistente__dica">Gerando explicação…</p>
  } else if (!ehDaDataAtual) {
    corpo = (
      <p className="assistente__dica">
        Clique em "Explicar ranking" para o assistente explicar por que os dois primeiros tópicos de {isoParaBr(data)}{' '}
        estão no topo.
      </p>
    )
  } else if (plano.isError) {
    corpo = <p className="assistente__erro">{mensagemDeErro(plano.error)}</p>
  } else {
    // {texto} entra como nó de texto: o React escapa < e >, como o textContent do console.
    // A saída do LLM não é confiável, então nunca dangerouslySetInnerHTML aqui.
    corpo = <p className="assistente__texto">{plano.data}</p>
  }

  return (
    <Card className="assistente">
      <div className="assistente__topo">
        <h2>Assistente</h2>
        {/* disabled durante a chamada: um clique duplo não gera duas chamadas pagas. */}
        <Button type="button" variante="secundario" onClick={() => plano.mutate(data)} disabled={plano.isPending}>
          {plano.isPending ? 'Gerando…' : 'Explicar ranking'}
        </Button>
      </div>
      {/* aria-live: leitores de tela anunciam a explicação quando ela chega. */}
      <div className="assistente__corpo" aria-live="polite">
        {corpo}
      </div>
    </Card>
  )
}
