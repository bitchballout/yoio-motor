# yoio-motor · YIO-3

Motor de regras do yoio. Sem IA, sem LLM.

- Dicionário privado com sentidos, categorias, sinônimos e antônimos
- Aprendizado por conversa e por pesquisa (recorte de palavras/frases)
- Markov + TF-IDF/TextRank/MMR para montar e resumir respostas
- Classificador de intenção: quem / o que / quando / onde / por que / como / qual / quantos
- Gírias, abreviações e reação curta sem pesquisar à toa
- Pesquisa de dados (IBGE), PyPI, docs (MDN), npm e GitHub

O código do motor vive hoje dentro do app (`yoio-bot`), em `MainActivity.java`.
Este repositório guarda a documentação e o vocabulário do motor.

## Código

O motor de verdade fica em `codigo/com/pedroca/yoio/motor/`:
Normalizador, Intencao, ReacaoCurta, Sentimento, Tfidf, Markov,
Resumo, Corretor, Escolha, Contexto, Dicionario, Conta (nome de exibição
separado do user, dados da conta, fluxo "qual e seu nome!") e Motor.
O yoio entende "vei" mas não fala "vei" (Estilo.semVei).
12.3: POS Tagger Apache OpenNLP (`PosOpenNlp`, modelo português
treinado do UD Portuguese-GSD), busca local SQLite FTS5
(`BuscaLocal`, SQL/lógica; execução no app) e JSoup (`HtmlJsoup`).
TF-IDF/BM25/Levenshtein já existiam. Jars em `libs/` (ver NOTICE).
12.4: normalização pré-POS (`Normalizador.expandirParaPos`, só
análise; original guardado) e memória visível (`MemoriaVisivel`:
listar/apagar item/limpar tudo pra tela "o que eu lembro de tu").
Sem lib nova: orçamento de APK ~4 MB, margem de ~759 KB.
12.5: pessoa normal — opinião é conversa e só sai coerente do
tema (`Motor.opiniaoCoerente`/`opiniaoCurta`, sem palavra do
assunto anterior), acolhimento no motor (`Acolhimento`: cansaço/
sono/tristeza qualquer gênero, negação e figurado lidos) e
anti-eco (pergunta aprendida não vira resposta; pergunta não
entra no corpus de montagem/busca). Saudação chama pelo nome.
Teste: `javac -cp libs/opennlp-pos-1.9.4.jar:libs/jsoup-1.18.3.jar`
nos fontes de `codigo/` e rodar `TesteMotor` com os jars no classpath.

13.3: treino do motor. `Treino` traz corpus limpo de 128 frases
do dia a dia (809 palavras, escritas/curadas, sem texto protegido)
pro Montador/Markov/bidirecional/Relacoes/Blocos/HMM (subconjunto
+ gíria pré-POS), relações-semente ampliadas (mar→nadar,
estudar→aprender; 324 temas com relação após treino) e coerência
nova (`fraseMontadaCoerente`+`tocaRelacao`, opinião ≤12 palavras/
≤2 verbos). Bateria50: 49/50 no harness. TesteMotor: 368 checks.
`!treino` mostra os números no chat.

13.5-13.7: negação seca de pedido externo (`Maos`): comprar,
usar conta dos outros, controlar loja, pagar, reservar,
mandar mensagem etc. leva "não. você tem mão pra isso.", em
qualquer língua suportada. 13.7 expandiu a detecção pra
combinatória verbo × objeto/serviço × forma nas 6 línguas
latinas: 84.904 combinações (`Maos.variantesCobertas()`),
amostra 120/120 negando e 39/39 frases normais sem negar.
Bateria50: 50/50. TesteMotor: 387 checks.

13.2: preparo do bem-te-vi-1 (sem lançar/renomear; público segue
Yoio 3.0 Hummingbird). `Bateria50` fixa 50 frases de pessoa normal
(placar harness 49–50/50, meta ≥45/50), `Motor.analisarComPos`
liga POS+pré-POS aos Blocos no caminho principal,
`filtrarConcordancia` barra candidata grotesca antes do reranking,
opinião sorteia estrutura PCFG (`PRODUCOES_OPINIAO`) e a memória
FTS5 (`BuscaLocal.Fonte`) responde “o que eu falei sobre X” com
trecho real e aquece contexto. TesteMotor: 360 checks.

