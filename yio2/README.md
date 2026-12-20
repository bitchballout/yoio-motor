# YIO-2 — lançado na 10.0 (sem IA, regras)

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
m.aprenderFrase("meu nome e Alex");
m.responderLocal("qual meu nome");        // da memoria
m.consultaPesquisa("eu estou pensando em criar uma lore"); // null
m.decidir("qual meu nome").fonte;         // MEMORIA
```

Ainda **não** lançado em APK: YIO-2 segue reservado pra geração nova
(app 10.0). Isto é estudo do motor, como o criador pediu: demorar,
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

## Rodada 16:12-16:30 (12/12) — montar sem ser pronta/ensaiada

Pedido do criador: ele montando palavras, sem resposta pronta. Novo
`Montador.java` (regras, sem IA):

- Aprende da conversa (`aprenderFrase`), do QnA e da pesquisa
  cortada em frases (`Motor.aprenderPesquisa`).
- Monta palavra por palavra: trigrama com costura por bigrama
  (juncao nova entre pedacos aprendidos), guiado pelo tema +
  dicionario (significado/categoria puxam palavras), anti-repeticao,
  anti-loop, nao termina pendurado em artigo/preposicao.
- Anti-ensaiada de verdade: saida igual/contida numa frase aprendida
  e recusada; sem juncao nova nao e montagem; corpus com menos de
  3 frases ou tema nunca aprendido = null (pesquisar/aprender antes,
  nao fingir). Novidade medida por shingles.
- `monta um texto de 10 palavras sobre lore`, `faz um poema sobre
  neon` (versos, rima de sufixo quando o corpus oferece),
  variacoes distintas do mesmo pedido, corpus serializavel.

```java
motor.responderLocal("monta um texto de 10 palavras sobre lore");
motor.responderLocal("faz um poema sobre neon");
motor.montador.avaliar("lore",10,30,null);
// montou=30/30 copias=0 novidadeMedia=0.86 juncoesMedia=4.8
```

TesteMotor: **96 assercoes** (era 72); estresse ~797/800 montagens (8 temas x 5 tamanhos); benchmark corpus 999: ~50ms por montagem. Sem APK: YIO-2 segue estudo.

Fechamento 16:30: TesteMotor **96 assercoes**, CI verde, avaliacao
de montagem 30/30 com **0 copias** (novidade media ~0,85). Bug
achado pelo CI e corrigido: palavra de funcao ("e" do significado
do dicionario) nao conta mais como tema. Demo executavel:
`DemoMontador`. Copias do motor dentro do APK nao sincronizadas de
proposito: YIO-2 segue estudo, sem APK nesta rodada.

Ultimo ajuste da rodada: `Montador.fluencia` — fracao dos pares
vizinhos ja vistos andando juntos entra na nota do candidato, pra
costurar pedaco conhecido em ordem nova (antes saia "do celular a
tela"). TesteMotor **98 assercoes** (5 rodadas seguidas OK),
avaliacao 30/30, **0 copias**, novidade media ~0,85 e fluencia
media ~0,96. Exemplo montado na hora, nao pronto: "A memoria do
yoio com musica e lore na tela."


## Lançamento — yoio 10.0 (12/12/2026)

o criador autorizou abrir a geração: o YIO-2 saiu do estudo e virou o
motor interno do app na versão **10.0**, por trás do modelo público
**Yoio 3.0 Hummingbird (Beija-Flor)**. Markov pra tudo e opinião
montada falando se acha bom ou ruim vão junto. Sem IA/LLM e sem
reposta pronta ensaiada.
