import { brParaIso, diasEntre, type DataBr, type DataIso } from '../../shared/lib/datas'
import { Card } from '../../shared/ui/Card'
import { Chip } from '../../shared/ui/Chip'
import { NivelChip } from '../../shared/ui/NivelChip'
import { AvaliacaoBotoes } from './AvaliacaoBotoes'
import type { TopicoPontuado } from './types'

interface RankingCardProps {
  item: TopicoPontuado
  posicao: number
  /** Data de referência do ranking: "dias até a prova" é contado a partir dela, não de hoje. */
  dataReferencia: DataIso
}

function rotuloProva(dias: number): string {
  if (dias < 0) return 'PROVA PASSOU'
  if (dias === 0) return 'PROVA HOJE'
  return `PROVA ${dias}d`
}

/** Mesmo vocabulário do assistente ("visto há X dias"), para dar para conferir a explicação. */
function rotuloVisto(dias: number, dataBr: DataBr): string {
  // Negativo: a data de referência escolhida é anterior à última revisão.
  if (dias < 0) return `visto em ${dataBr}`
  if (dias === 0) return 'visto hoje'
  return `visto há ${dias} ${dias === 1 ? 'dia' : 'dias'}`
}

export function RankingCard({ item, posicao, dataReferencia }: RankingCardProps) {
  const { topico, score } = item
  const { materia } = topico
  const diasProva = materia.data_prova ? diasEntre(dataReferencia, brParaIso(materia.data_prova)) : null
  const diasVisto = diasEntre(brParaIso(topico.ultima_vez_visto), dataReferencia)

  return (
    <Card className="ranking-card">
      <div className="ranking-card__topo">
        <span className="ranking-card__posicao">#{posicao}</span>
        <div className="ranking-card__info">
          <h3 className="ranking-card__nome">{topico.nome}</h3>
          <div className="ranking-card__chips">
            <NivelChip nivel={topico.nivel} />
            <Chip>{materia.nome}</Chip>
            {diasProva !== null && (
              <Chip fundo="var(--prova)" cor="var(--prova-texto)" title={`Prova em ${materia.data_prova}`}>
                {rotuloProva(diasProva)}
              </Chip>
            )}
          </div>
          <p className="ranking-card__detalhes">
            <span title={`Última vez visto em ${topico.ultima_vez_visto}`}>
              {rotuloVisto(diasVisto, topico.ultima_vez_visto)}
            </span>
            {' · '}
            <span>dificuldade {topico.dificuldade.toFixed(2)}</span>
          </p>
        </div>
        <div className="ranking-card__score">
          {score.toFixed(2)}
          <small>SCORE</small>
        </div>
      </div>
      <AvaliacaoBotoes />
    </Card>
  )
}
