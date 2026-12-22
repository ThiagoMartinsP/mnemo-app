# MNEMO — Guia rápido para novos chats

> Leia isto primeiro. Resumo do projeto, da arquitetura e do estado atual da implementação.
> A fonte de verdade das **regras do algoritmo** é o `SPECS.md` (seções citadas como §N abaixo).

## O que é

Planejador de estudos com repetição espaçada. O usuário cadastra **matérias**
(com data de prova opcional) e **tópicos**; o sistema calcula um **score** por tópico e gera
um ranking do que estudar hoje. Unidade de estudo = bloco de 45+ min, não flashcard.
Um **assistente (LLM)** explica em linguagem natural por que os primeiros do ranking estão no topo.

Escopo do roadmap: Parte 1 = núcleo do algoritmo (spec fechada), Parte 2 = API/banco
(em andamento), Parte 3 = front-end React (em andamento; ver "Fatias").

## Stack

- Repositório: https://github.com/ThiagoMartinsP/mnemo-app — branch `main`.
  **Monorepo**: `spring-boot/` (back-end) e `react/` (front-end).
- **Back-end**: Java 21, Spring Boot **4.0.8** (starters `webmvc`, `data-jpa`, `validation`,
  `h2console`) + SDK `com.google.genai:google-genai` 2.6.0 (Gemini).
  Maven wrapper, rodando de dentro de `spring-boot/`: `./mvnw spring-boot:run` · `./mvnw test`
  (no Windows: `mvnw.cmd`). Sobe na porta 8080.
- **Variável de ambiente obrigatória `GOOGLE_API_KEY`**: `application.properties` tem
  `gemini.api-key=${GOOGLE_API_KEY}`. Sem ela o placeholder não resolve e o contexto do Spring
  não sobe (nem a aplicação, nem o teste `contextLoads`). Modelo: `gemini.model=gemini-3.5-flash-lite`.
- **Front-end** (`react/`): Vite 8 + React 19 + TypeScript 7, React Router 8, TanStack Query 5,
  lint com `oxlint`. `npm run dev` sobe na porta 5173.
- **Console de testes provisório**: `spring-boot/src/main/resources/static/index.html` (HTML puro,
  servido pelo próprio Spring em `http://localhost:8080/`, mesma origem → sem CORS). Cobre
  GET/POST de matéria e tópico, ranking, assistente e seed.

### Banco de dados

```properties
spring.datasource.url=jdbc:h2:file:./data/mnemo
spring.datasource.username=sa
spring.jpa.hibernate.ddl-auto=update
```

- H2 embarcado em **modo arquivo**: os dados **persistem entre restarts** em `data/mnemo.mv.db`.
- O caminho `./data` é relativo ao diretório de trabalho da JVM. Rodando de `spring-boot/`, o
  arquivo é `spring-boot/data/mnemo.mv.db`. Rodar de outra pasta (ex.: IDE com a raiz como
  working dir) cria **outro banco, vazio**. Existe um `data/mnemo.mv.db` antigo na raiz do repo
  que veio disso. `data/` está no `.gitignore`.
- `ddl-auto=update`: ao subir, o Hibernate cria tabelas/colunas que faltam e nunca apaga dados.
  Também nunca remove colunas nem muda tipos: renomear um campo deixa a coluna antiga na tabela.
- Não há seed automático (sem `data.sql` nem `CommandLineRunner`). Para popular, chame
  `POST /test/seedDataBase`: ele é **idempotente** e não faz nada se já existir algum tópico.
- Para zerar: parar a aplicação e apagar `spring-boot/data/mnemo.mv.db`.

### Comunicação front ↔ back

- Em dev o front usa URLs relativas e o **proxy do Vite** (`react/vite.config.ts`) encaminha
  para `localhost:8080`, por isso não há CORS. As regras são regex:
  `^/(materia|topico|ranking|assistente)([/?].*)?$` e `^/test/`. A regex existe para que rotas
  do front como `/topicos` não sejam mandadas ao Spring.
- **`/sessao` ainda não está no proxy**: incluir quando o front passar a chamar esse endpoint.
- Cliente HTTP: `react/src/shared/api/client.ts` (wrapper de `fetch`; status fora de 2xx vira
  `ApiError`; formato `'texto'` para o endpoint `text/plain` do assistente, com `Accept`
  correspondente para evitar 406).
