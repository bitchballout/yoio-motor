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
