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
Teste: compilar com javac e rodar `TesteMotor`.