- Datas no front: `react/src/shared/lib/datas.ts` é o ponto único de conversão
  ISO (`YYYY-MM-DD`) ↔ BR (`dd/MM/yyyy`), sem passar por `new Date(iso)` (bug de fuso).

## Estrutura do back-end (`spring-boot/src/main/java/mnemo/app`)

| Camada | Arquivo | Papel |
|---|---|---|
| entities | `Materia` | `id`, `nome` (not null), `dataProva` (nullable; a prova vive na matéria, §1), `@OneToMany topicos` (sem getter → não sai no JSON) |
| entities | `Topico` | `id`, `nome` (coluna `name`), `ultimaVezVisto` (not null), `nivel`, `dificuldade`, `@ManyToOne materia` (not null) |
| entities | `Sessao` | `id`, `dia` (not null), `avaliacao` (`double` ∈ [0, 1], usada direto como alvo da EMA), `duracao` (`LocalTime`, nullable), `@ManyToOne topico` (`topico_id`) |
| dto | `TopicoPontuado` | `record (Topico topico, double score)` — item do ranking |
| repository | `MateriaRepository`, `TopicoRepository`, `SessaoRepository` | `JpaRepository` puros |
| services | `CalculadoraDeScore` | classe estática final com a fórmula do score (§5) |
| services | `CalculadoraDeDificuldade` | classe estática final, EMA `α = 0.12` (§5.2); lança `IllegalArgumentException` para valores fora de [0, 1] ou `NaN` |
| services | `RankingService` | carrega todos os tópicos, pontua e ordena desc |
| services | `MateriaService` | criar, listar, buscarPorId, editar |
| services | `TopicoService` | criar, listar, buscarPorId, editar (valida a matéria; **não altera `nivel`**, de propósito) |
| services | `SessaoService` | criar (atualiza `dificuldade` do tópico via EMA e salva a sessão), listarTodas, buscarPorId, editar (valida o tópico) |
| services | `AssistenteGeminiService` | pega os 2 primeiros do ranking, monta um texto com os números de cada um e envia ao Gemini com uma *system instruction* fixa; falha na chamada → 503 |
| services | `TestsService` | seed provisório e idempotente (4 matérias, 10 tópicos com cenários da spec) |
| controller | `MateriaController` | `POST /materia`, `GET /materia`, `PUT /materia/{id}` |
| controller | `TopicoController` | `POST /topico`, `GET /topico`, `PUT /topico/{id}` |
| controller | `SessaoController` | `POST /sessao`, `GET /sessao`, `PUT /sessao/{id}` |
| controller | `RankingController` | `GET /ranking?date=YYYY-MM-DD` (padrão: hoje) |
| controller | `AssistenteController` | `GET /assistente/plano?date=YYYY-MM-DD` → `text/plain` (padrão: hoje) |
| controller | `TestsController` | `POST /test/seedDataBase` (provisório) |

Testes (`spring-boot/src/test/java/mnemo/app`): `AppApplicationTests` (`contextLoads`, exige
`GOOGLE_API_KEY`), `CalculadoraDeDificuldadeTests` (10 casos: intervalo, direção, `NaN`),
`SessaoServiceTests` (1 caso com Mockito: criar sessão aplica a EMA no tópico).

Convenções de código:
- Injeção via construtor (sem `@Autowired`), nomes de domínio em português.
- Erros: o service lança `NoSuchElementException` (→ controller devolve 404) ou
  `IllegalArgumentException` (→ 400), convertidas em `ResponseStatusException` com try/catch em
  cada controller. Não há `@RestControllerAdvice`.
- JSON: datas de `Materia` e `Topico` no formato `dd/MM/yyyy`; campos compostos em snake_case via
  `@JsonProperty` (`data_prova`, `ultima_vez_visto`). Query params `date` são ISO (`YYYY-MM-DD`).
  `Sessao.dia` não tem `@JsonFormat`, então trafega em ISO.
- Commits em português no estilo Conventional Commits (`feat:`, `refactor:`, `test:`).