13.8: gerador próprio em camadas (`Gerador`): ideia (relações +
tema quente + memória) → esqueleto PCFG → palavras (Markov
ordem 1-3 com backoff e viés, bidirecional, Montador, blocos)
→ filtro (concordância, coerência, anti-cópia/eco, reranking)
→ aprendizado de peso baixo. `!gera <tema>` é a prova com
placar de novidade/coerência; autonomia fala pelo gerador.

13.9: conversa normal gera texto sozinho, sem comando.
`Motor.conversaGerada` + opinião/história pelo `Gerador`
são o caminho principal; negação seca, identidade,
nome/conta/senha, velha, comandos, pesquisa factual,
dor/acolhimento, concordância e memória literal seguem rotas
exatas (`ultimaRota()`/`ultimaRespostaGerada()` provam).
Corpus de treino bem maior: 558 frases próprias, 3.227
palavras; Markov 6.023 transições, vocabulário 923, relações
787. 50 temas: 50 geradas, 50 novas, 46 coerentes.
Bateria50: 50/50. TesteMotor: 403 checks.

13.10: vocabulário gigante no gerador: dicionário pt-BR
classificado por forma (objeto/qualidade/verbo) ensinando o
Markov, 249.213 palavras distintas sorteáveis por classe com
viés de tema. Bateria50: 50/50. TesteMotor: 408 checks.

13.11: tema preso + ensino máximo. `Motor.temasConversa`
extrai substantivo de conteúdo (blocos/POS, possessivo/artigo
antes) vencendo qualidade e verbo; segunda palavra vira
âncora em `Gerador.gerarComAncora`, candidata de outro tema
perde no reranking e o esqueleto força tema+âncora.
Vocabulário distinto ao gerador: 422.190 palavras, sem
duplicata (dicionário inteiro classificado 200.130/43.580/
18.312, 159.151 conjugações novas por regra fora do
dicionário, 1.020 inglês básico, 63 gírias/abreviações).
Corpus de treino: 1.038 frases próprias. 50 temas: 50/50 no
tema, 45 coerentes. Bateria50: 50/50. TesteMotor: 415 checks.


13.12: prosa sem poema + morfologia virtual. `Motor.notaProsa`
/ `ehProsaConversa` filtram o reranking: frase completa com
sujeito, verbo conjugado e complemento, máximo 2 orações
ligadas, sem qualidade/substantivo empilhado, sem fragmento
de verso. Poema removido de vez: `montarPoema`,
`Montador.gerarPoema` e `poemaCoerente` saíram; pedido de
poema/verso/rima vira prosa gerada no tema. Vocabulário
distinto ao gerador: 1.361.444 palavras, sem duplicata
(422.190 da 13.11 + 939.254 formas virtuais distintas fora
da Trie: paradigma verbal completo, plural regular e
advérbio em -mente, gerados na hora por regra, disponíveis
ao gerador/Markov e ao reconhecimento reverso, sem guardar
a lista gigante nem inchar o APK). 50 temas: 50 geradas
novas, 48 coerentes/em prosa. Bateria50: 50/50.
TesteMotor: 426 checks.

13.15: blacklist com contexto do assunto (sugestão do
Pedro). `Maos.contextoConversa` bloqueia a lista de
verbos/objetos quando o assunto é conversa, história,
opinião, dúvida ("voce acha que eu devo...") ou texto longo
(18+ palavras); a lista só dispara com ação externa/conta
confirmada (verbo perto do objeto/serviço, conta com posse
ou pedido dirigido). "baixar o volume" com "celular" longe
na história não nega; curta de eBay/Netflix/pix/Instagram/
boleto continua negando seco, recomendar filme não nega.
Bateria50: 50/50. TesteMotor: 457 checks.
