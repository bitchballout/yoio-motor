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

POS Tagger Apache OpenNLP (`PosOpenNlp`, modelo português
treinado do UD Portuguese-GSD), busca local SQLite FTS5
(`BuscaLocal`, SQL/lógica; execução no app) e JSoup (`HtmlJsoup`).
Jars em `libs/` (ver NOTICE). Normalização pré-POS
(`Normalizador.expandirParaPos`, só análise; original guardado) e
memória visível (`MemoriaVisivel`: listar/apagar item/limpar tudo
pra tela "o que eu lembro de tu").

Teste: `javac -cp libs/opennlp-pos-1.9.4.jar:libs/jsoup-1.18.3.jar`
nos fontes de `codigo/` e rodar `TesteMotor` com os jars no classpath.

## In English

**yoio-motor** is the rule-based Java engine behind yoio, a Brazilian
open-source chatbot with no AI and no language model. It builds replies
with classical NLP instead: bidirectional Markov chains, a PCFG grammar
learned from conversation, Apache OpenNLP POS tagging (Portuguese model
trained on UD Portuguese-GSD), TF-IDF, BM25, Naive Bayes, HMM, TextRank,
stemming and reranking. It also learns words from conversation, keeps a
visible memory the user can inspect and delete, and searches public
sources internally.

The engine source lives in `codigo/com/pedroca/yoio/motor/` and is also
integrated into the Android app in
[yoio-bot](https://github.com/bitchballout/yoio-bot). To compile and run
the test harness, use the jars in `libs/`:

```bash
javac -cp libs/opennlp-pos-1.9.4.jar:libs/jsoup-1.18.3.jar \
  $(find codigo -name '*.java')
```

Licensed under the MIT License.