Exemplo de payloads:
```json
POST /materia  { "nome": "Cálculo 3", "data_prova": "20/10/2026" }
POST /topico   { "nome": "Integrais de linha", "ultima_vez_visto": "24/09/2026",
                 "nivel": 0, "dificuldade": 0.5, "materia": { "id": 1 } }
POST /sessao   { "dia": "2026-12-11", "avaliacao": 1.0, "duracao": "00:45:00",
                 "topico": { "id": 1 } }
```

## Estrutura do front-end (`react/src`)

| Pasta | Conteúdo |
|---|---|
| `app/` | `main.tsx`, `providers.tsx` (`QueryClient`: `staleTime` 30 s, `retry` 1; Devtools em dev), `router.tsx`, `App.tsx` (layout com nav e botão de seed só em dev) |
| `pages/` | `HojePage` (ranking + assistente; data na URL `?data=AAAA-MM-DD`), `MateriasPage`, `TopicosPage` |
| `features/<domínio>/` | `api.ts` (chamadas HTTP), `queries.ts` (hooks do TanStack Query), componentes e `types.ts`. Domínios: `materias`, `topicos`, `ranking`, `assistente`, `seed` |
| `shared/` | `api/` (client + erros), `lib/datas.ts`, `ui/` (Button, Card, Chip, Field, Estados, Logo, NivelChip), `styles/` (tokens + global) |

- O assistente usa `useMutation` mesmo sendo GET: a chamada ao LLM é lenta e paga, então só roda
  no clique, e nunca ao montar, focar a aba ou trocar a data.
- A saída do LLM é renderizada como nó de texto (nunca `dangerouslySetInnerHTML`).

## O algoritmo em uma tela (detalhes: SPECS.md §5)

```
score              = pressão × g(dif) × h(diasAtéProva)
pressão            = diasDesde(ultimaVezVisto) ÷ (INTERVALOS[nivel] × f(dif))   // ilimitada
INTERVALOS         = {1, 3, 6, 12, 24}          // nivel ∈ [0, 4], não passa do topo
f(d) = 1 + 0.6·(0.5 − d)   // desce com a dificuldade (encurta intervalo)
g(d) = 1 + 0.6·(d − 0.5)   // sobe com a dificuldade (multiplica score)
h    = 1 + (C − 1)·t²,  t = clamp((12 − dias)/12, 0, 1),  C = 3 ;  sem prova → h = 1
```

- Dificuldade ∈ [0, 1], neutro 0.5; atualizada por EMA `α = 0.12`, alvos tranquilo→0,
  com esforço→0.5, esqueci→1 (§5.2).
- Avaliação pós-sessão: **Tranquilo** sobe 1 nível · **Com esforço** mantém · **Esqueci** reseta para 0 (§2.3).
- Alocação diária: usuário informa horas livres; piso de 45 min por bloco, divide igualmente
  entre os tópicos de maior score (§4.7).
- **Invariantes que não podem quebrar:**
  - `h` tem teto finito (`C`); a pressão não tem teto (§4.8 — proteção anti-abandono).
  - `hoje` é passado de cima para todos os fatores; nenhum fator chama `LocalDate.now()` (§4.9, §5.7).
  - Tudo em `double`; nada de literais `float` nem divisão inteira (§5.5, §5.7).
  - `f` e `g` não podem ser invertidas — tópico difícil tem que ter score **maior** (§5.4).
- "Pressão" é só o termo de esquecimento; o fator de prova se chama **multiplicador** (§5.7).

## Fatias (fluxo do usuário) — estado atual

A SPECS não define fatias; esta divisão segue o fluxo cadastrar → ver o que estudar →
estudar e avaliar → planejar o dia. Nenhuma está completa de ponta a ponta.

| # | Fatia | Estado |
|---|---|---|
| 1 | Cadastro de matérias e tópicos | **Parcial** — back: criar/listar/editar (`PUT`); falta excluir, `@Valid` e defaults no `POST /topico`. Front: telas listam e criam, sem edição |
| 2 | Ranking do dia (score, §5) | **Funciona com bugs** — ver divergências abaixo (prova nula, `12f`, clamp de `nivel`, teste §5.4). Front: tela Hoje com seletor de data |
| 3 | Avaliação pós-sessão (§2, §5.2) | **Parcial** — `POST /sessao` registra a sessão e atualiza `dificuldade` via EMA. Falta a escada de `nivel` (§2.3) e atualizar `ultimaVezVisto`, então o ranking não reage à sessão. Front: botões de avaliação existem, mas desabilitados |
| 4 | Alocação diária por horas livres (§4.7) | **Não iniciada** — depende da decisão sobre trava por tópico (§6.1) |
| 5 | Assistente (LLM) | **Funciona** — `GET /assistente/plano` explica os 2 primeiros do ranking; card "Assistente" na tela Hoje. Fora da SPECS |

