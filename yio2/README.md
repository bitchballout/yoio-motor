# YIO-2 — estudo em andamento (sem IA, regras)

Melhorias reais no motor (`codigo/com/pedroca/yoio/motor/`), testadas
pelo `TesteMotor` (20 asserções, incluindo as 5 do QnA):

- `ContextoLongo`: últimos 40 turnos, temas com peso e decaimento
  0,85/turno; follow-up curto ("continua", "e ela?", "por quê?")
  expande a consulta com o assunto quente.
- `Decisao`: escolha de resposta por confiança (correção, memória,
  dicionário, QnA). Nota fraca ou empate apertado (< 0,08) entre
  respostas diferentes = pesquisar, nunca chutar.
- `Qna`: TF-IDF + cosseno com unigramas **e bigramas** ("sophie
  charlotte" casa mais forte que "sophie" solto), peso por par com
  feedback (acerto sobe, erro derruba), margem de ambiguidade e
  serialização dos pares pra persistir entre aberturas.
- `MemoriaLonga.extrairFato/responderFato`: aprende da conversa
  ("meu nome é…", "gosto de…", "moro em…") e responde "qual meu
  nome / o que eu gosto / onde moro" da memória.
- `Intencao.PESSOAL/FOLLOWUP`: "eu estou pensando em criar uma
  lore" é conversa, não pesquisa — não devolve página aleatória.
- `Motor.decidir()`: expõe fonte + confiança + motivo da escolha,
  pra estudar por que ele respondeu aquilo.

```java
Motor m = new Motor();
m.aprenderFrase("meu nome e Pedro");
m.responderLocal("qual meu nome");        // da memoria
m.consultaPesquisa("eu estou pensando em criar uma lore"); // null
m.decidir("qual meu nome").fonte;         // MEMORIA
```

Ainda **não** lançado em APK: YIO-2 segue reservado pra geração nova
(app 10.0). Isto é estudo do motor, como o Pedro pediu: demorar,
estudar e melhorar as escolhas antes de lançar.

## Rodada 15:18-16:00 (12/12) — pesquisa aplicada

Pesquisado e implementado, tudo regra clássica sem IA/LLM:

- `Bm25`: Okapi BM25 (k1=1,2, b=0,75) — trecho curto e direto ganha
  de página longa repetida; saturação de frequência + normalização
  de tamanho.
- `Expansao`: sinônimos + pseudo-relevance feedback (Rocchio leve,
  máx. 2 trechos/3 termos pra não derivar de assunto).
- `Resumo`: TextRank (grafo de semelhança) + MMR (relevância −
  redundância), focado na consulta, saída na ordem original.
- `Radical`: stemming leve pt-BR inspirado no RSLP, com tamanho
  mínimo pra não comer a palavra.
- `Corretor`: Damerau-Levenshtein, limiar por tamanho, empate =
  não corrige (corrigir errado é pior que não corrigir).
- `Negacao`: escopo de negação ("não estou triste" ≠ triste).
- `Entidade`: nome próprio exato; QnA agora recusa par se a
  entidade da pergunta não está no par (Sophie Charlotte não cai
  mais no par da SOPHIE — bug achado pela avaliação maior).
- `EstadoDialogo`: slots entidade/tema; pronome ("quando ela
  morreu?") resolve pra entidade guardada; correção limpa o slot.
- `Padrao`: wildcard estilo AIML/ELIZA + redução (srai), padrão
  específico ganha do genérico.
- `Dedupe`/`Fontes`: shingles de 3 palavras + Jaccard tiram fonte
  copiada; BM25 ranqueia, resumo focado monta só com trecho real.
- `Avaliacao`: acerto/recusa certa/chute com números. Avaliação
  maior: 3 acertos, 4 recusas certas, **0 chutes**.

```java
Fontes.responder("quem foi SOPHIE", trechosDaPesquisa);
new Motor().consultaExpandida("musica da cantora"); // + album artista
```

Benchmark local (12/12): QnA com 1.000 pares, 1.000 consultas em
~2,6s (990 respondidas, resto recusou por ambiguidade); BM25 com
1.000 trechos, 100 rankings em ~0,5s.
Comparacao nao inventa criterio: sem peso de gosto/contexto,
pergunta o criterio.
- `Extracao`: QA extrativo por regra — recorta do trecho só o
  pedaço pedido (data cheia, lugar, número com a unidade da
  pergunta, preço, pessoa). O recorte existe literal na fonte;
  ano solto não vira idade e nome da pergunta não vira resposta.

Fechamento da rodada até 16:00: **TesteMotor 72/72 asserções**,
avaliação maior 3 acertos / 4 recusas certas / **0 chutes**.
