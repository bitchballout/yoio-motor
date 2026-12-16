# yoio-motor · YIO-2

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