## Estado atual — pendências e divergências conhecidas

Divergências entre código e spec (checar antes de mexer no score):
- `CalculadoraDeScore.calculate` lê `topic.getMateria().getDataProva()`, mas **falta o guard
  de `null`** → `h = 1` (§5.6): matéria sem prova faz `ChronoUnit.DAYS.between(today, null)`
  lançar NPE e derruba o `GET /ranking` inteiro (e o `/assistente/plano`, que usa o ranking).
  O seed não expõe isso (todas as matérias têm prova).
- Usa literais `12f` em `calculateExamPressure` (spec pede `double`).
- `INTERVALOS[level]` não tem clamp de `nivel` — `nivel > 4` lança `ArrayIndexOutOfBounds`.
  O `PUT /topico` não altera mais o nível, mas o `POST /topico` aceita qualquer valor.
- `POST /topico` não aplica defaults: sem `ultima_vez_visto` o insert viola o `NOT NULL` da coluna
  (500); sem `dificuldade` ela fica `0.0` em vez de `0.5` (§4.3, §5.1).
- `SessaoService.criar` só aplica a EMA: não mexe em `nivel` (§2.3) nem em `ultimaVezVisto`.
- `SessaoService.editar` não recalcula a `dificuldade` quando a avaliação muda.
- Construtor `Topico(nome, nivel, dificuldade, materia)` chama `LocalDate.now()` internamente.

Outras pendências de código:
- `Topico.nome` mapeia para a coluna `name` (as demais colunas estão em português).
- `Topico.nivel`/`dificuldade` são primitivos (`int`/`double`) com `nullable = true`: nunca
  serão `null`, o atributo não tem efeito.
- `Sessao.avaliacao` é `double`, mas a escala tem 3 valores discretos (§2.1) — um `enum`
  encaixa melhor. `Sessao.topico` não tem `nullable = false`. `Sessao.dia` em ISO destoa do
  `dd/MM/yyyy` usado nas outras entidades.
- Corpo sem o objeto aninhado (`topico` no `POST`/`PUT /sessao`, `materia` no `PUT /topico`) faz
  `getTopico().getId()` / `getMateria().getId()` lançar NPE → 500 em vez de 400.
- `TestsController` tem import não usado `org.aspectj.weaver.ast.Test`.
- `AssistenteGeminiService.INSTRUCOES`: a primeira regra começa com um `0` solto
  (`0        - Use apenas os dados...`), que vai junto no prompt.
- Front desatualizado em relação ao back: `SeedButton` avisa que rodar o seed duplica os dados
  (o back é idempotente); `AvaliacaoBotoes` diz que o endpoint de avaliação não existe
  (`POST /sessao` já existe); comentário em `features/topicos/api.ts` fala em NPE no ranking.

Ainda não implementado:
- Escada de `nivel` e atualização de `ultimaVezVisto` ao registrar sessão (§2.3, §4.9).
- `DELETE` em todas as entidades.
- Alocação diária por horas livres (§4.7).
- Testes do score: a spec pede no mínimo o teste de ordenação por dificuldade (dois tópicos
  iguais, `d = 0.9` vs `d = 0.1` → o difícil com score maior). Também não há testes de
  `RankingService` nem dos controllers.
- Validação (`@Valid`) nos endpoints e tratamento de erros centralizado.
- Front: edição de matéria/tópico, avaliação pós-sessão ligada ao `POST /sessao`, `/sessao` no proxy.

Em aberto na spec (não decidir sozinho — perguntar ao usuário): trava por tópico (§6.1),
cobertura antes da prova, comportamento de `h` pós-prova, arquivamento de tópicos/matérias (§6.3).

## Preferências do usuário

- Responder em português.
- Em mudanças de front-end ou de infraestrutura (cliente/servidor, requisições), dar
  explicações mais técnicas do que está sendo feito.
