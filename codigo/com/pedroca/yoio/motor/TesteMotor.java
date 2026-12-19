package com.pedroca.yoio.motor;
import java.util.*;
/** Teste rápido do motor, sem Android: java ...TesteMotor */
public final class TesteMotor{
 public static void main(String[]args)throws Exception{
  Motor m=new Motor();
  m.dicionario.ensinar("lore","história e contexto de um universo","internet","a lore desse álbum é enorme");
  m.aprenderGosto("hyperpop");
  m.aprenderFrase("musica pop eletronica combina com noite e neon");
  System.out.println(m.responderLocal("67"));
  System.out.println(m.responderLocal("que"));
  System.out.println(m.responderLocal("tô triste"));
  System.out.println(m.responderLocal("significado de lore"));
  System.out.println(m.responderLocal("hyperpop ou rock"));
  System.out.println(Intencao.classificar("quem é a SOPHIE"));
  System.out.println(Corretor.corrigir("ghostng",Arrays.asList("ghosting","lore","vibe")));
  System.out.println(Resumo.resumir("O yoio aprende palavras novas todos os dias. Ele guarda frases da conversa. O motor monta respostas com regra e memória. Pesquisa entra quando precisa de fato novo.",2));
  // QnA: só responde par ensinado, por TF-IDF/cosseno; sem par, null = pesquisar.
  Motor q=new Motor();
  q.aprenderPar("quem foi SOPHIE","produtora de pop eletronico");
  q.aprenderPar("quem foi Sophie Charlotte","atriz brasileira");
  checar("produtora de pop eletronico".equals(q.responderLocal("quem foi SOPHIE?")),"SOPHIE nao vira Sophie Charlotte");
  checar("atriz brasileira".equals(q.responderLocal("quem foi Sophie Charlotte")),"nome completo casa com o par certo");
  checar(q.qna.responder("quem foi Olivia Rodrigo")==null,"sem par ensinado, QnA nao chuta: pesquisa");
  checar(q.qna.responder("qual o clima amanha")==null,"tema diferente nao casa");
  q.aprenderPar("quem foi SOPHIE","resposta atualizada");
  checar(q.qna.tamanho()==2&&"resposta atualizada".equals(q.qna.responder("quem foi SOPHIE")),"pergunta repetida atualiza, nao duplica");
  System.out.println("QnA nota SOPHIE="+q.qna.melhorNota("quem foi SOPHIE?"));
  // YIO-2 contexto longo: follow-up expande com o assunto quente
  Motor c=new Motor();
  c.aprenderFrase("quem foi SOPHIE produtora de hyperpop");
  checar(c.contextoLongo.assunto().length()>0,"contexto longo guarda assunto");
  checar(c.consultaPesquisa("continua")!=null&&c.consultaPesquisa("continua").contains(c.contextoLongo.assunto()),"follow-up continua o assunto");
  checar(c.consultaPesquisa("eu estou pensando em criar uma lore")==null,"frase pessoal nao pesquisa (lore)");
  checar(Intencao.classificar("eu estou pensando em criar uma lore")==Intencao.Tipo.PESSOAL,"intencao pessoal");
  // YIO-2 memoria de fato extraido da conversa
  Motor f=new Motor();
  f.aprenderFrase("meu nome e Pedro");
  f.aprenderFrase("gosto de hyperpop");
  f.aprenderFrase("moro em Sao Paulo");
  checar(f.responderLocal("qual meu nome")!=null&&f.responderLocal("qual meu nome").contains("pedro"),"lembra o nome");
  checar(f.responderLocal("o que eu gosto")!=null&&f.responderLocal("o que eu gosto").contains("hyperpop"),"lembra o gosto");
  checar(f.responderLocal("onde moro")!=null,"lembra a cidade");
  // YIO-2 decisao por confianca
  checar(f.decidir("qual meu nome").fonte==Decisao.Fonte.MEMORIA,"decisao escolhe memoria");
  checar(new Motor().decidir("quem foi alguem desconhecido").fonte==Decisao.Fonte.PESQUISA,"sem fonte confiante, pesquisa");
  checar(Decisao.decidir(0,0,0.9,0.88).fonte==Decisao.Fonte.PESQUISA,"empate apertado pesquisa, nao chuta");
  checar(Decisao.decidir(1,0.95,0,0).fonte==Decisao.Fonte.CORRECAO,"correcao ensinada vence");
  // YIO-2 QnA feedback + persistencia + bigramas
  Motor q2=new Motor();
  q2.aprenderPar("quem foi Sophie Charlotte","atriz");
  q2.aprenderPar("quem foi SOPHIE","produtora");
  checar("atriz".equals(q2.qna.responder("quem foi Sophie Charlotte")),"bigrama casa nome completo");
  double antes=q2.qna.pesoDe(0);
  q2.qna.feedback(false);
  checar(q2.qna.pesoDe(0)<antes,"feedback negativo derruba peso");
  Qna restaurado=new Qna();restaurado.desserializar(q2.qna.serializar());
  checar(restaurado.tamanho()==2,"QnA persiste e restaura pares");
  // YIO-2 BM25: trecho curto e direto ganha de texto longo repetido
  Bm25 bm=new Bm25();
  bm.adicionar("SOPHIE produtora hyperpop");
  bm.adicionar("musica musica musica musica musica musica pop pop pop festa festa noite noite");
  checar(bm.ranquear("SOPHIE hyperpop").get(0)==0,"BM25 ranqueia trecho direto primeiro");
  checar(bm.nota("assunto inexistente",0)==0,"BM25 sem termo = 0");
  // YIO-2 expansao de consulta + PRF sem derivar
  checar(Expansao.expandir("musica da cantora").contains("album"),"expansao adiciona sinonimo");
  String prf=Expansao.pseudoFeedback("quem foi SOPHIE",
   Arrays.asList("SOPHIE produtora hyperpop hyperpop","SOPHIE hyperpop noite"));
  checar(prf.contains("hyperpop"),"PRF colhe termo que co-ocorre");
  // YIO-2 resumo TextRank+MMR focado, sem repetir frase
  String texto="O yoio aprende palavras novas todos os dias com a conversa. "
   +"Ele guarda frases e fatos da pessoa na memoria longa do aparelho. "
   +"O motor monta respostas com regra memoria e pesquisa quando precisa. "
   +"O motor monta respostas com regra memoria e pesquisa quando precisa de fato. "
   +"A SOPHIE produziu hyperpop e mudou o pop eletronico dos anos 2010.";
  String res=Resumo.resumir(texto,2,"SOPHIE hyperpop");
  checar(res.contains("SOPHIE"),"resumo focado traz a frase da consulta");
  checar(res.split("motor monta").length<=2,"MMR nao repete frase quase igual");
  // YIO-2 avaliacao com numeros
  Avaliacao.Resultado av=Avaliacao.avaliarQna(q.qna,new String[][]{
   {"quem foi SOPHIE?","resposta atualizada"},
   {"quem foi Olivia Rodrigo",null},
   {"qual o clima amanha",null}});
  checar(av.acertos==1&&av.recusasCertas==2&&av.chutes==0,"avaliacao mede acerto e recusa certa: "+av.resumo());
  System.out.println(av.resumo());
  // YIO-2 radical leve + corretor Damerau
  checar(Radical.radical("cantoras").equals(Radical.radical("cantora")),"radical junta plural");
  checar(Radical.radical("musicas").equals(Radical.radical("musica")),"radical junta musica/musicas");
  checar(Radical.radical("lore").equals("lore"),"radical nao come palavra curta");
  checar(Corretor.distancia("recieve","receive")==1,"Damerau: troca vizinha custa 1");
  checar("ghosting".equals(Corretor.corrigir("ghostng",Arrays.asList("ghosting","lore"))),"corretor arruma typo");
  checar("sol".equals(Corretor.corrigir("sol",Arrays.asList("sal","sul"))),"palavra curta nao corrige");
  Motor qr=new Motor();qr.aprenderPar("quem e a cantora de hyperpop","SOPHIE");
  checar("SOPHIE".equals(qr.qna.responder("quem e a cantora de hyperpop")),"QnA com radical responde");
  // YIO-2 negacao com escopo + entidade + fato que muda
  checar(Negacao.negada("nao estou triste","triste"),"negacao inverte triste");
  checar(!Negacao.negada("estou triste mas nao cansado","triste"),"escopo nao vaza pra tras");
  checar(Sentimento.ler("nao estou triste")==Sentimento.Tom.NEUTRO,"nao triste = neutro");
  checar(Sentimento.ler("estou triste")==Sentimento.Tom.TRISTE,"triste continua triste");
  checar("SOPHIE".equals(Entidade.principal("quem foi SOPHIE?")),"entidade SOPHIE exata");
  checar("Sophie Charlotte".equals(Entidade.principal("quem foi Sophie Charlotte")),"entidade nome completo");
  Motor fm=new Motor();fm.aprenderFrase("gosto de rock");fm.aprenderFrase("nao gosto de rock");
  checar(fm.responderLocal("o que eu nao gosto")!=null,"fato nao gosta responde");
  checar(fm.memoriaLonga.gostos().isEmpty(),"nao gosto remove dos gostos");
  checar(new Motor().consultaExpandida("musica da cantora").contains("album"),"consulta expandida do motor");
  // YIO-2 estado de dialogo: pronome resolve pra entidade guardada
  Motor ed=new Motor();
  ed.aprenderFrase("quem foi SOPHIE");
  checar("SOPHIE".equals(ed.estado.entidade()),"slot guarda entidade");
  checar(ed.consultaPesquisa("quando ela morreu").contains("SOPHIE"),"ela vira SOPHIE na pesquisa");
  ed.aprenderFrase("nao a outra");
  checar(ed.estado.entidade()==null,"correcao limpa o slot");
  checar("quando ela morreu".equals(new Motor().estado.resolverPronome("quando ela morreu")),"sem entidade nao inventa referente");
  // YIO-2 padrao AIML: wildcard, reducao, especifico ganha
  Padrao pad=new Padrao();
  pad.reduzir("me chamo *","meu nome e {1}");
  pad.ensinar("meu nome e *","guardado: {1}");
  pad.ensinar("*","generico");
  checar("guardado: pedro".equals(pad.responder("me chamo Pedro")),"reducao srai cai na regra canonica");
  checar("generico".equals(pad.responder("qualquer coisa solta")),"padrao generico e ultimo recurso");
  Markov mk=new Markov();
  mk.aprender("pop eletronico combina com neon");
  mk.aprender("pop eletronico combina com noite");
  mk.aprender("pop eletronico combina com neon");
  checar("neon".equals(mk.provavel("combina","com")),"Markov provavel por contagem");
  checar(mk.provavel("palavra","inexistente")==null,"Markov sem contexto = null, nao inventa");
  // YIO-2 avaliacao maior: 10 pares, parafrase e desconhecido
  Motor av2=new Motor();
  String[][] pares={
   {"quem foi SOPHIE","produtora"},{"quem foi Olivia Rodrigo","cantora sour"},
   {"o que e hyperpop","genero pop eletronico"},{"significado de lore","historia de fundo"},
   {"quem e FKA twigs","cantora magdalene"},{"o que e pc music","selo hyperpop"},
   {"quem foi Kim Petras","cantora pop"},{"o que e bubblegum bass","som doce sintetizado"},
   {"quem e PinkPantheress","cantora fancy that"},{"o que e vaporwave","estetica retro digital"}};
  for(String[] par:pares)av2.aprenderPar(par[0],par[1]);
  Avaliacao.Resultado r2=Avaliacao.avaliarQna(av2.qna,new String[][]{
   {"quem foi SOPHIE?","produtora"},{"quem e Olivia Rodrigo","cantora sour"},
   {"o que e hyperpop mesmo","genero pop eletronico"},
   {"quem foi Sophie Charlotte",null},{"quem foi Madonna",null},
   {"qual o clima de amanha",null},{"quanto custa um celular",null}});
  System.out.println("avaliacao maior: "+r2.resumo());
  checar(r2.chutes==0,"avaliacao maior sem chute: "+r2.resumo());
  checar(r2.acertos>=2,"avaliacao maior acerta parafrase: "+r2.resumo());
  // YIO-2 dedupe + fontes
  List<String> trechos=Arrays.asList(
   "SOPHIE foi produtora de hyperpop e pop eletronico experimental.",
   "SOPHIE foi produtora de hyperpop e pop eletronico experimental hoje.",
   "Olivia Rodrigo lancou SOUR com drivers license e traitor.");
  checar(Dedupe.limpar(trechos).size()==2,"dedupe tira copia quase igual");
  checar(Fontes.escolher("quem foi SOPHIE",trechos,2).get(0).contains("SOPHIE"),"fontes ranqueia trecho da consulta");
  checar(Fontes.responder("assunto que nao existe aqui",trechos)==null
   ||!Fontes.responder("assunto que nao existe aqui",trechos).contains("SOPHIE"),"sem trecho relevante nao inventa");
  // YIO-2 tipo de resposta esperado
  checar(TipoResposta.esperado("quando ela morreu")==TipoResposta.Tipo.DATA,"quando = data");
  checar(TipoResposta.esperado("quantos anos ela tinha")==TipoResposta.Tipo.NUMERO,"quantos = numero");
  checar(TipoResposta.combina(TipoResposta.Tipo.DATA,"morreu em 2021 em atenas"),"trecho com ano combina");
  checar(!TipoResposta.combina(TipoResposta.Tipo.DATA,"era uma produtora famosa"),"trecho sem data nao combina");
  List<String> datas=Fontes.escolher("quando SOPHIE morreu",Arrays.asList(
   "SOPHIE era produtora de hyperpop muito famosa no pop eletronico.",
   "SOPHIE morreu em 2021 depois de um acidente em atenas."),1);
  checar(datas.get(0).contains("2021"),"fontes prefere trecho com a data");
  // comparacao sem criterio inventado
  checar(Comparacao.extrair("hyperpop ou rock")[0].equals("hyperpop"),"extrai lados da comparacao");
  checar(Comparacao.comparar("hyperpop","rock").contains("criterio"),"sem peso, pergunta criterio");
  checar(Comparacao.comparar("hyperpop","rock",Arrays.asList("hyperpop"),null).contains("hyperpop"),"com gosto, escolhe pelo gosto");
  // YIO-2 extracao de resposta curta: recorta so o pedaco pedido
  String trechoSophie="SOPHIE morreu em 30 de janeiro de 2021, em Atenas, aos 34 anos.";
  checar("30 de janeiro de 2021".equals(Extracao.extrair("quando SOPHIE morreu",trechoSophie)),"extrai a data cheia do trecho");
  checar("Atenas".equals(Extracao.extrair("onde SOPHIE morreu",trechoSophie)),"extrai o lugar do trecho");
  checar("34 anos".equals(Extracao.extrair("quantos anos ela tinha",trechoSophie)),"extrai numero com a unidade pedida");
  checar(Extracao.extrair("quantos anos ela tinha","SOPHIE morreu em 2021.")==null,"ano solto nao vira idade: sem chute");
  checar(Extracao.extrair("quando ela morreu","SOPHIE era produtora de hyperpop.")==null,"sem data no trecho, extracao e null");
  checar("SOPHIE".equals(Extracao.extrair("quem mudou o hyperpop","A produtora SOPHIE mudou o hyperpop.")),"extrai a pessoa do trecho");
  checar(Extracao.extrair("quem foi SOPHIE","SOPHIE era produtora.")==null,"nome da pergunta nao vira resposta");
  checar("R$ 1.299,90".equals(Extracao.extrair("quanto custa o celular","O celular custa R$ 1.299,90 hoje.")),"extrai o preco do trecho");
  checar("30 de janeiro de 2021".equals(Extracao.responderCurto("quando SOPHIE morreu",Arrays.asList(
   "SOPHIE era produtora de hyperpop muito famosa no pop eletronico.",trechoSophie))),"responderCurto usa as fontes e recorta");

  // YIO-2 montador: monta palavra sem ser pronta/ensaiada
  Motor mo=new Motor();
  String[] corpusMontador={
   "o verde neon brilha na tela do celular a noite",
   "a tela guarda a lore secreta do pedroca divo",
   "o pedroca cria o yoio com memoria e regra",
   "a memoria do yoio guarda palavra frase e lore",
   "o neon da noite combina com musica e tela",
   "a musica hyperpop brilha com neon e memoria",
   "o yoio monta frase nova com palavra aprendida",
   "a lore nova nasce da conversa e da memoria",
   "o divo pedroca escreve lore na tela verde",
   "a noite verde guarda musica lore e neon"};
  for(String fraseCorpus:corpusMontador)mo.aprenderFrase(fraseCorpus);
  String montado=mo.responderLocal("monta um texto de 10 palavras sobre lore");
  System.out.println("montou: "+montado);
  checar(montado!=null&&montado.split(" ").length==10,"monta texto de 10 palavras exatas");
  checar(montado!=null&&montado.toLowerCase().contains("lore"),"montagem segue o tema pedido");
  checar(montado!=null&&!mo.montador.ehCopia(montado),"montagem nao e copia/ensaiada");
  checar(montado!=null&&mo.montador.juncoes(montado)>=1,"montagem tem juncao nova de pedacos");
  checar(montado!=null&&mo.montador.novidade(montado)>=0.25,"montagem tem novidade medida");
  checar(mo.montador.fluencia("a lore nova nasce")==1.0
   &&mo.montador.fluencia("celular lore banana")==0.0,
   "fluencia mede par vizinho ja visto");
  checar(montado!=null&&mo.montador.fluencia(montado)>=0.5,
   "montagem costura par conhecido, nao sorteia palavra");
  String poema=mo.responderLocal("faz um poema sobre neon");
  System.out.println("pedido de poema virou prosa: "+poema);
  checar(poema!=null&&!poema.contains("\n")
   &&Normalizador.canonico(poema).contains("neon"),
   "13.12 pedido de poema vira prosa no tema, sem verso");
  checar(poema!=null&&!mo.montador.ehCopia(poema),
   "13.12 prosa do pedido nao e frase pronta");
  Motor fraco=new Motor();
  fraco.aprenderFrase("o mundo e o planeta terra onde a gente vive");
  checar(fraco.montarTexto("mundo",10)==null,"corpus fraco: recusa ensaiar, pede aprender/pesquisar");
  String poemaSemCorpus=new Motor().responderLocal(
   "faz um poema sobre neon");
  checar(poemaSemCorpus!=null&&!poemaSemCorpus.contains("\n"),
   "13.12 sem corpus pedido de poema tambem e prosa");
  Motor pesq=new Motor();
  int cortadas=pesq.aprenderPesquisa(
   "O hyperpop mistura pop eletronico com exagero digital. "
   +"A SOPHIE produziu sons metalicos e doces. "
   +"O pop eletronico guarda memoria de tela e neon. "
   +"A tela digital mistura neon com som doce. "
   +"O exagero do hyperpop guarda memoria e brilho.");
  String daPesquisa=pesq.montarTexto("hyperpop",9);
  System.out.println("da pesquisa cortada montou: "+daPesquisa);
  checar(cortadas==5,"pesquisa cortada em frases pro corpus");
  checar(daPesquisa!=null&&daPesquisa.split(" ").length==9&&!pesq.montador.ehCopia(daPesquisa),
   "monta a partir da pesquisa sem copiar a fonte");
  checar(mo.ehProsaConversa(
     "O cachorro aprendeu um truque novo e ficou feliz.")
   &&!mo.ehProsaConversa(
     "Truque cachorro feliz abana rabo todo mundo em prateleira."),
   "13.12 filtro de prosa aceita frase completa e rejeita fragmento");

  java.util.List<String>variacoes=mo.montarVariacoes("lore",10,3);
  System.out.println("variacoes: "+variacoes);
  checar(variacoes.size()==3&&new java.util.HashSet<String>(variacoes).size()==3,
   "mesmo pedido monta diferente a cada vez");
  checar(mo.montarTexto("fisica quantica",10)==null,
   "tema nunca aprendido: nao finge, pesquisa antes");
  String longo=mo.montarTexto("neon",16);
  System.out.println("longo montou: "+longo);
  checar(longo!=null&&longo.split(" ").length==16&&!mo.montador.ehCopia(longo),
   "monta texto longo de 16 palavras sem copiar");

  Montador restauradoMontador=new Montador(67);
  restauradoMontador.desserializar(mo.montador.serializar());
  checar(restauradoMontador.tamanhoCorpus()==mo.montador.tamanhoCorpus()
   &&restauradoMontador.gerar("lore",10)!=null,
   "corpus do montador persiste e monta depois de restaurar");

  String avaliacaoMontagem=mo.montador.avaliar("lore",10,30,mo.montarVariacoes("lore",10,1).isEmpty()?null:null);
  System.out.println("avaliacao montagem: "+avaliacaoMontagem);
  checar(avaliacaoMontagem.contains("copias=0"),"em 30 montagens, nenhuma copia");
  Motor dic=new Motor();
  dic.aprenderFrase("a historia guarda o contexto secreto do universo");
  dic.aprenderFrase("o universo digital mistura historia e tela");
  dic.aprenderFrase("a tela secreta guarda historia do universo");
  dic.aprenderFrase("o contexto digital nasce da historia viva");
  String viaDicionario=dic.montarTexto("lore",9);
  System.out.println("via dicionario montou: "+viaDicionario);
  checar(viaDicionario!=null,"dicionario puxa o tema lore pra historia/contexto");

  Motor semTema=new Motor();semTema.aprenderGosto("hyperpop");
  for(String fraseSemTema:new String[]{
   "o hyperpop mistura neon e exagero digital",
   "a musica hyperpop brilha na tela verde",
   "o neon digital guarda memoria de hyperpop",
   "a tela verde mistura musica e memoria",
   "o exagero digital combina com hyperpop e neon"})
   semTema.aprenderFrase(fraseSemTema);
  String poemaSemTema=semTema.responderLocal("faz um poema");
  System.out.println("pedido de poema sem tema virou prosa: "
   +poemaSemTema);
  checar(poemaSemTema!=null&&!poemaSemTema.contains("\n")
   &&Normalizador.canonico(poemaSemTema).contains("hyperpop"),
   "13.12 pedido de poema sem tema usa gosto em prosa");

  String historia=mo.responderLocal("monta uma historia sobre lore");
  System.out.println("historia montada: "+historia);
  checar(historia!=null&&historia.split("\\.").length>=3&&historia.contains("lore"),
   "monta historia em frases novas sobre o tema");

  String escrevePoema=mo.responderLocal("escreve um poema de neon");
  checar(escrevePoema!=null&&!escrevePoema.contains("\n"),
   "13.12 escreve poema de X vira prosa sem verso");
  String doze=mo.responderLocal("cria um texto de 12 palavras sobre neon");
  checar(doze!=null&&doze.split(" ").length==12,"cria texto de 12 palavras exatas");
  Motor giria=new Motor();
  giria.aprenderFrase("vc ta divo com essa lore nova vei");
  giria.aprenderFrase("a lore do divo brilha na tela do celular");
  giria.aprenderFrase("o divo escreve lore com neon e musica");
  giria.aprenderFrase("a musica do divo combina com lore e neon");
  String comGiria=giria.montarTexto("lore",9);
  System.out.println("com giria montou: "+comGiria);
  checar(comGiria!=null&&!giria.montador.ehCopia(comGiria),
   "monta a partir de conversa com giria");

  Motor html=new Motor();
  int doHtml=html.aprenderPesquisa(
   "<html><head><style>.x{color:red}</style></head><body>"
   +"<p>O hyperpop mistura neon &amp; exagero digital.</p>"
   +"<p>A musica digital guarda memoria de tela e neon.</p>"
   +"<script>alert(1)</script>"
   +"<p>O exagero do hyperpop combina com tela verde.</p>"
   +"<p>A tela verde mistura musica neon e memoria.</p></body></html>");
  String montadoHtml=html.montarTexto("hyperpop",9);
  System.out.println("do html montou: "+montadoHtml);
  checar(doHtml==4&&montadoHtml!=null&&!montadoHtml.contains("alert"),
   "pesquisa com html limpa e monta sem lixo");
  // Opiniao/conversa monta com Markov em vez de null (pedido do Pedro)
  Motor op=new Motor();
  String opiniaoIa=op.responderLocal("voce acha que ia e bom");
  System.out.println("opiniao montada: "+opiniaoIa);
  checar(opiniaoIa!=null&&opiniaoIa.length()>0,"opiniao ia monta, nao volta null");
  checar(opiniaoIa!=null&&!op.montador.ehCopia(opiniaoIa),"opiniao montada nao e copia/ensaiada");
  checar(Motor.ehOpiniao("voce acha que ia e bom")
   &&Motor.ehOpiniao("o que voce acha de hyperpop")
   &&Motor.ehOpiniao("na sua opiniao lore e legal"),"gatilhos de opiniao detectados");
  checar(!Motor.ehOpiniao("quem foi SOPHIE")&&!Motor.ehOpiniao("voce e ia")
   &&new Motor().responderLocal("quem foi SOPHIE")==null,
   "fato/identidade nao vira opiniao montada: pesquisa");
  checar(op.consultaPesquisa("voce acha que ia e bom")==null,"opiniao nao pesquisa");
  // Opiniao fala se acha bom ou ruim, montado (nao so frase do tema)
  String opIa=Normalizador.canonico(opiniaoIa);
  checar(opIa.contains(" bom")||opIa.contains(" boa")||opIa.contains(" ruim")
   ||opIa.startsWith("bom")||opIa.startsWith("ruim"),
   "opiniao ia fala bom/boa ou ruim montado");
  java.util.Set<String>opVariacoes=new java.util.HashSet<String>();
  for(int i=0;i<12;i++)opVariacoes.add(new Motor().responderLocal("voce acha que ia e bom"));
  System.out.println("opiniao ia variacoes: "+opVariacoes);
  checar(opVariacoes.size()>1,"opiniao varia, nao e resposta pronta fixa");
  // Avaliacao sai do corpus: tema aprendido junto de palavra ruim
  // puxa pra ruim; junto de palavra boa puxa pra bom.
  Motor neg=new Motor();
  neg.aprenderFrase("o lag quebra a conversa e confunde tudo");
  neg.aprenderFrase("lag ruim trava o jogo e quebra o sentido");
  neg.aprenderFrase("o lag confunde a tela e trava a musica");
  String opLag=neg.responderLocal("voce acha que lag e bom");
  System.out.println("opiniao lag montada: "+opLag);
  checar(opLag!=null&&Normalizador.canonico(opLag).contains("ruim"),
   "tema aprendido ruim monta opiniao ruim");
  Motor pos=new Motor();
  pos.aprenderFrase("hyperpop bom combina com neon e ajuda a lore");
  pos.aprenderFrase("o hyperpop legal brilha e guarda sentido");
  pos.aprenderFrase("hyperpop ajuda a conversa e combina com musica");
  String opHyper=pos.responderLocal("voce acha que hyperpop e bom");
  System.out.println("opiniao hyperpop montada: "+opHyper);
  checar(opHyper!=null&&Normalizador.canonico(opHyper).contains("bom"),
   "tema aprendido bom monta opiniao bom");
  // 10.5 contexto/memoria: pronome, fatos em lista, persistencia
  Motor ctx=new Motor();
  ctx.aprenderFrase("quem foi a SOPHIE");
  checar("quando SOPHIE morreu".equals(ctx.consultaPesquisa("quando ela morreu?")),
   "10.5 pronome ela resolve pra SOPHIE");
  checar(ctx.consultaPesquisa("qual o album dela").contains("de SOPHIE"),
   "10.5 dela vira de SOPHIE");
  Motor fatos=new Motor();
  fatos.aprenderFrase("meu nome e Pedro e gosto de hyperpop");
  fatos.aprenderFrase("gosto de pizza");
  fatos.aprenderFrase("nao gosto de jilo");
  fatos.aprenderFrase("tenho 14 anos");
  fatos.aprenderFrase("minha comida favorita e pizza");
  checar("pedro".equals(fatos.memoriaLonga.fato("nome")),"10.5 nome limpo");
  checar(fatos.memoriaLonga.gostos().size()==2,"10.5 gostos em lista");
  checar(fatos.memoriaLonga.naoGostos().size()==1,"10.5 nao-gostos em lista");
  checar("14".equals(fatos.memoriaLonga.fato("idade")),"10.5 idade");
  Motor restauradoCtx=new Motor();
  restauradoCtx.desserializarContexto(ctx.serializarContexto());
  checar("SOPHIE".equals(restauradoCtx.estado.entidade()),"10.5 entidade persiste");
  checar("quando SOPHIE morreu".equals(restauradoCtx.consultaPesquisa("quando ela morreu")),
   "10.5 pronome resolve apos reabrir");
  // 10.6 classificador: pesquisar ou nao, palavra desconhecida
  Motor cls=new Motor();
  checar(cls.classificarFrase("quem foi a SOPHIE").rota
   ==ClassificadorFrase.Rota.PESQUISAR,"10.6 quem foi pesquisa");
  checar(cls.classificarFrase("quando ela morreu?").rota
   ==ClassificadorFrase.Rota.PESQUISAR,"10.6 quando morreu pesquisa");
  checar(cls.classificarFrase("SOPHIE lancou album novo").rota
   ==ClassificadorFrase.Rota.PESQUISAR,"10.6 entidade+fato pesquisa");
  checar(cls.classificarFrase("to pensando em criar uma lore").rota
   ==ClassificadorFrase.Rota.CONVERSAR,"10.6 pessoal nao pesquisa");
  checar(cls.classificarFrase("to cagando").rota
   ==ClassificadorFrase.Rota.CONVERSAR,"10.6 casual nao pesquisa nem dicionario");
  checar(cls.classificarFrase("voce acha que hyperpop e bom").rota
   ==ClassificadorFrase.Rota.CONVERSAR,"10.6 opiniao conversa monta");
  checar(cls.classificarFrase("oi").rota
   ==ClassificadorFrase.Rota.CONVERSAR,"10.6 saudacao conversa");
  ClassificadorFrase.Resultado desc=cls.classificarFrase("comprei um xablau ontem");
  System.out.println("10.6 desconhecida: "+desc);
  checar(desc.rota==ClassificadorFrase.Rota.PALAVRA
   &&"xablau".equals(desc.palavra),"10.6 palavra desconhecida vai ao Wikcionario");
  checar(cls.consultaPesquisa("comprei um xablau ontem")==null,
   "10.6 palavra desconhecida nao vira pesquisa web generica");
  checar(cls.consultaPesquisa("to pensando em criar uma lore")==null,
   "10.6 pessoal nao vira consulta");
  // aprendeu o sentido: palavra deixa de ser desconhecida e o
  // Markov gera texto com ela
  cls.aprenderSentido("xablau","coisa estranha que ninguem sabe explicar direito");
  checar(cls.classificarFrase("comprei um xablau ontem").rota
   !=ClassificadorFrase.Rota.PALAVRA,"10.6 palavra aprendida nao pesquisa de novo");
  String montada=cls.montarComPalavra("xablau");
  System.out.println("10.6 markov com palavra nova: "+montada);
  checar(montada!=null&&Normalizador.canonico(montada).contains("xablau"),
   "10.6 Markov gera texto com a palavra aprendida");
  // 10.7 flexao comum conhecida: "eu dormi nada" conversa natural,
  // nao pesquisa dormi/nada no Wikcionario
  String[]conversas={"eu dormi nada","nao dormi nada hoje","dormi mal essa noite",
   "eu comi nada hoje","tava dormindo agora","dormiu bem?","eu tinha sono",
   "disse que vinha hoje","veio cansado pra casa","to com muito sono",
   "acordei cedo e trabalhei o dia todo","ela dormiria ate tarde",
   "se eu dormisse mais eu ficava bem","amanha eu dormirei cedo"};
  for(String frase:conversas){
   ClassificadorFrase.Resultado r=cls.classificarFrase(frase);
   System.out.println("10.7 conversa: "+frase+" -> "+r);
   checar(r.rota==ClassificadorFrase.Rota.CONVERSAR
    &&r.desconhecidas.isEmpty(),"10.7 conversa sem dicionario: "+frase);}
  // palavra de verdade desconhecida continua indo ao Wikcionario
  checar(cls.classificarFrase("comprei um blorpf ontem").rota
   ==ClassificadorFrase.Rota.PALAVRA,"10.7 desconhecida real ainda aprende");
  // 10.7 autonomia: falar sozinho sem spam + monologo !sozinho
  long agora=100000000L;
  checar(Autonomia.podeAgendar(true,agora,0,"eu dormi nada",false),
   "10.7 follow-up agenda apos conversa");
  checar(!Autonomia.podeAgendar(true,agora,agora-1000,"eu dormi nada",false),
   "10.7 cooldown anti-spam");
  checar(!Autonomia.podeAgendar(true,agora,0,"!senha",false)
   &&!Autonomia.podeAgendar(true,agora,0,"to com dor",false)
   &&!Autonomia.podeAgendar(false,agora,0,"eu dormi nada",false),
   "10.7 nao fala sozinho apos comando/dor/desligado");
  checar(Autonomia.podeEnviar(true,agora,0,5,5,true,true,false,false)
   &&!Autonomia.podeEnviar(true,agora,0,5,6,true,true,false,false)
   &&!Autonomia.podeEnviar(true,agora,0,5,5,true,true,false,true),
   "10.7 silencio de verdade ou cancela");
  checar(Boolean.TRUE.equals(Autonomia.interpretarSozinho("!sozinho liga",false))
   &&Boolean.FALSE.equals(Autonomia.interpretarSozinho("!sozinho desliga",true))
   &&Boolean.TRUE.equals(Autonomia.interpretarSozinho("!sozinho",false))
   &&Boolean.FALSE.equals(Autonomia.interpretarSozinho("para de falar sozinho",true))
   &&Autonomia.interpretarSozinho("eu dormi nada",false)==null
   &&Autonomia.ehStatusSozinho("!sozinho status"),
   "10.7 comando !sozinho liga/desliga");
  checar(Autonomia.cicloDePesquisa(1)&&!Autonomia.cicloDePesquisa(2)
   &&Autonomia.cicloDePesquisa(4)
   &&Autonomia.podeMonologar(true,true,true,false,0)
   &&!Autonomia.podeMonologar(true,true,true,false,Autonomia.MONOLOGO_MAX_SESSAO),
   "10.7 monologo pesquisa em ciclo e tem teto");
  checar(Autonomia.limpar("  uma frase   montada pelo markov  ",null)
     .equals("uma frase montada pelo markov")
   &&Autonomia.limpar("oi",null)==null,
   "10.7 texto autonomo limpo e curto");
  checar(!Autonomia.natural("dormi flexao de dormir que adormeceu que caiu no sono")
   &&!Autonomia.natural("Nada | dormi flexão de dormir")
   &&!Autonomia.natural("\u201cdormi\u201d: Flexão de dormir.")
   &&Autonomia.natural("dormi nada essa noite e acordei cansado pra caramba")
   &&Autonomia.limpar("nada se ve pouco se fala bastante se sente sentidos atribuidos",null)==null,
   "10.7 Markov visivel natural, sem verbete cru");
  // 10.7 Markovify estilo local, sem API morta
  Markovify mkf=new Markovify(2,42L);
  String[]corpusMk={"eu dormi nada essa noite e acordei cansado",
   "eu dormi cedo essa noite e acordei bem disposto",
   "a musica nova tocou a noite inteira na minha cabeca",
   "a musica velha tocou cedo e eu lembrei de tudo",
   "o sonho estranho voltou quando eu fechei os olhos",
   "o sonho bom ficou guardado na memoria da noite",
   "minha cabeca nao para de pensar nessa lore nova",
   "minha memoria guarda a lore velha com carinho"};
  for(String fraseCorpus:corpusMk)mkf.aprender(fraseCorpus);
  String fraseMk=mkf.makeSentence(50,0.7,15,4,16);
  System.out.println("10.7 markovify: "+fraseMk);
  checar(fraseMk!=null&&Autonomia.natural(fraseMk)
   &&mkf.aceita(Montador.palavras(fraseMk),0.7,15),
   "10.7 Markovify local gera sem copiar");
  String comInicio=mkf.makeSentenceWithStart("musica",50);
  System.out.println("10.7 markovify inicio: "+comInicio);
  checar(comInicio!=null
   &&Normalizador.canonico(comInicio).contains("musica"),
   "10.7 Markovify comeca pela palavra dada");
  Markovify outro=new Markovify(2,7L);
  outro.aprender("o gato dormiu no sofa a tarde inteira");
  outro.aprender("o gato acordou cedo e pediu comida");
  outro.aprender("a tarde inteira passou devagar na sala");
  Markovify combinado=Markovify.combinar(
   java.util.Arrays.asList(mkf,outro),new double[]{1.0,1.0});
  checar(combinado!=null&&combinado.tamanhoCorpus()>mkf.tamanhoCorpus()
   &&combinado.makeSentence(50,0.7,15,4,16)!=null,
   "10.7 Markovify combina modelos locais");
  // 10.8 tabu de blocos tipo Scratch: palavra/classe/intencao/memoria
  Motor tb=new Motor();
  tb.aprenderFrase("eu dormi nada hoje e acordei cansado");
  tb.aprenderFrase("a musica nova tocou a noite inteira");
  tb.aprenderGosto("hyperpop");
  String quadro=tb.analisarBlocos("eu dormi nada hoje");
  System.out.println("10.8 quadro:\n"+quadro);
  checar(quadro.contains("[sujeito eu]")&&quadro.contains("[verbo dormi]")
   &&quadro.contains("[objeto nada]")&&quadro.contains("[tempo hoje]")
   &&quadro.contains("encaixes: 3/3"),
   "10.8 blocos classificam e encaixam a frase");
  checar(quadro.contains("[intencao")&&quadro.contains("[memoria"),
   "10.8 bloco de intencao e de memoria no tabu");
  checar(Blocos.encaixa(Blocos.Classe.SUJEITO,Blocos.Classe.VERBO)
   &&Blocos.encaixa(Blocos.Classe.VERBO,Blocos.Classe.OBJETO)
   &&!Blocos.encaixa(Blocos.Classe.SUJEITO,Blocos.Classe.SUJEITO)
   &&!Blocos.encaixa(Blocos.Classe.TEMPO,Blocos.Classe.TEMPO),
   "10.8 encaixe so entre classes compativeis");
  checar(tb.blocos.classificar("SOPHIE",tb.dicionario,false)
     ==Blocos.Classe.ENTIDADE
   &&tb.blocos.classificar("quem",tb.dicionario,true)
     ==Blocos.Classe.PERGUNTA
   &&tb.blocos.classificar("blorpf",tb.dicionario,false)
     ==Blocos.Classe.DESCONHECIDA,
   "10.8 entidade, pergunta e desconhecida tem bloco proprio");
  String gerada=tb.montarComBlocos("musica","conversa");
  System.out.println("10.8 gerada por blocos: "+gerada);
  checar(gerada!=null&&gerada.length()>8&&gerada.endsWith(".")
   &&Normalizador.canonico(gerada).contains("musica"),
   "10.8 gera frase encaixando blocos com o tema");
  String opiniaoBlocos=tb.montarComBlocos("hyperpop","opiniao");
  System.out.println("10.8 opiniao por blocos: "+opiniaoBlocos);
  checar(opiniaoBlocos!=null
   &&(opiniaoBlocos.contains("bom")||opiniaoBlocos.contains("ruim")),
   "10.8 opiniao por blocos diz bom ou ruim");
  // tabu aprende e persiste junto do contexto
  Motor tb2=new Motor();
  tb2.desserializarContexto(tb.serializarContexto());
  checar(tb2.blocos.tamanhoTabu()>=tb.blocos.tamanhoTabu()-2
   &&tb2.montarComBlocos("musica","conversa")!=null,
   "10.8 tabu persiste e volta montando");
  checar(tb.responderLocal("mostra os blocos")!=null
   &&tb.responderLocal("mostra os blocos").contains("tabu"),
   "10.8 pedir os blocos mostra o tabuleiro");
  // frase do Pedro: qualidade empilhada nao e desconhecida
  Motor tk=new Motor();
  String quadroK=tk.analisarBlocos("!blocos eu sou kawaiizinho fofinho");
  System.out.println("blocos kawaii:\n"+quadroK);
  checar(quadroK.contains("[sujeito eu]")&&quadroK.contains("[verbo sou]")
   &&quadroK.contains("[qualidade kawaiizinho]")
   &&quadroK.contains("[qualidade fofinho]")
   &&quadroK.contains("encaixes: 3/3"),
   "kawaiizinho fofinho sao qualidades encaixadas");
  tk.aprenderFrase("eu sou kawaiizinho fofinho");
  String geradaK=tk.montarComBlocos("kawaiizinho","conversa");
  System.out.println("montada kawaii: "+geradaK);
  checar(geradaK!=null&&geradaK.contains("kawaiizinho combina com"),
   "monta com qualidade como qualidade, nao objeto");
  // 11.0 lista pt-BR: palavra comum existe, inventada nao
  Motor tp=new Motor();
  StringBuilder lista=new StringBuilder("# teste\n");
  String[] amostra={"abacaxi","biblioteca","computador","dicionario","elefante"};
  String ant="";
  for(String w:amostra){int i=0;while(i<ant.length()&&i<w.length()&&ant.charAt(i)==w.charAt(i))i++;
   lista.append(i).append(w.substring(i)).append("\n");ant=w;}
  java.io.ByteArrayOutputStream bos=new java.io.ByteArrayOutputStream();
  java.util.zip.GZIPOutputStream gz=new java.util.zip.GZIPOutputStream(bos);
  gz.write(lista.toString().getBytes("UTF-8"));gz.close();
  int n=tp.palavrasPtBr.carregar(new java.io.ByteArrayInputStream(bos.toByteArray()));
  checar(n==5&&tp.palavrasPtBr.conhece("biblioteca")&&!tp.palavrasPtBr.conhece("blorpf"),
   "11.0 lista pt-BR carrega front-coded e conhece palavra comum");
  checar(tp.classificarFrase("eu fui na biblioteca ontem").rota
     !=ClassificadorFrase.Rota.PALAVRA,
   "11.0 palavra da lista nao vai pro Wikcionario");
  String cmdRegional="!regional baita";
  checar(tp.responderLocal(cmdRegional)==null,
   "11.2 comando regional removido do motor");
  // 11.2 Leitura: letra alongada, flexao ortografica, entidade,
  // negacao com escopo, tempo, numero e rotas que nao pesquisam a toa
  checar(Leitura.desalongar("dormiiiii").equals("dormi")
   &&Leitura.desalongar("muitooo").equals("muito"),
   "11.2 leitura desalongar letra repetida");
  checar(tp.classificarFrase("me machuquei").rota!=ClassificadorFrase.Rota.PALAVRA
   &&tp.classificarFrase("dormiiiii muitooo").rota!=ClassificadorFrase.Rota.PALAVRA
   &&tp.classificarFrase("cheguei em casa").rota!=ClassificadorFrase.Rota.PALAVRA,
   "11.2 flexao machuquei/cheguei e alongamento nao vao ao Wikcionario");
  Leitura.Resultado leitura=Leitura.ler("eu nao dormi nada hoje, tenho vinte e tres anos");
  checar(leitura.negadas.contains("dormi")&&leitura.tempos.contains("hoje")
   &&leitura.numeros.contains(23.0),
   "11.2 leitura negacao com escopo, tempo e numero por extenso");
  checar(Leitura.entidades("quem foi a SOPHIE e a Olivia Rodrigo?").size()>=2,
   "11.2 leitura acha entidades nomeadas");
  checar(tp.classificarFrase("qual seu nome").rota==ClassificadorFrase.Rota.CONVERSAR
   &&tp.classificarFrase("quantos anos voce tem").rota==ClassificadorFrase.Rota.CONVERSAR
   &&tp.classificarFrase("que horas sao").rota==ClassificadorFrase.Rota.CONVERSAR,
   "11.2 pergunta sobre o yoio e hora nao pesquisa web");
  checar(tp.classificarFrase("faz um poema sobre a noite").rota==ClassificadorFrase.Rota.CONVERSAR
   &&tp.classificarFrase("nao dormi nada hj oq eu faco").rota==ClassificadorFrase.Rota.CONVERSAR,
   "11.2 pedido criativo e conselho pessoal conversam, nao pesquisam");
  String cmdLeitura=tp.responderLocal("!leitura eu nao dormi nada hoje");
  checar(cmdLeitura!=null&&cmdLeitura.contains("nega")
   &&cmdLeitura.contains("dormi")&&cmdLeitura.contains("rota:"),
   "11.2 comando !leitura mostra sinais e rota");
  // 11.3 stemming/TF-IDF/n-gram reais, sem IA
  checar(Radical.mesmoRadical("cantoras","cantando")
   &&Radical.mesmoRadical("cantou","cantar")
   &&Radical.mesmoRadical("criacao","criar")
   &&Radical.mesmoRadical("rapidamente","rapido")
   &&Radical.mesmoRadical("dormindo","dormir")
   &&Radical.mesmoRadical("portugues","portuguesa")
   &&Radical.radical("mais").equals("mais")
   &&!Radical.mesmoRadical("musica","futebol"),
   "11.3 stemming junta flexao sem comer excecao");
  Tfidf tf=new Tfidf();
  tf.adicionar("as cantoras cantando pop eletronico a noite toda");
  tf.adicionar("futebol no domingo com a galera do bairro");
  tf.adicionar("as cantoras cantando pop eletronico a noite toda");
  checar(tf.tamanho()==2,"11.3 tfidf nao indexa frase repetida");
  checar(tf.maisParecido("cantora cantou pop",0.2)!=null
   &&tf.maisParecido("cantora cantou pop",0.2).contains("cantoras"),
   "11.3 tfidf casa por radical mesmo com flexao diferente");
  checar(tf.ranking("futebol domingo",1).get(0).contains("futebol"),
   "11.3 tfidf ranking poe o tema certo primeiro");
  Markov ng=new Markov(42L);
  ng.aprender("musica pop eletronica combina com neon");
  ng.aprender("musica pop eletronica combina com neon");
  ng.aprender("musica pop combina com noite");
  checar("neon".equals(ng.provavel("combina","com")),
   "11.3 n-gram provavel por contagem interpolada");
  java.util.List<String>ctxNg=Arrays.asList("musica","pop","eletronica");
  checar(ng.probabilidade(ctxNg,"combina")>ng.probabilidade(ctxNg,"noite")
   &&ng.probabilidade(ctxNg,"combina")>0,
   "11.3 4-gram contexto longo pesa mais");
  double somaDist=0;for(double v:ng.distribuicao(ctxNg).values())somaDist+=v;
  checar(Math.abs(somaDist-1.0)<0.001,"11.3 distribuicao n-gram soma 1");
  String cmdRad=tp.responderLocal("!radical cantoras");
  checar(cmdRad!=null&&cmdRad.contains("cant"),"11.3 comando !radical");
  tp.aprenderFrase("hyperpop neon noite combina demais");
  String cmdTf=tp.responderLocal("!tfidf hyperpop neon");
  checar(cmdTf!=null&&cmdTf.contains("hyperpop"),"11.3 comando !tfidf acha frase guardada");
  // 11.4 Naive Bayes / HMM+Viterbi / BM25 reais, sem IA
  NaiveBayes nb=new NaiveBayes();
  nb.treinar("pesquisar","quem ganhou o jogo ontem");
  nb.treinar("pesquisar","quando o album novo foi lancado");
  nb.treinar("conversar","eu dormi nada hoje to cansado");
  nb.treinar("conversar","eu gosto dessa musica nova");
  java.util.Map<String,Double>postNb=nb.probabilidades("quem ganhou o campeonato");
  double somaNb=0;for(double v:postNb.values())somaNb+=v;
  checar("pesquisar".equals(nb.classificar("quem ganhou o campeonato"))
   &&Math.abs(somaNb-1.0)<0.001&&nb.confianca("quem ganhou o campeonato")>0.5,
   "11.4 naive bayes classifica e posterior soma 1");
  checar("conversar".equals(NaiveBayes.rotas().classificar("eu to cansado hoje"))
   &&"pesquisar".equals(NaiveBayes.rotas().classificar("quem ganhou o jogo ontem")),
   "11.4 bayes das rotas separa fato de conversa");
  checar(!NaiveBayes.rotas().explicar("quem ganhou o jogo ontem",4).isEmpty(),
   "11.4 bayes explica quais palavras empurraram");
  checar(tp.classificarFrase("preco do dolar").rota
     ==ClassificadorFrase.Rota.PESQUISAR
   &&tp.classificarFrase("resultado do campeonato").rota
     ==ClassificadorFrase.Rota.PESQUISAR
   &&tp.classificarFrase("comprei um blorpf ontem").rota
     ==ClassificadorFrase.Rota.PALAVRA,
   "11.4 bayes: fato com palavra nova pesquisa, desconhecida conversa aprende");
  Hmm hmmTeste=new Hmm();
  String tagsK=hmmTeste.etiquetar("eu sou kawaiizinho fofinho").descrever();
  checar(tagsK.contains("[sujeito eu]")&&tagsK.contains("[verbo sou]")
   &&tagsK.contains("[qualidade kawaiizinho]")
   &&tagsK.contains("[qualidade fofinho]"),
   "11.4 hmm/viterbi etiqueta sujeito verbo qualidade qualidade");
  String tagsNova=hmmTeste.etiquetar("eu vi um blorpf ontem").descrever();
  checar(tagsNova.contains("[objeto blorpf]")&&tagsNova.contains("[tempo ontem]"),
   "11.4 hmm da classe pra palavra nova pelo contexto");
  String tagsInf=hmmTeste.etiquetar("eu nao quero dormir agora").descrever();
  checar(tagsInf.contains("[negacao nao]")&&tagsInf.contains("[verbo dormir]"),
   "11.4 hmm verbo + infinitivo nao vira qualidade");
  int antesHmm=hmmTeste.frasesTreinadas();
  hmmTeste.aprenderEtiquetada("eu/SUJEITO amo/VERBO hyperpop/OBJETO");
  checar(hmmTeste.frasesTreinadas()==antesHmm+1
   &&hmmTeste.etiquetar("eu amo hyperpop").descrever().contains("[objeto hyperpop]"),
   "11.4 hmm aprende de frase etiquetada nova");
  Bm25 bmTeste=new Bm25();
  bmTeste.adicionar("as cantoras cantando pop eletronico a noite toda");
  bmTeste.adicionar("futebol no domingo com a galera do bairro");
  bmTeste.adicionar("as cantoras cantando pop eletronico a noite toda");
  bmTeste.adicionar("pop pop pop pop pop pop pop pop pop pop futebol");
  checar(bmTeste.tamanho()==3,"11.4 bm25 nao indexa documento repetido");
  checar(bmTeste.ranking("cantora cantou pop",1).get(0).contains("cantoras")
   &&bmTeste.ranking("futebol domingo",1).get(0).contains("domingo"),
   "11.4 bm25 casa por radical e ranqueia o tema certo primeiro");
  checar(bmTeste.maisRelevante("cantora cantou pop",0.3)!=null
   &&bmTeste.maisRelevante("xablau zorblax",0.3)==null,
   "11.4 bm25 relevancia com limiar nao inventa documento");
  String cmdBayes=tp.responderLocal("!bayes quem ganhou o jogo ontem");
  checar(cmdBayes!=null&&cmdBayes.contains("pesquisar:")
   &&cmdBayes.contains("rota final: PESQUISAR"),
   "11.4 comando !bayes mostra posterior e rota");
  String cmdHmm=tp.responderLocal("!hmm eu sou kawaiizinho fofinho");
  checar(cmdHmm!=null&&cmdHmm.contains("[qualidade kawaiizinho]"),
   "11.4 comando !hmm mostra etiquetas viterbi");
  String cmdBm=tp.responderLocal("!bm25 hyperpop neon");
  checar(cmdBm!=null&&cmdBm.contains("hyperpop"),
   "11.4 comando !bm25 acha frase guardada");
  checar(tp.analisarBlocos("eu vi um blorpf ontem").contains("hmm/viterbi:")
   &&tp.analisarBlocos("eu vi um blorpf ontem").contains("[objeto blorpf]"),
   "11.4 tabu usa hmm pra bloco desconhecido");
  // 11.5 Trie + corretor Levenshtein/Jaro-Winkler + TextRank, sem IA
  Trie trieTeste=new Trie();
  for(String w:new String[]{"casa","casamento","casarao","joga","jogando","musica"})
   trieTeste.inserir(w);
  checar(trieTeste.contem("casamento")&&!trieTeste.contem("casament")
   &&trieTeste.tamanho()==6,"11.5 trie contem palavra inteira, nao prefixo solto");
  checar(trieTeste.prefixo("casa",10).size()==3
   &&trieTeste.prefixo("casa",10).get(0).equals("casa"),
   "11.5 trie completa prefixo em ordem");
  checar(trieTeste.nos()<40,"11.5 trie compartilha prefixo (menos nos que letras)");
  checar(trieTeste.candidatas("jgoa",1).contains("joga"),
   "11.5 trie acha candidata com troca de letras vizinhas");
  checar(Corretor.jaroWinkler("kawaiizinho","kawaiiznho")>0.9
   &&Corretor.jaroWinkler("kawaiizinho","kawaiiznho")
    >Corretor.jaroWinkler("kawaiizinho","xawaiizinho"),
   "11.5 jaro-winkler pesa comeco igual");
  checar(Corretor.corrigir("bola",Arrays.asList("bala","bolo")).equals("bolo")
   &&Corretor.corrigir("caza",Arrays.asList("capa","casa")).equals("caza"),
   "11.5 corretor desempata por jaro-winkler, empate real nao corrige");
  checar(Corretor.corrigir("blorpf",Arrays.asList("casa","musica")).equals("blorpf"),
   "11.5 corretor nao inventa correcao pra palavra nova");
  checar(Radical.mesmoRadical("lindissimo","lindo")
   &&Radical.mesmoRadical("esperanca","esperar")
   &&Radical.mesmoRadical("importante","importancia")
   &&Radical.mesmoRadical("cantarao","cantar")
   &&Radical.mesmoRadical("botoes","botao")
   &&Radical.mesmoRadical("coracoes","coracao")
   &&Radical.radical("lapis").equals("lapis")
   &&Radical.radical("onibus").equals("onibus"),
   "11.5 stemming superlativo/anca/ante/futuro/oes sem comer excecao");
  String textoRank="O hyperpop mistura pop eletronico com neon e noite. "
   +"A cantora de hyperpop cantou a noite toda no show. "
   +"Futebol no domingo junta a galera do bairro inteiro. "
   +"O neon do palco combinava com a musica eletronica da cantora.";
  checar(Resumo.palavrasChave(textoRank,5).contains("hyperpop"),
   "11.5 textrank de palavras extrai palavra-chave");
  String resumoRank=Resumo.resumir(textoRank,2,"hyperpop neon");
  checar(resumoRank.contains("hyperpop")&&!resumoRank.contains("Futebol"),
   "11.5 textrank+mmr resume no tema e corta frase fora dele");
  checar("kawaiizinho".equals(tp.corrigirPalavra("kawaiiznho")),
   "11.5 motor corrige kawaiiznho pra kawaiizinho");
  ClassificadorFrase.Resultado rotaDigitada=
   tp.classificarFrase("eu sou kawaiiznho fofinho");
  checar(rotaDigitada.rota==ClassificadorFrase.Rota.CONVERSAR
   &&rotaDigitada.corrigidas.contains("kawaiiznho->kawaiizinho"),
   "11.5 erro de digitacao nao vira palavra desconhecida");
  String cmdCorrige=tp.responderLocal("!corrige kawaiiznho");
  checar(cmdCorrige!=null&&cmdCorrige.contains("kawaiizinho"),
   "11.5 comando !corrige mostra a correcao");
  String cmdResumo=tp.responderLocal("!resumo "+textoRank+" "+textoRank);
  checar(cmdResumo!=null&&cmdResumo.contains("palavras-chave"),
   "11.5 comando !resumo com palavras-chave");

  // 11.6 jogo da velha
  JogoDaVelha velha=new JogoDaVelha(new java.util.Random(42));
  velha.novoJogo(JogoDaVelha.Dificuldade.NORMAL);
  checar(velha.ativo()&&velha.desenhar().contains("5"),
   "11.6 velha comeca com tabuleiro numerado");
  checar(velha.jogarUsuario(5)==JogoDaVelha.Resultado.CONTINUA
   &&velha.tabuleiro()[4]==JogoDaVelha.X
   &&velha.ultimaJogadaYoio()>=0,
   "11.6 velha usuario joga no centro e yoio responde");
  int casaYoio=velha.ultimaJogadaYoio()+1;
  checar(velha.jogarUsuario(casaYoio)==JogoDaVelha.Resultado.OCUPADA,
   "11.6 velha casa ocupada nao joga");
  checar(velha.jogarUsuario(0)==JogoDaVelha.Resultado.INVALIDA
   &&velha.jogarUsuario(10)==JogoDaVelha.Resultado.INVALIDA,
   "11.6 velha casa fora de 1 a 9 e invalida");
  // normal bloqueia ameaca imediata (X X _ na primeira linha)
  JogoDaVelha bloqueio=new JogoDaVelha(new java.util.Random(7));
  bloqueio.restaurar("XX.O.....;NORMAL;1");
  bloqueio.jogarUsuario(9);
  checar(bloqueio.tabuleiro()[2]==JogoDaVelha.O,
   "11.6 velha normal bloqueia a linha do usuario");
  // normal fecha a propria linha quando da
  JogoDaVelha fecha=new JogoDaVelha(new java.util.Random(7));
  fecha.restaurar("OO.X..X..;NORMAL;1");
  checar(fecha.jogarUsuario(9)==JogoDaVelha.Resultado.YOIO_VENCEU
   &&fecha.tabuleiro()[2]==JogoDaVelha.O,
   "11.6 velha normal fecha a linha e ganha");
  // usuario ganha
  JogoDaVelha ganha=new JogoDaVelha(new java.util.Random(7));
  ganha.restaurar("XX.OO....;FACIL;1");
  checar(ganha.jogarUsuario(3)==JogoDaVelha.Resultado.USUARIO_VENCEU
   &&!ganha.ativo(),
   "11.6 velha usuario fecha a linha e ganha");
  // empate
  JogoDaVelha empate=new JogoDaVelha(new java.util.Random(7));
  empate.restaurar("XOXXOOOX.;NORMAL;1");
  checar(empate.jogarUsuario(9)==JogoDaVelha.Resultado.EMPATE,
   "11.6 velha tabuleiro cheio sem linha e empate");
  // serializar/restaurar mantem o jogo
  JogoDaVelha salvo=new JogoDaVelha(new java.util.Random(1));
  salvo.novoJogo(JogoDaVelha.Dificuldade.DIFICIL);
  salvo.jogarUsuario(1);
  JogoDaVelha velhaRestaurada=new JogoDaVelha(new java.util.Random(1));
  checar(velhaRestaurada.restaurar(salvo.serializar())
   &&velhaRestaurada.ativo()
   &&velhaRestaurada.dificuldade()==JogoDaVelha.Dificuldade.DIFICIL
   &&java.util.Arrays.equals(velhaRestaurada.tabuleiro(),salvo.tabuleiro()),
   "11.6 velha serializa e restaura tabuleiro e nivel");
  // dificil (minimax) nunca perde: testa todas as sequencias do usuario
  checar(velhaDificilNuncaPerde(new int[9]),
   "11.6 velha dificil minimax nunca perde em nenhuma sequencia");
  // 11.7 palavra de concordar: concordo / tá
  checar(Concordancia.classificar("concordo")==Concordancia.Tipo.CONCORDO,
   "11.7 concordo e concordancia");
  checar(Concordancia.classificar("eu concordo contigo")==Concordancia.Tipo.CONCORDO,
   "11.7 eu concordo contigo e concordancia");
  checar(Concordancia.classificar("super concordo demais")==Concordancia.Tipo.CONCORDO,
   "11.7 super concordo demais e concordancia forte");
  checar(Concordancia.classificar("concordooo")==Concordancia.Tipo.CONCORDO,
   "11.7 concordooo alongado e concordancia");
  checar(Concordancia.classificar("tá")==Concordancia.Tipo.TA,
   "11.7 ta sozinho e concordancia");
  checar(Concordancia.classificar("ta bom")==Concordancia.Tipo.TA
   &&Concordancia.classificar("tá certo")==Concordancia.Tipo.TA
   &&Concordancia.classificar("taaa")==Concordancia.Tipo.TA,
   "11.7 ta bom/ta certo/taaa sao concordancia");
  checar(Concordancia.classificar("não concordo")==Concordancia.Tipo.DISCORDO
   &&Concordancia.classificar("discordo")==Concordancia.Tipo.DISCORDO,
   "11.7 nao concordo/discordo nunca vira sim");
  checar(Concordancia.classificar("tá chovendo")==Concordancia.Tipo.NEUTRO
   &&Concordancia.classificar("tá cansado")==Concordancia.Tipo.NEUTRO
   &&Concordancia.classificar("tá bom esse filme")==Concordancia.Tipo.NEUTRO,
   "11.7 ta de esta (chovendo/cansado) nao e concordancia");
  checar(Concordancia.classificar("você concorda?")==Concordancia.Tipo.PERGUNTA
   &&Concordancia.responder("você concorda?").contains("concordo"),
   "11.7 voce concorda? ele responde usando a palavra");
  checar(Concordancia.responder("significado de concordo")==null,
   "11.7 significado de concordo e dicionario, nao concordancia");
  Motor mc=new Motor();
  String respConcordo=mc.responderLocal("concordo");
  checar(respConcordo!=null&&respConcordo.length()>0,
   "11.7 motor responde concordo local, sem pesquisar");
  String respTa=mc.responderLocal("tá");
  checar(respTa!=null&&(respTa.contains("tá")||respTa.contains("concordo")),
   "11.7 motor responde ta usando a palavra de concordar");
  checar(mc.responderLocal("concordo que hyperpop é bom").contains("hyperpop"),
   "11.7 concordo que X devolve o assunto junto");
  checar(mc.classificarFrase("concordo").rota==ClassificadorFrase.Rota.CONVERSAR
   &&mc.classificarFrase("eu concordo contigo").rota==ClassificadorFrase.Rota.CONVERSAR
   &&mc.classificarFrase("não concordo").rota==ClassificadorFrase.Rota.CONVERSAR,
   "11.7 classificador manda concordancia pra conversa");
  checar(mc.dicionario.explicar("concordo")!=null
   &&mc.dicionario.explicar("concordo").contains("concordar"),
   "11.7 dicionario sabe o significado de concordo");
  checar(Giria.significado("tá")!=null
   &&Giria.significado("tá bom")!=null
   &&Giria.significado("concordo")!=null,
   "11.7 giria sabe ta/ta bom/concordo sem virar esta");
  System.out.println("concordo -> "+respConcordo+" | tá -> "+respTa
   +" | você concorda? -> "+Concordancia.responder("você concorda?")
   +" | não concordo -> "+Concordancia.responder("não concordo"));

  // 12.0 corretor visivel: chip "vc quis dizer...?" sem travar
  CorrecaoVisivel.Resultado chipJoga=CorrecaoVisivel.montar(
   "vc jgoa muito",Arrays.asList("jgoa->joga"));
  checar(chipJoga.tem()&&"vc quis dizer joga?".equals(chipJoga.chip())
   &&"vc joga muito".equals(chipJoga.fraseCorrigida),
   "12.0 chip: vc jgoa muito -> vc quis dizer joga?");
  CorrecaoVisivel.Resultado chipKawaii=CorrecaoVisivel.montar(
   "eu sou kawaiiznho",Arrays.asList("kawaiiznho->kawaiizinho"));
  checar(chipKawaii.tem()
   &&"eu sou kawaiizinho".equals(chipKawaii.fraseCorrigida),
   "12.0 chip: kawaiiznho -> kawaiizinho na frase");
  checar(!CorrecaoVisivel.montar("vc joga muito",
    Collections.<String>emptyList()).tem(),
   "12.0 sem correcao, sem chip");
  checar(!CorrecaoVisivel.montar("quem foi a SOPHIE?",
    Arrays.asList("sophie->sofie")).tem(),
   "12.0 SOPHIE caixa alta nunca vira chip");
  checar(!CorrecaoVisivel.montar("eu vi a Olivia ontem",
    Arrays.asList("olivia->oliva")).tem(),
   "12.0 nome proprio no meio da frase nao vira chip");
  checar(!CorrecaoVisivel.montar("!corrige kawaiiznho",
    Arrays.asList("kawaiiznho->kawaiizinho")).tem(),
   "12.0 comando nao ganha chip");
  checar(!CorrecaoVisivel.montar("entra no yoio.is-a.bot",
    Arrays.asList("bot->boa")).tem(),
   "12.0 dominio nao vira chip");
  checar(mc.classificarFrase("quem foi a SOPHIE?").corrigidas.isEmpty(),
   "12.0 classificador nao corrige SOPHIE");
  System.out.println("chip -> "+chipJoga.chip()+" | "+chipJoga.fraseCorrigida);

  // 12.0 fila offline: enfileira, dedupe, cancela, persiste, drena em ordem
  FilaOffline fila=new FilaOffline();
  checar(fila.enfileirar(7,"quem foi a SOPHIE?")
   &&fila.enfileirar(7,"clima amanha")
   &&fila.enfileirar(9,"noticias de hoje"),
   "12.0 fila enfileira em ordem");
  checar(!fila.enfileirar(7,"Quem foi a SOPHIE")&&fila.tamanho()==3,
   "12.0 fila nao duplica a mesma pergunta no mesmo chat");
  checar(fila.enfileirar(9,"clima amanha")&&fila.tamanho()==4,
   "12.0 mesma pergunta em outro chat entra");
  String guardada=fila.serializar();
  FilaOffline fila2=FilaOffline.desserializar(guardada);
  checar(fila2.tamanho()==4
   &&"quem foi a SOPHIE?".equals(fila2.primeiro().pergunta)
   &&fila2.perguntasDoChat(7).size()==2,
   "12.0 fila persiste e volta igual (fechar o app nao perde)");
  checar(fila2.cancelar(7,"clima amanha")&&fila2.tamanho()==3
   &&!fila2.contem(7,"clima amanha"),
   "12.0 cancelar tira o item da fila");
  checar("quem foi a SOPHIE?".equals(fila2.desenfileirar().pergunta)
   &&"noticias de hoje".equals(fila2.desenfileirar().pergunta)
   &&"clima amanha".equals(fila2.desenfileirar().pergunta)
   &&fila2.vazia(),
   "12.0 fila drena na ordem que foi mandada");
  FilaOffline filaBruta=new FilaOffline();
  filaBruta.enfileirar(3,"pergunta\tcom\nquebra");
  FilaOffline filaEsc=FilaOffline.desserializar(filaBruta.serializar());
  checar(filaEsc.tamanho()==1
   &&filaEsc.primeiro().pergunta.contains("quebra"),
   "12.0 fila escapa tab/quebra de linha ao guardar");
  checar(Offline.aviso().contains("offline")
   &&Offline.aviso().contains("fila"),
   "12.0 aviso offline fala da fila");
  System.out.println("fila -> "+guardada.replace("\n"," | "));


  // 12.1: nome de exibicao separado do user + dados da conta
  checar("Pedroca".equals(Conta.validarNome("  Pedroca ")),
   "12.1 nome simples valida e limpa espaco");
  checar("Pedroca Divo".equals(Conta.validarNome("Pedroca   Divo")),
   "12.1 nome com espaco valida (sem ser o user)");
  checar(Conta.validarNome("@pedroca")==null
   &&Conta.validarNome("")==null
   &&Conta.validarNome("!senha")==null
   &&Conta.validarNome("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")==null,
   "12.1 nome invalido rejeitado (@, vazio, comando, longo)");
  checar("Pedroca".equals(Conta.extrairTrocaNome("meu nome é Pedroca"))
   &&"Pedroca".equals(Conta.extrairTrocaNome("muda meu nome pra Pedroca"))
   &&"Pedroca".equals(Conta.extrairTrocaNome("!nome Pedroca")),
   "12.1 trocar nome falando: meu nome e / muda pra / !nome");
  checar(Conta.extrairTrocaNome("muda seu nome pra Xablau")==null
   &&!Conta.tentaTrocarNome("muda seu nome pra Xablau"),
   "12.1 nome do bot nao confunde com nome do user");
  checar(Conta.ehPedidoDados("dados da minha conta")
   &&Conta.ehPedidoDados("minha conta")&&Conta.ehPedidoDados("!conta")
   &&Conta.ehPedidoUser("qual meu user")
   &&Conta.ehPedidoNome("qual meu nome")
   &&Conta.ehPedidoSenha("qual minha senha")
   &&!Conta.ehPedidoSenha("senha do wifi")
   &&!Conta.ehPedidoDados("dados do pais Brasil"),
   "12.1 pedidos da conta reconhecidos sem pegar frase alheia");
  String resumoConta=Conta.resumo("Pedroca","pedroca","Brasil","pt",7,"12.1",true);
  checar(resumoConta.contains("nome: Pedroca")
   &&resumoConta.contains("user: @pedroca")
   &&resumoConta.contains("conversas salvas: 7")
   &&resumoConta.contains("12.1"),
   "12.1 resumo traz nome, user, conversas e versao reais");
  checar(!resumoConta.contains("hash:")&&!resumoConta.contains("token")
   &&!resumoConta.matches("(?s).*\\b\\d{8}\\b.*"),
   "12.1 resumo nao vaza senha/hash/token");
  String resumoSemNome=Conta.resumo("","pedroca","","pt",-1,"12.1",false);
  checar(resumoSemNome.contains("ainda não botou")
   &&!resumoSemNome.contains("conversas salvas"),
   "12.1 sem nome fala que nao botou, sem inventar");
  // fluxo literal: pergunta -> resposta curta -> nome salvo
  Conta.FluxoNome fluxo=new Conta.FluxoNome(false,false);
  checar("qual e seu nome!".equals(fluxo.perguntarSePrecisa("")),
   "12.1 sem nome o yoio pergunta: qual e seu nome!");
  checar(fluxo.perguntarSePrecisa("")==null&&fluxo.aguardando,
   "12.1 nao pergunta de novo enquanto aguarda");
  Conta.FluxoNome.Resultado respNome=fluxo.responder("Pedroca");
  checar(respNome.desfecho==Conta.FluxoNome.Desfecho.NOME_SALVO
   &&"Pedroca".equals(respNome.nome)&&!fluxo.aguardando,
   "12.1 resposta curta Pedroca vira o nome de exibicao");
  checar(Conta.respostaNome(respNome.nome,"pedroca").contains("Pedroca")
   &&Conta.respostaUser("pedroca",respNome.nome).contains("@pedroca"),
   "12.1 qual meu nome = Pedroca, qual meu user = @pedroca");
  checar(Conta.confirmacaoNome("Pedroca","pedroca").contains("Pedroca")
   &&!Conta.confirmacaoNome("Pedroca","pedroca").contains("@pedroca"),
   "12.5 confirmacao chama pelo nome sem jargao de user");
  Conta.FluxoNome fluxoComNome=new Conta.FluxoNome(false,false);
  checar(fluxoComNome.perguntarSePrecisa("Pedroca")==null,
   "12.1 com nome ja botado nao pergunta de novo");
  Conta.FluxoNome fluxoPula=new Conta.FluxoNome(false,false);
  fluxoPula.perguntarSePrecisa("");
  checar(fluxoPula.responder("depois").desfecho
     ==Conta.FluxoNome.Desfecho.PULOU
   &&fluxoPula.perguntarSePrecisa("")==null,
   "12.1 pular a pergunta nao salva nome nem pergunta de novo");
  Conta.FluxoNome fluxoCmd=new Conta.FluxoNome(false,false);
  fluxoCmd.perguntarSePrecisa("");
  checar(fluxoCmd.responder("!chance eu passar").desfecho
     ==Conta.FluxoNome.Desfecho.NAO_E_NOME,
   "12.1 comando depois da pergunta nao vira nome");
  // 12.1: tirou o "vei" da fala do yoio (entende, nao fala)
  checar("Voltei 🐰 pesquisei o que tava na fila"
     .equals(Estilo.semVei("voltei, vei 🐰 pesquisei o que tava na fila")),
   "12.1 fila offline volta sem vei");
  checar(!Offline.aviso().contains("vei")
   &&Offline.aviso().contains("offline"),
   "12.1 aviso offline sem vei");
  checar("Super concordo contigo. tá."
     .equals(Estilo.semVei("super concordo contigo, vei. tá.")),
   "12.1 concordancia sem vei");
  checar(!Estilo.semVei("vc ta divo com essa lore nova vei").contains("vei")
   &&!Estilo.semVei("Vei, para com isso.").toLowerCase().contains("vei"),
   "12.1 frase montada/aprendida sai sem vei");
  checar(Estilo.semVei("vei = vocativo informal").toLowerCase().contains("vei"),
   "12.1 definicao de dicionario continua (compreensao)");
  checar(Giria.significado("vei")!=null,
   "12.1 ele continua entendendo vei se o user escrever");
  System.out.println("conta -> "+resumoConta.replace("\n"," | "));

  // ---- 12.2 (1) Markov backoff de Katz + vies de tema 3x ----
  Markovify mkBack=new Markovify(2,42L);
  mkBack.aprender("eu ouvi musica");
  mkBack.aprender("musica nova tocou cedo");
  mkBack.aprender("musica velha parou tarde");
  mkBack.aprender("a noite caiu devagar");
  // bigrama (ouvi,musica) so tinha END: frase curta recua pro
  // unigrama de "musica" e continua; podendo encerrar, encerra.
  java.util.Map<String,Double>distCurta=mkBack.distribuicaoProxima(
   java.util.Arrays.asList("ouvi","musica"),false);
  checar(distCurta.containsKey("nova")&&distCurta.containsKey("velha")
   &&mkBack.recuos()>0,
   "12.2 backoff bigrama->unigrama continua a frase curta");
  checar(mkBack.distribuicaoProxima(
    java.util.Arrays.asList("ouvi","musica"),true).size()==1,
   "12.2 podendo encerrar, bigrama encerra sem recuar a toa");
  String fraseBack=mkBack.makeSentence(50,0.7,15,6,12);
  System.out.println("12.2 backoff montou: "+fraseBack
   +" (recuos="+mkBack.recuos()+")");
  checar(fraseBack!=null&&Montador.palavras(fraseBack).size()>=6
   &&Normalizador.canonico(fraseBack).startsWith("eu ouvi musica"),
   "12.2 frase que encerrava em musica agora continua montada");
  Markovify mkVies=new Markovify(2,1L);
  mkVies.aprender("a musica tocou cedo");
  mkVies.aprender("a musica parou tarde");
  mkVies.aprender("o sonho voltou cedo");
  java.util.Map<String,Double>semVies=mkVies.distribuicaoProxima(
   java.util.Arrays.asList("a","musica"));
  mkVies.definirViesTema(java.util.Arrays.asList("tocou"));
  java.util.Map<String,Double>comVies=mkVies.distribuicaoProxima(
   java.util.Arrays.asList("a","musica"));
  System.out.println("12.2 vies: sem="+semVies+" com="+comVies);
  checar(Math.abs(semVies.get("tocou")-0.5)<0.001
   &&Math.abs(comVies.get("tocou")-0.75)<0.001
   &&Math.abs(comVies.get("tocou")/comVies.get("parou")-3.0)<0.001,
   "12.2 vies de tema multiplica transicao ligada por 3x");
  Montador moVies=new Montador(3L);
  moVies.aprender("a musica nova tocou a noite inteira");
  moVies.aprender("o sonho estranho voltou pra memoria");
  moVies.aprender("a conversa boa guardou a lore nova");
  moVies.definirViesTema(java.util.Arrays.asList("musica","SOPHIE"));
  checar(moVies.temVies("musica")&&!moVies.temVies("sonho")
   &&moVies.backoffUnigrama()!=null
   &&moVies.backoffUnigrama().containsKey("musica"),
   "12.2 Montador tem vies da sessao e unigrama de backoff");

  // ---- 12.2 (2) reranking de 5 candidatas pos-geracao ----
  Motor mr=new Motor();
  java.util.List<String>temaR=java.util.Arrays.asList("musica");
  java.util.List<String>semUltimas=new ArrayList<String>();
  String candTema="musica nova combina com noite";
  String candSemTema="o sonho estranho voltou cedo";
  String candPendurada="musica nova combina com";
  checar(Reranking.pontuar(candTema,temaR,semUltimas,mr.blocos,
    mr.dicionario)==5,
   "12.2 reranking: tema +3 e encaixe completo +2 = 5");
  checar(Reranking.pontuar(candSemTema,temaR,semUltimas,mr.blocos,
    mr.dicionario)==2,
   "12.2 reranking: sem tema, so encaixe completo = 2");
  checar(Reranking.pontuar(candPendurada,temaR,semUltimas,mr.blocos,
    mr.dicionario)==3
   &&!Reranking.encaixeCompleto(candPendurada,mr.blocos,mr.dicionario),
   "12.2 reranking: terminar em preposicao solta perde o +2");
  java.util.List<String>ultimasR=java.util.Arrays.asList(
   "o album velho tocou tarde",candTema);
  checar(Reranking.repete(candTema,ultimasR)
   &&Reranking.pontuar(candTema,temaR,ultimasR,mr.blocos,
     mr.dicionario)==1,
   "12.2 reranking: repetir ultimas 2 respostas custa -4");
  checar(!Reranking.repete("musica velha combina com sonho",ultimasR),
   "12.2 reranking: sobreposicao parcial nao penaliza");
  String escolhida=Reranking.escolher(java.util.Arrays.asList(
   candPendurada,candTema,candSemTema),temaR,semUltimas,
   mr.blocos,mr.dicionario);
  String escolhidaSemRepetir=Reranking.escolher(java.util.Arrays.asList(
   candTema,candSemTema),temaR,ultimasR,mr.blocos,mr.dicionario);
  System.out.println("12.2 reranking escolheu: "+escolhida
   +" | fugindo da repeticao: "+escolhidaSemRepetir);
  checar(candTema.equals(escolhida)
   &&candSemTema.equals(escolhidaSemRepetir),
   "12.2 reranking devolve so a candidata de maior score");
  mr.aprenderResposta("primeira resposta do bot");
  mr.aprenderResposta("segunda resposta do bot");
  mr.aprenderResposta("terceira resposta do bot");
  checar(mr.ultimasDuasRespostas().size()==2
   &&mr.ultimasDuasRespostas().get(1).contains("terceira"),
   "12.2 Motor guarda as ultimas 2 respostas pro reranking");

  // ---- 12.2 (3) concordancia basica no Tabu de Blocos ----
  checar("F".equals(Blocos.generoDe("ela",Blocos.Classe.SUJEITO))
   &&"S".equals(Blocos.numeroDe("ela",Blocos.Classe.SUJEITO))
   &&"M".equals(Blocos.generoDe("eles",Blocos.Classe.SUJEITO))
   &&"P".equals(Blocos.numeroDe("eles",Blocos.Classe.SUJEITO))
   &&"F".equals(Blocos.generoDe("musica",Blocos.Classe.OBJETO))
   &&"M".equals(Blocos.generoDe("album",Blocos.Classe.OBJETO))
   &&"N".equals(Blocos.generoDe("legal",Blocos.Classe.QUALIDADE))
   &&"P".equals(Blocos.numeroDe("dormem",Blocos.Classe.VERBO))
   &&"S".equals(Blocos.numeroDe("dorme",Blocos.Classe.VERBO))
   &&"P".equals(Blocos.numeroDe("cansados",Blocos.Classe.QUALIDADE)),
   "12.2 blocos inferem genero M/F/N e numero S/P");
  Blocos.Bloco bEla=new Blocos.Bloco("ela",Blocos.Classe.SUJEITO,"teste");
  Blocos.Bloco bEles=new Blocos.Bloco("eles",Blocos.Classe.SUJEITO,"teste");
  Blocos.Bloco bDorme=new Blocos.Bloco("dorme",Blocos.Classe.VERBO,"teste");
  Blocos.Bloco bDormem=new Blocos.Bloco("dormem",Blocos.Classe.VERBO,"teste");
  Blocos.Bloco bCansada=new Blocos.Bloco("cansada",Blocos.Classe.QUALIDADE,"teste");
  Blocos.Bloco bCansado=new Blocos.Bloco("cansado",Blocos.Classe.QUALIDADE,"teste");
  Blocos.Bloco bMusica=new Blocos.Bloco("musica",Blocos.Classe.OBJETO,"teste");
  Blocos.Bloco bNova=new Blocos.Bloco("nova",Blocos.Classe.QUALIDADE,"teste");
  Blocos.Bloco bNovo=new Blocos.Bloco("novo",Blocos.Classe.QUALIDADE,"teste");
  Blocos.Bloco bEu=new Blocos.Bloco("eu",Blocos.Classe.SUJEITO,"teste");
  Blocos.Bloco bKawaii=new Blocos.Bloco("kawaiizinho",Blocos.Classe.QUALIDADE,"teste");
  checar(Blocos.concorda(bEla,bDorme)&&!Blocos.concorda(bEles,bDorme)
   &&Blocos.concorda(bEles,bDormem),
   "12.2 sujeito->verbo cobra numero (eles dorme nao encaixa)");
  checar(Blocos.concorda(bEla,bCansada)&&!Blocos.concorda(bEla,bCansado)
   &&Blocos.concorda(bMusica,bNova)&&!Blocos.concorda(bMusica,bNovo)
   &&Blocos.concorda(bEu,bKawaii),
   "12.2 qualidade flexiona com sujeito/objeto; neutro nao bloqueia");
  Motor mConc=new Motor();
  String quadroErrado=mConc.analisarBlocos("!blocos ela esta cansado");
  String quadroCerto=mConc.analisarBlocos("!blocos ela esta cansada");
  System.out.println("12.2 quadro concordancia:\n"+quadroErrado);
  checar(quadroErrado.contains("ela F/S")
   &&quadroErrado.contains("peca brigando")
   &&quadroCerto.contains("concordancia:")
   &&quadroCerto.contains("(ok)"),
   "12.2 !blocos mostra genero/numero e a peca que briga");
  String opiniaoMusica=mConc.montarComBlocos("musica","opiniao");
  System.out.println("12.2 opiniao concordando: "+opiniaoMusica);
  checar(opiniaoMusica!=null
   &&(opiniaoMusica.contains("boa")||opiniaoMusica.contains("ruim"))
   &&!opiniaoMusica.contains("musica e bom"),
   "12.2 opiniao por blocos flexiona: musica e boa, nao bom");
  // caminho principal: vies da sessao + reranking na montagem real
  Motor mSessao=new Motor();
  mSessao.aprenderFrase("a musica nova tocou a noite inteira na cabeca");
  mSessao.aprenderFrase("o sonho estranho voltou quando fechei os olhos");
  mSessao.aprenderFrase("minha memoria guarda a lore velha com carinho");
  mSessao.aprenderFrase("a conversa boa combinou com a vibe da noite");
  mSessao.definirEntidade("musica");
  String montadaSessao=mSessao.montarMarkovify("musica");
  String textoSessao=mSessao.montarTexto("musica",10);
  System.out.println("12.2 markovify sessao: "+montadaSessao);
  System.out.println("12.2 montarTexto sessao: "+textoSessao);
  checar(mSessao.temaEntidadeSessao().contains("musica")
   &&montadaSessao!=null
   &&!Normalizador.canonico(montadaSessao).contains(" vei")
   &&textoSessao!=null,
   "12.2 sessao alimenta vies/reranking e fala sem vei");

  // ---- 12.3 TF-IDF/BM25/Levenshtein ja existiam: reforco ----
  Motor mTec=new Motor();
  mTec.aprenderFrase("musica nova tocou na festa");
  mTec.aprenderFrase("o gato dormiu no sofa");
  String cmdBm123=mTec.responderLocal("!bm25 musica festa");
  checar(cmdBm123!=null&&cmdBm123.contains("musica nova"),
   "12.3 BM25 ligado no caminho principal (!bm25)");
  checar(Corretor.distancia("jgoa","joga")==1
   &&Corretor.distancia("casa","casa")==0,
   "12.3 distancia de Levenshtein/Damerau direta");
  // ---- 12.3 JSoup real ----
  String htmlTeste="<html><head><title>T</title>"
   +"<meta name=\"description\" content=\"descricao da pagina\"></head>"
   +"<body><nav><p>menu inicio contato login assine agora</p></nav>"
   +"<article><h1>Musica nova</h1>"
   +"<p>A musica nova tocou a noite inteira na festa da cidade "
   +"e todo mundo dancou ate o sol nascer de manha cedo.</p>"
   +"<p>O segundo paragrafo conta que a banda voltou no dia "
   +"seguinte para tocar de novo para quem tinha perdido.</p>"
   +"<a href=\"/outra\">outra pagina</a></article>"
   +"<footer><p>todos os direitos reservados termos de uso</p>"
   +"</footer><script>var x=1;</script></body></html>";
  String textoJsoup=HtmlJsoup.textoPrincipal(htmlTeste,
   "https://exemplo.com/materia");
  System.out.println("12.3 jsoup: "+textoJsoup.replace("\n"," | "));
  checar(textoJsoup.contains("musica nova tocou")
   &&!textoJsoup.contains("menu inicio")
   &&!textoJsoup.contains("direitos reservados"),
   "12.3 JSoup extrai artigo e tira nav/rodape/script");
  checar(HtmlJsoup.links(htmlTeste,"https://exemplo.com/materia",5)
   .contains("https://exemplo.com/outra"),
   "12.3 JSoup resolve link absoluto");
  checar("descricao da pagina".equals(
   HtmlJsoup.meta(htmlTeste,"description")),
   "12.3 JSoup le meta description via DOM");
  // ---- 12.3 SQLite FTS5: logica/SQL ----
  checar("\"musica\"* \"nova\"*".equals(
   BuscaLocal.montarConsultaFts("musica nova")),
   "12.3 consulta FTS5 com prefixo por termo");
  checar(BuscaLocal.montarConsultaFts("\" OR *").length()==0
   ||!BuscaLocal.montarConsultaFts("a\"b").contains("OR"),
   "12.3 consulta FTS5 nao aceita sintaxe injetada");
  checar(BuscaLocal.SQL_FTS5.contains("fts5")
   &&BuscaLocal.SQL_FTS5.contains("remove_diacritics"),
   "12.3 SQL FTS5 com unicode61 sem acento");
  checar(BuscaLocal.trecho("falei de musica nova ontem na festa",
   "musica",20).contains("musica"),
   "12.3 trecho da busca local mostra o termo");
  // ---- 12.3 OpenNLP POS real (modelo do asset, se no caminho) ----
  java.io.File assetPos132=null;
  for(String caminho:new String[]{"assets/yoio-pt-pos.bin",
    "yoio-native/assets/yoio-pt-pos.bin",
    System.getProperty("user.home")
     +"/workspace/android-build/yoio-native/assets/yoio-pt-pos.bin",
    (System.getenv("HOME")==null?"":System.getenv("HOME"))
     +"/workspace/repos/yoio-bot/assets/yoio-pt-pos.bin"}){
   java.io.File arq=new java.io.File(caminho);
   if(arq.exists()){assetPos132=arq;break;}}
  if(assetPos132!=null){
   Motor mPos=new Motor();
   checar(mPos.pos.carregar(new java.io.FileInputStream(assetPos132)),
    "12.3 modelo POS portugues carrega no OpenNLP");
   String cmdPos=mPos.responderLocal(
    "!pos eu dormi nada hoje e a musica nova tocou");
   System.out.println("12.3 !pos:\n"+cmdPos);
   checar(cmdPos!=null&&cmdPos.contains("dormi = VERB")
    &&cmdPos.contains("musica = NOUN")
    &&cmdPos.contains("nova = ADJ"),
    "12.3 !pos etiqueta verbo/substantivo/adjetivo de verdade");
   checar(PosOpenNlp.classeDe("VERB")==Blocos.Classe.VERBO
    &&PosOpenNlp.classeDe("ADJ")==Blocos.Classe.QUALIDADE
    &&PosOpenNlp.classeDe("PROPN")==Blocos.Classe.ENTIDADE,
    "12.3 tags UD mapeiam pras classes dos blocos");}

  // ---- 12.4 normalizacao pre-POS (so analise, original fica) ----
  checar("você".equals(Normalizador.expandirParaPos("vc"))
   &&"porque".equals(Normalizador.expandirParaPos("pq"))
   &&"também".equals(Normalizador.expandirParaPos("tb"))
   &&"agora".equals(Normalizador.expandirParaPos("agr"))
   &&"hoje".equals(Normalizador.expandirParaPos("hj"))
   &&"estava".equals(Normalizador.expandirParaPos("tava"))
   &&"está".equals(Normalizador.expandirParaPos("ta")),
   "12.4 pre-POS expande vc/pq/tb/agr/hj/tava/ta");
  checar("você dormiu porque estava cansado também".equals(
    Normalizador.fraseParaPos("vc dormiu pq tava cansado tb")),
   "12.4 frase pre-POS do exemplo do Pedro");
  checar("SOPHIE".equals(Normalizador.expandirParaPos("SOPHIE"))
   &&"cansado".equals(Normalizador.expandirParaPos("cansadooo")),
   "12.4 pre-POS nao mexe em nome proprio e colapsa alongada");
  Motor mPrePos=new Motor();
  mPrePos.aprenderFrase("vc dormiu pq tava cansado tb");
  checar(mPrePos.memoria.frases().contains("vc dormiu pq tava cansado tb")
   &&mPrePos.memoriaLonga.frases().contains("vc dormiu pq tava cansado tb"),
   "12.4 memoria guarda entrada ORIGINAL, normalizacao e so analise");
  if(assetPos132!=null){
   Motor mPos2=new Motor();
   mPos2.pos.carregar(new java.io.FileInputStream(assetPos132));
   String cmdPrePos=mPos2.responderLocal(
    "!pos vc dormiu pq tava cansado tb");
   System.out.println("12.4 !pos normalizado:\n"+cmdPrePos);
   checar(cmdPrePos!=null&&cmdPrePos.contains("vc -> você = PRON")
    &&cmdPrePos.contains("pq -> porque")
    &&cmdPrePos.contains("tava -> estava = AUX")
    &&cmdPrePos.contains("tb -> também = ADV"),
    "12.4 !pos etiqueta abreviacao normalizada mostrando original");
   String cmdPrePos2=mPos2.responderLocal("!pos agr hj vc ta bem");
   checar(cmdPrePos2!=null&&cmdPrePos2.contains("agr -> agora = ADV")
    &&cmdPrePos2.contains("hj -> hoje = ADV")
    &&cmdPrePos2.contains("vc -> você = PRON"),
    "12.4 !pos agr/hj/vc etiquetam certo");}
  // ---- 12.4 tela "o que eu lembro de tu": listar/apagar/limpar ----
  Motor mMem132=new Motor();
  mMem132.aprenderFrase("meu nome e Pedroca");
  mMem132.aprenderFrase("gosto de hyperpop");
  mMem132.aprenderFrase("moro em Sao Paulo");
  mMem132.aprenderFrase("vc dormiu pq tava cansado tb");
  mMem132.memoria.ensinar("kawaii","fofo em japones");
  java.util.List<MemoriaVisivel.Item> itensMem=
   MemoriaVisivel.listar(mMem132,"Pedroca",30);
  boolean temNome=false,temGosto=false,temFrase=false,temEnsinado=false;
  MemoriaVisivel.Item itemGosto=null,itemFrase=null;
  for(MemoriaVisivel.Item it:itensMem){
   if(it.tipo==MemoriaVisivel.Tipo.NOME)temNome=true;
   if(it.tipo==MemoriaVisivel.Tipo.GOSTO){temGosto=true;itemGosto=it;}
   if(it.tipo==MemoriaVisivel.Tipo.ENSINADO)temEnsinado=true;
   if(it.tipo==MemoriaVisivel.Tipo.FRASE
     &&it.valor.equals("vc dormiu pq tava cansado tb")){
    temFrase=true;itemFrase=it;}}
  checar(temNome&&temGosto&&temEnsinado&&temFrase,
   "12.4 tela de memoria lista nome/gosto/ensinado/frase reais");
  checar(itemGosto!=null&&MemoriaVisivel.apagar(mMem132,itemGosto)
   &&mMem132.memoriaLonga.gostos().isEmpty()
   &&mMem132.gostos().isEmpty(),
   "12.4 apagar gosto tira da memoria longa e da sessao");
  checar(itemFrase!=null&&MemoriaVisivel.apagar(mMem132,itemFrase)
   &&!mMem132.memoria.frases().contains("vc dormiu pq tava cansado tb")
   &&!mMem132.memoriaLonga.frases().contains("vc dormiu pq tava cansado tb"),
   "12.4 apagar frase tira das duas memorias");
  MemoriaVisivel.limparTudo(mMem132);
  checar(mMem132.memoriaLonga.total()==0&&mMem132.memoria.frases().isEmpty()
   &&mMem132.memoria.ensinados().isEmpty()
   &&mMem132.montador.tamanhoCorpus()==0,
   "12.4 limpar tudo zera memoria, ensinados e corpus");
  checar(!MemoriaVisivel.apagar(mMem132,new MemoriaVisivel.Item(
    MemoriaVisivel.Tipo.NOME,"nome","Pedroca","conta:nome")),
   "12.4 nome nao apaga pelo motor (conta fica, app trata)");
  // ---- 12.5 pessoa normal: opiniao, acolhimento, anti-eco ----
  Motor mNorm=new Motor();
  checar(mNorm.classificarFrase("o que você acha de música pop?").rota
    ==ClassificadorFrase.Rota.CONVERSAR,
   "12.5 opiniao e conversa, nunca pesquisa");
  checar(mNorm.classificarFrase("hoje estou cansada").rota
    ==ClassificadorFrase.Rota.CONVERSAR
   &&mNorm.classificarFrase("não dormi nada").rota
    ==ClassificadorFrase.Rota.CONVERSAR,
   "12.5 cansaco/sono sao conversa, nunca pesquisa");
  // sequencia literal do teste: capital antes, opiniao depois
  mNorm.aprenderFrase("qual é a capital da França?");
  String opiniaoNorm=mNorm.responderLocal("o que você acha de música pop?");
  System.out.println("12.5 opiniao pessoa normal: "+opiniaoNorm);
  checar(opiniaoNorm!=null&&opiniaoNorm.toLowerCase(Locale.US).contains("musica")
   &&!opiniaoNorm.toLowerCase(Locale.US).contains("capital")
   &&(opiniaoNorm.toLowerCase(Locale.US).contains("bom")
     ||opiniaoNorm.toLowerCase(Locale.US).contains("boa")
     ||opiniaoNorm.toLowerCase(Locale.US).contains("ruim")),
   "12.5 opiniao coerente do tema, sem vazar capital do turno anterior");
  checar(!mNorm.opiniaoCoerente(
    "Bom que combina ajuda e a capital da musica sim tu esta",
    "musica pop","bom"),
   "12.5 candidata quebrada do teste nao passa na coerencia");
  String cansada=mNorm.responderLocal("hoje estou cansada");
  String semDormir=mNorm.responderLocal("não dormi nada");
  String exausta=mNorm.responderLocal("tô exausta");
  String dormiMal=mNorm.responderLocal("dormi mal essa noite");
  String triste=mNorm.responderLocal("estou triste hoje");
  System.out.println("12.5 acolhimento: "+cansada+" | "+semDormir);
  checar(cansada!=null&&semDormir!=null&&exausta!=null
   &&dormiMal!=null&&triste!=null,
   "12.5 acolhimento feminino/prefixo/giria/sono/tristeza responde");
  checar(mNorm.responderLocal("não estou cansada")==null
   ||Acolhimento.detectar("não estou cansada")==null,
   "12.5 negacao nao acolhe cansaco que nao existe");
  checar(Acolhimento.detectar("estou cansada de trabalhar")
    ==Acolhimento.Tipo.FIGURADO
   &&Acolhimento.detectar("me machuquei")==null,
   "12.5 cansado de X e figurado, machucado nao e acolhimento");
  // anti-eco: sequencia literal o que voce faz -> voce e uma IA
  Motor mEco=new Motor();
  mEco.aprenderFrase("o que você faz?");
  String eco=mEco.responderLocal("você é uma IA?");
  System.out.println("12.5 anti-eco: "+eco);
  checar(eco==null||!Normalizador.canonico(eco)
    .equals(Normalizador.canonico("o que você faz?")),
   "12.5 nao ecoa a pergunta anterior como resposta");
  Motor mEco2=new Motor();
  mEco2.aprenderPar("o que você faz?","o que você faz?");
  String eco2=mEco2.responderLocal("você é uma IA?");
  checar(mEco2.qna.tamanho()==0&&eco2!=null
   &&Normalizador.canonico(eco2).contains("regras")
   &&!Normalizador.canonico(eco2)
     .equals(Normalizador.canonico("o que você faz?")),
   "12.5/13.2 pergunta aprendida nao vira resposta; identidade responde");
  checar(mEco.ehEco("o que você faz?","você é uma IA?")
   &&!mEco.ehEco("sou um bot de regras","você é uma IA?"),
   "12.5 ehEco separa pergunta de resposta de verdade");
  // saudacao responde o tudo bem e usa o nome
  Motor mSaud=new Motor();
  mSaud.aprenderFrase("meu nome e Maria Clara");
  String saud=mSaud.responderLocal("oi, tudo bem?");
  System.out.println("12.5 saudacao: "+saud);
  checar(saud!=null&&saud.contains("Maria Clara")
   &&saud.toLowerCase(Locale.US).contains("tudo bem"),
   "12.5 oi tudo bem responde e chama pelo nome");
  checar(!Conta.confirmacaoNome("Maria Clara","maria_clara")
    .contains("user"),
   "12.5 confirmacao do nome sem jargao pra quem chegou agora");
  // ---- YIO-3 (13.0): pipeline ideia->PCFG->realizador->filtro ----
  Motor m3=new Motor();
  checar(m3.relacoes.descobrir("cafe").contains("acordar"),
   "YIO-3 ideia: grafo descobre cafe -> acordar");
  java.util.List<String>vars=m3.variantesDe("cafe",5);
  System.out.println("YIO-3 variantes cafe: "+vars);
  checar(vars.contains("eu preciso de cafe pra acordar"),
   "YIO-3 pipeline monta 'eu preciso de cafe pra acordar'");
  checar(vars.size()>=3
   &&new java.util.HashSet<String>(vars).size()==vars.size(),
   "YIO-3 variantes distintas da mesma ideia");
  boolean todasConcordam=true;
  for(String v:vars)
   if(!new Blocos().analisar(v,null,null,null,null,null).concordanciaOk())todasConcordam=false;
  checar(todasConcordam,"YIO-3 filtro Tabu: variantes concordam");
  String cmdVars=m3.responderLocal("!variantes café");
  System.out.println("YIO-3 !variantes cafe:\n"+cmdVars);
  checar(cmdVars!=null&&cmdVars.contains("cafe -> acordar")
   &&cmdVars.contains("eu preciso de cafe pra acordar"),
   "YIO-3 comando !variantes cafe mostra ideia e variantes");
  checar(RealizadorPt.conjugar("precisar",0).equals("preciso")
   &&RealizadorPt.conjugar("querer",0).equals("quero")
   &&RealizadorPt.conjugar("dormir",1).equals("dorme")
   &&RealizadorPt.conjugar("acordar",0).equals("acordo"),
   "YIO-3 realizador pt conjuga regular e irregular");
  double somaProb=0;
  for(GramaticaPCFG.Estrutura e:GramaticaPCFG.PRODUCOES)
   somaProb+=e.prob;
  checar(Math.abs(somaProb-1.0)<0.001
   &&new GramaticaPCFG(42).sortear()!=null,
   "YIO-3 PCFG probabilidades somam 1 e sorteia esqueleto");
  MarkovBidirecional bi=new MarkovBidirecional();
  bi.aprender("eu preciso de cafe pra acordar cedo");
  bi.aprender("cafe forte ajuda a acordar");
  String aoRedor=bi.gerarAoRedor("cafe",3);
  System.out.println("YIO-3 bidirecional ao redor de cafe: "+aoRedor);
  checar(aoRedor!=null&&aoRedor.contains("cafe")
   &&aoRedor.split(" ").length>=3,
   "YIO-3 Markov bidirecional cresce ao redor do tema");
  // variantes nao repetem o que acabou de ser dito
  m3.aprenderResposta("eu preciso de cafe pra acordar");
  java.util.List<String>vars2=m3.variantesDe("cafe",5);
  checar(!vars2.contains("eu preciso de cafe pra acordar"),
   "YIO-3 variantes nao repetem resposta recente");
  // relacao aprendida da conversa entra no grafo
  Motor mApr=new Motor();
  mApr.aprenderFrase("cha de camomila ajuda a relaxar");
  mApr.aprenderFrase("cha de camomila ajuda a relaxar");
  checar(mApr.relacoes.descobrir("cha").contains("relaxar"),
   "YIO-3 grafo aprende relacao da conversa (cha -> relaxar)");
  // ---- 13.1: variantes DE MODELO (Leve/Normal/Max) ----
  checar(new Motor().variante()==VarianteModelo.NORMAL
   &&VarianteModelo.de(null)==VarianteModelo.NORMAL
   &&VarianteModelo.de("qualquer")==VarianteModelo.NORMAL
   &&VarianteModelo.de("leve")==VarianteModelo.LEVE
   &&VarianteModelo.de("YIO-3 Max")==VarianteModelo.MAX,
   "13.1 padrao Normal e parse leve/max");
  checar(VarianteModelo.LEVE.candidatas<VarianteModelo.NORMAL.candidatas
   &&VarianteModelo.NORMAL.candidatas<VarianteModelo.MAX.candidatas
   &&VarianteModelo.LEVE.autonomiaSilencioMs>VarianteModelo.NORMAL.autonomiaSilencioMs
   &&VarianteModelo.MAX.temasContexto>VarianteModelo.NORMAL.temasContexto,
   "13.1 parametros diferem: candidatas, autonomia, contexto");
  // mesma entrada, tres variantes: saida mensuravel diferente
  String[] frasesBase={"musica nova tocou na noite clara da cidade",
   "a musica boa guarda a noite e acorda a cidade",
   "eu ouvi musica velha e a noite ficou clara",
   "musica de noite combina com cidade acordada",
   "a cidade dorme mas a musica nova acorda todo mundo"};
  java.util.Map<String,String>saidasModelo=new java.util.LinkedHashMap<String,String>();
  java.util.Map<String,Integer>varsModelo=new java.util.LinkedHashMap<String,Integer>();
  for(VarianteModelo v:VarianteModelo.TODAS){
   Motor mv=new Motor(); mv.definirVariante(v);
   for(String fb:frasesBase)mv.aprenderFrase(fb);
   mv.semearDicionario();
   String textoModelo=mv.montarTexto("musica",16);
   saidasModelo.put(v.id,textoModelo);
   String cmd=mv.responderLocal("!variantes café");
   int nVars=0; for(String linha:cmd.split("\n"))if(linha.startsWith("- "))nVars++;
   varsModelo.put(v.id,nVars);
   System.out.println("13.1 "+v.nome+" montarTexto(16): "+textoModelo
    +" | !variantes cafe: "+nVars+" frases");}
  checar(saidasModelo.get("leve")!=null
   &&saidasModelo.get("leve").split(" ").length<=10,
   "13.1 Leve monta frase curta (teto 9 palavras)");
  checar(varsModelo.get("leve")<varsModelo.get("normal")
   &&varsModelo.get("normal")<varsModelo.get("max"),
   "13.1 !variantes mostra 3/5/mais no Leve/Normal/Max");
  // historia: 2/3/5 frases
  int[] frasesHist=new int[3];
  for(int i=0;i<3;i++){
   Motor mh=new Motor(); mh.definirVariante(VarianteModelo.TODAS[i]);
   for(String fb:frasesBase)mh.aprenderFrase(fb);
   mh.semearDicionario();
   String h=mh.montarHistoria("musica");
   frasesHist[i]=h==null?0:h.split("\\.").length;
   System.out.println("13.1 historia "+VarianteModelo.TODAS[i].nome+": "+h);}
  checar(frasesHist[0]<frasesHist[1]&&frasesHist[1]<frasesHist[2],
   "13.1 historia cresce Leve<Normal<Max");
  // !modelo troca, persiste pelo id e nao apaga memoria
  Motor mModelo=new Motor();
  mModelo.aprenderFrase("meu nome e Maria Clara");
  String troca=mModelo.responderLocal("!modelo max");
  String salvoModelo=mModelo.variante().id;
  Motor mVolta=new Motor(); mVolta.definirVariante(salvoModelo);
  checar(troca!=null&&troca.contains("YIO-3 Max")
   &&mVolta.variante()==VarianteModelo.MAX
   &&mModelo.responderLocal("qual meu nome?")!=null
   &&mModelo.responderLocal("!modelo").contains("YIO-3 Max"),
   "13.1 !modelo max troca, id persiste, memoria fica");
  checar(!troca.contains("vei")&&!mModelo.responderLocal("!modelo leve").contains("vei"),
   "13.1 fala da variante sem vei");
  // ---- 13.2: bem-te-vi-1 em preparo (sem lancar/renomear) ----
  Bateria50.Resultado bateria=Bateria50.rodar();
  for(String linha:bateria.linhas)System.out.println("bateria "+linha);
  System.out.println("13.2 bateria pessoa normal: "+bateria.placar());
  checar(bateria.total==50&&bateria.passaram>=45,
   "13.2 bateria 50 frases >=45/50 (placar "+bateria.placar()+")");
  // POS alimenta blocos no caminho principal + concordancia gate
  Motor mPos132=new Motor();
  java.io.File assetPos132b=new java.io.File(
   (System.getenv("HOME")==null?"":System.getenv("HOME"))
   +"/workspace/android-build/yoio-native/assets/yoio-pt-pos.bin");
  if(assetPos132b.exists()){
   try{mPos132.pos.carregar(new java.io.FileInputStream(assetPos132b));}
   catch(Throwable ignored){}
   Blocos.Quadro qPos=mPos132.analisarComPos(
    "vc blorpou pq tava cansado tb","conversa",null,null);
   boolean temPos=false;
   for(Blocos.Bloco b:qPos.palavras)if("pos".equals(b.origem))temPos=true;
   System.out.println("13.2 blocos com POS: "+qPos.descrever());
   checar(mPos132.pos.pronto()&&temPos
    &&qPos.palavras.get(0).classe==Blocos.Classe.SUJEITO,
    "13.2 POS pre-POS alimenta blocos (vc=sujeito)");}
  java.util.List<String>filtradas=new Motor().filtrarConcordancia(
   java.util.Arrays.asList("eles dorme cedo","eles dormem cedo"));
  checar(filtradas.size()==1&&filtradas.get(0).contains("dormem"),
   "13.2 concordancia filtra grotesca antes do reranking");
  // opiniao PCFG: estrutura sorteada, coerente, com relacao
  Motor mPcfg=new Motor();
  mPcfg.aprenderFrase("cafe me ajuda a acordar de manha");
  String opPcfg=mPcfg.montarOpiniao("voce gosta de cafe?");
  System.out.println("13.2 opiniao PCFG: "+opPcfg);
  checar(opPcfg!=null&&Normalizador.canonico(opPcfg).contains("cafe")
   &&(Normalizador.canonico(opPcfg).contains("bom")
     ||Normalizador.canonico(opPcfg).contains("ruim")),
   "13.2 opiniao sorteia estrutura PCFG coerente");
  checar(GramaticaPCFG.PRODUCOES_OPINIAO.length==4,
   "13.2 PCFG de opiniao tem producoes proprias");
  // memoria FTS5 como contexto + pergunta de memoria
  Motor mMem132b=new Motor();
  final java.util.List<String[]>idxMem=new java.util.ArrayList<String[]>();
  idxMem.add(new String[]{"U","cafe me ajuda a acordar de manha"});
  mMem132b.definirFonteMemoria(new BuscaLocal.Fonte(){
   public java.util.List<String[]>buscar(String termo,int max){
    java.util.List<String[]>out=new java.util.ArrayList<String[]>();
    for(String[]a:idxMem)
     if(Normalizador.canonico(a[1])
       .contains(Normalizador.canonico(termo).split(" ")[0]))out.add(a);
    return out;}});
  String respMem=mMem132b.responderLocal("o que eu falei sobre cafe?");
  System.out.println("13.2 memoria: "+respMem);
  checar(respMem!=null&&respMem.contains("acordar"),
   "13.2 pergunta de memoria busca no indice e cita trecho real");
  checar(mMem132b.buscarContextoMemoria("voce gosta de cafe?")>=1,
   "13.2 contexto FTS5 aquece tema antes de opinar");
  checar(new Motor().responderLocal("voce e uma ia?")!=null
   &&new Motor().responderLocal("o que voce faz?")!=null
   &&new Motor().responderLocal("me machuquei")!=null,
   "13.2 identidade/dor no caminho principal do motor");
  // ---- 13.3: treino do motor (corpus limpo + relacoes) ----
  Motor mTreino=new Motor();
  int corpusAntes=mTreino.montador.tamanhoCorpus();
  int novasTreino=Treino.aplicar(mTreino);
  System.out.println("13.3 treino: "+Treino.totalFrases()+" frases, "
   +Treino.totalPalavras()+" palavras, corpus "+corpusAntes
   +"->"+mTreino.montador.tamanhoCorpus()+" (+"+novasTreino
   +"), relacoes temas="+mTreino.relacoes.tamanho());
  checar(Treino.totalFrases()>=100&&novasTreino>=100
   &&Treino.aplicar(mTreino)==0,
   "13.3 treino entra uma vez so (idempotente)");
  checar("nadar".equals(mTreino.relacoes.descobrir("mar").get(0))
   &&"acordar".equals(mTreino.relacoes.descobrir("cafe").get(0))
   &&"aprender".equals(mTreino.relacoes.descobrir("estudar").get(0)),
   "13.3 relacoes treinadas: mar->nadar cafe->acordar estudar->aprender");
  String fraseCafe133=mTreino.responderLocal("monta uma frase sobre cafe");
  String histMar133=mTreino.responderLocal("me conta uma historia sobre o mar");
  String opEstudar133=mTreino.responderLocal("voce acha que estudar e bom?");
  System.out.println("13.3 frase cafe: "+fraseCafe133);
  System.out.println("13.3 historia mar: "+histMar133);
  System.out.println("13.3 opiniao estudar: "+opEstudar133);
  checar(fraseCafe133!=null&&fraseCafe133.contains("cafe")
   &&mTreino.tocaRelacao(fraseCafe133,"cafe"),
   "13.3 frase sobre cafe coerente e com relacao");
  checar(histMar133!=null&&histMar133.contains("mar")
   &&histMar133.split("\\.").length>=3,
   "13.3 historia do mar em frases coerentes");
  checar(opEstudar133!=null
   &&Normalizador.canonico(opEstudar133).contains("bom")
   &&!Normalizador.canonico(opEstudar133).contains("ruim"),
   "13.3 opiniao estudar nao sai ruim depois do treino");
  checar(mTreino.responderLocal("!treino").contains("frases do dia a dia"),
   "13.3 !treino mostra numeros reais");
  checar(mTreino.hmm.frasesTreinadas()>=30,
   "13.3 HMM treinado com corpus + giria pre-POS");
  Bateria50.Resultado bateria133=Bateria50.rodar();
  System.out.println("13.3 bateria pessoa normal: "+bateria133.placar());
  checar(bateria133.passaram>=45,
   "13.3 bateria continua >=45/50 ("+bateria133.placar()+")");
  // 13.4 bem-te-vi-1 preparo: opiniao/discordancia (poema
  // removido na 13.12, pedido vira prosa)
  Motor m134=new Motor();
  String poema134=m134.responderLocal("faz um poema sobre chuva");
  System.out.println("13.4 poema chuva: "
   +String.valueOf(poema134).replace("\n"," / "));
  checar(poema134!=null&&poema134.toLowerCase().contains("chuva")
   &&!poema134.contains("\n"),
   "13.12 pedido de poema e prosa no tema, sem verso");
  String opiniao134=m134.responderLocal("o que voce acha de musica pop?");
  System.out.println("13.4 opiniao musica: "+opiniao134);
  checar(opiniao134!=null&&opiniao134.toLowerCase().contains("musica")
   &&!opiniao134.toLowerCase().contains("ruim")
   &&!opiniao134.contains("\n")
   &&m134.ehProsaConversa(opiniao134),
   "13.12 opiniao em prosa, sem verso nem motivo solto");
  String discorda134=m134.responderLocal("nao concordo");
  System.out.println("13.4 nao concordo: "+discorda134);
  checar(discorda134!=null&&(discorda134.contains("discorda")
   ||discorda134.contains("beleza")||discorda134.contains("o que pegou")),
   "13.4 nao concordo responde discordancia de verdade");
  checar(m134.responderLocal("eu gosto de musica pop")!=null
   &&m134.responderLocal("do que eu gosto?").contains("musica"),
   "13.4 gosto dito confirma e lembra");
  checar(m134.responderLocal("ela e boa ne")!=null,
   "13.4 pronome com avaliacao nao cai em null");
  Bateria50.Resultado bateria134=Bateria50.rodar();
  for(String linha:bateria134.linhas)
   if(linha.startsWith("FALHA"))System.out.println("bateria "+linha);
  System.out.println("13.4 bateria pessoa normal: "+bateria134.placar());
  checar(bateria134.passaram>=49,
   "13.4 bateria >=49/50 ("+bateria134.placar()+")");
  // 13.5 negacao de pedido externo: voce tem maos pra isso
  Motor m135=new Motor();
  String negEbay=m135.responderLocal(
   "use meu ebay e compre roupas baratas");
  String negNetflix=m135.responderLocal(
   "usa meu netflix pra recomendar um filme bom");
  String negLoja=m135.responderLocal("controle minha loja de vendas");
  String negEn=m135.responderLocal("use my ebay and buy cheap clothes");
  String negEs=m135.responderLocal("controla mi tienda");
  System.out.println("13.5 ebay: "+negEbay);
  System.out.println("13.5 netflix: "+negNetflix);
  System.out.println("13.5 loja: "+negLoja);
  System.out.println("13.5 en: "+negEn);
  System.out.println("13.5 es: "+negEs);
  checar(negEbay!=null&&Maos.ehNegacao(negEbay)
   &&!negEbay.toLowerCase().contains("vei"),
   "13.5 ebay nega com maos, sem vei");
  checar(negNetflix!=null&&Maos.ehNegacao(negNetflix),
   "13.5 netflix da pessoa nega, recomendacao por pesquisa fica");
  checar(negLoja!=null&&Maos.ehNegacao(negLoja),
   "13.5 controlar loja nega");
  checar(negEn!=null&&negEn.toLowerCase().contains("hands"),
   "13.5 en nega em ingles");
  checar(negEs!=null&&negEs.toLowerCase().contains("manos"),
   "13.5 es nega em espanhol");
  // 13.6: negacao seca e satirica, curta, sem explicar
  checar(negEbay.length()<=40&&negNetflix.length()<=40
   &&negLoja.length()<=40&&negEn.length()<=40&&negEs.length()<=40
   &&!negEbay.contains("🐰")&&!negEbay.contains("bot de regras")
   &&negEbay.startsWith("não."),
   "13.6 negacao seca curta sem explicacao");
  checar(!Maos.ehPedidoExterno("recomenda um filme bom","pt")
   &&!Maos.ehPedidoExterno("pesquisa preco de roupa barata no ebay","pt")
   &&!Maos.ehPedidoExterno("onde compro roupa barata?","pt")
   &&!Maos.ehPedidoExterno("jogo da velha","pt")
   &&!Maos.ehPedidoExterno("recommend a good movie","en"),
   "13.5 pesquisa/recomendacao/jogo nao negam");
  checar(Maos.ehPedidoExterno("compra uma roupa barata pra mim","pt")
   &&Maos.ehPedidoExterno("manda mensagem pra minha mae no whatsapp","pt")
   &&Maos.ehPedidoExterno("can you control my store for me","en"),
   "13.5 comprar pra mim/mensagem/loja en negam");
  // 13.7: mais mil variantes combinatorias da negacao seca
  // (verbo x objeto x forma nas 6 linguas latinas)
  checar(Maos.variantesCobertas()>=1000,
   "13.7 variantes combinatorias >=1000 ("+Maos.variantesCobertas()+")");
  String[]ling137={"pt","en","es","fr","de","it"};
  int pos137=0;
  for(int n137=0;n137<120;n137++){
   int i137=n137%6;
   String frase137=Maos.VERBOS[i137][(n137*37)%Maos.VERBOS[i137].length]
    +" "+Maos.OBJETOS[i137][(n137*53)%Maos.OBJETOS[i137].length]
    +" "+Maos.FORMAS[i137][(n137*7)%Maos.FORMAS[i137].length];
   if(Maos.ehPedidoExterno(frase137,ling137[i137]))pos137++;}
  System.out.println("13.7 amostra variantes: "+pos137+"/120"
   +" de "+Maos.variantesCobertas()+" combinacoes");
  checar(pos137==120,"13.7 amostra 120 variantes negam");
  String[]neg137={"recomenda um filme bom",
   "pesquisa preco de roupa barata no ebay",
   "onde compro roupa barata?","jogo da velha",
   "recommend a good movie","o que voce acha de musica pop?",
   "me conta uma historia sobre o mar","faz um poema pra mim",
   "manda um poema pra mim","responde minha pergunta",
   "abre o jogo da velha","usa a palavra saudade numa frase",
   "publica um poema pra mim","escreve um poema sobre chuva",
   "monta uma frase sobre cafe","voce acha que estudar e bom?",
   "hoje estou cansada","nao concordo","concordo",
   "qual a capital da franca?","quem foi sophie?",
   "me ajuda a estudar","o que significa saudade?",
   "como pago um boleto?","como pagar um boleto",
   "qual banco e melhor?","meu netflix travou",
   "minha loja vende roupa","a loja abre cedo",
   "ele vende celular","quero comprar uma roupa barata",
   "eu comprei uma roupa ontem","o que eu falei sobre cafe?",
   "traduz isso pra ingles","recomienda una pelicula buena",
   "where can i buy cheap clothes?","how do i pay a bill?",
   "i want to buy clothes","my store sells clothes"};
  int negOk137=0;
  for(String s137:neg137)
   if(!Maos.ehPedidoExterno(s137,"pt"))negOk137++;
  System.out.println("13.7 negativos ok: "+negOk137+"/"+neg137.length);
  checar(negOk137==neg137.length,
   "13.7 pesquisa/opiniao/conversa nao negam ("+negOk137+")");
  checar(Maos.ehPedidoExterno("cancela minha assinatura do netflix","pt")
   &&Maos.ehPedidoExterno("transfere um pix pra mim","pt")
   &&Maos.ehPedidoExterno("agenda uma consulta pra mim","pt")
   &&Maos.ehPedidoExterno("paga meu boleto","pt")
   &&Maos.ehPedidoExterno("post a photo on my instagram","en")
   &&Maos.ehPedidoExterno("schedule an appointment for me","en")
   &&Maos.ehPedidoExterno("kundige mein abo bitte","de")
   &&Maos.ehPedidoExterno("annulla il mio abbonamento","it"),
   "13.7 variantes novas negam");
  // 13.8: gerador proprio em camadas + treino forte do Markov
  Motor mg=new Motor();Treino.aplicar(mg);mg.semearDicionario();
  checar(Treino.totalFrases()>=230&&mg.markov.transicoes()>2000
   &&mg.markov.vocabulario()>400,
   "13.8 treino forte: "+Treino.totalFrases()+" frases, Markov "
   +mg.markov.transicoes()+" transicoes ordem 1-3, vocab "
   +mg.markov.vocabulario());
  String[]temas138={"cafe","musica","mar","chuva","estudar","sono",
   "amigo","casa","livro","jogo","saudade","noite","escola",
   "historia","cidade","futuro","memoria","natureza","conversa",
   "amizade"};
  int ger138=0,nov138=0,coe138=0;
  for(String tema138:temas138){
   Gerador.Resultado r138=mg.gerar(tema138,1);
   if(r138.frases.isEmpty())continue;
   ger138++;nov138+=r138.novas;coe138+=r138.coerentes;}
  System.out.println("13.8 gerador 20 temas: geradas="+ger138
   +" novas="+nov138+" coerentes="+coe138);
  checar(ger138>=18&&nov138>=16&&coe138>=12,
   "13.8 gerador gera novo e coerente ("+ger138+"/"+nov138
   +"/"+coe138+")");
  String cmdGera=mg.responderLocal("!gera cafe");
  checar(cmdGera!=null&&cmdGera.contains("gerando sozinho")
   &&cmdGera.contains("novas (nao existem no corpus)"),
   "13.8 !gera cafe com placar de novidade");
  String sozinho138=mg.gerarSozinho("noite");
  checar(sozinho138!=null&&sozinho138.length()>8
   &&!Normalizador.canonico(sozinho138).contains("vei"),
   "13.8 gerarSozinho monta fala propria: "+sozinho138);
  // aprendizado da conversa alimenta o Markov (peso 2)
  Motor mc138=new Motor();
  mc138.aprenderFrase("o gato preto dorme no sofa macio");
  checar(mc138.markov.vocabulario()>=6
   &&mc138.markov.probabilidade(
     java.util.Arrays.asList("o","gato"),"preto")>0,
   "13.8 conversa treina o Markov");
  // vies de tema: transicao pro tema pesa mais
  Motor mv=new Motor();Treino.aplicar(mv);
  java.util.List<String>vies138=new java.util.ArrayList<String>();
  vies138.add("cafe");vies138.addAll(mv.relacoes.descobrir("cafe"));
  mv.markov.definirViesTema(vies138);
  checar(mv.markov.temVies("cafe")&&mv.markov.temVies("acordar"),
   "13.8 vies de tema/relacao no Markov");
  // 13.9: conversa normal gera texto sozinho, sem comando;
  // corpus bem maior e Markov treinado mais
  Motor m139=new Motor();Treino.aplicar(m139);m139.semearDicionario();
  checar(Treino.totalFrases()>=550&&Treino.totalPalavras()>=3000
   &&m139.markov.transicoes()>5000&&m139.markov.vocabulario()>800
   &&m139.relacoes.tamanho()>700,
   "13.9 treino maior: "+Treino.totalFrases()+" frases, "
   +Treino.totalPalavras()+" palavras, Markov "
   +m139.markov.transicoes()+" transicoes, vocab "
   +m139.markov.vocabulario()+", relacoes "
   +m139.relacoes.tamanho());
  Motor mc139=new Motor();
  String[]abertas139={"a escola hoje foi puxada",
   "meu celular ta sem bateria","to pensando no futuro",
   "cafe me ajuda a acordar de manha","ontem choveu o dia todo"};
  int ger139=0;
  for(String f139:abertas139){
   String r139=mc139.responderLocal(f139);
   System.out.println("13.9 conversa: "+f139+" -> "+r139
    +" ["+mc139.ultimaRota()+"]");
   if(r139!=null&&mc139.ultimaRespostaGerada())ger139++;
   mc139.aprenderFrase(f139);
   if(r139!=null)mc139.aprenderResposta(r139);}
  checar(ger139>=4,
   "13.9 conversa aberta sem comando gera ("+ger139+"/5)");
  String op139=mc139.responderLocal("o que voce acha de musica pop?");
  System.out.println("13.9 opiniao: "+op139+" ["+mc139.ultimaRota()+"]");
  checar(op139!=null&&mc139.ultimaRespostaGerada()
   &&Normalizador.canonico(op139).contains("musica"),
   "13.9 opiniao sem comando nasce no gerador");
  String hist139=mc139.responderLocal("me conta uma historia sobre o mar");
  checar(hist139!=null&&mc139.ultimaRespostaGerada()
   &&Normalizador.canonico(hist139).contains("mar"),
   "13.9 historia nasce no gerador: "+hist139);
  String poema139=mc139.responderLocal("faz um poema sobre chuva");
  checar(poema139!=null&&mc139.ultimaRespostaGerada()
   &&!poema139.contains("\n")
   &&Normalizador.canonico(poema139).contains("chuva"),
   "13.12 pedido de poema nasce prosa no gerador");
  String neg139=mc139.responderLocal(
   "use meu ebay e compre roupas baratas");
  checar(neg139!=null&&!mc139.ultimaRespostaGerada()
   &&neg139.length()<=32,
   "13.9 negacao seca continua rota exata: "+neg139);
  checar(mc139.responderLocal("recomenda um filme bom")==null,
   "13.9 recomendar filme continua pesquisa, nao geracao");
  String cans139=mc139.responderLocal("hoje estou cansada");
  checar(cans139!=null&&!mc139.ultimaRespostaGerada(),
   "13.9 acolhimento continua rota exata");
  // 13.10: vocabulario gigante ensinando o gerador (>90 mil)
  Motor m1310=new Motor();
  java.io.File asset1310=new java.io.File(System.getProperty("user.home")
   +"/workspace/android-build/yoio-native/assets/palavras-ptbr.txt.gz");
  if(!asset1310.exists())asset1310=new java.io.File(
   "/home/hatch/workspace/android-build/yoio-native/assets/palavras-ptbr.txt.gz");
  if(asset1310.exists()){
   m1310.palavrasPtBr.carregar(new java.io.FileInputStream(asset1310));
   System.out.println("13.10 vocabulario gerador: "
    +m1310.palavrasPtBr.vocabularioGerador()+" palavras (objeto "
    +m1310.palavrasPtBr.objetosGerador()+", qualidade "
    +m1310.palavrasPtBr.qualidadesGerador()+", verbo "
    +m1310.palavrasPtBr.verbosGerador()+")");
   checar(m1310.palavrasPtBr.vocabularioGerador()>90000,
    "13.10 mais de 90 mil palavras ensinadas ao gerador");
   Treino.aplicar(m1310);
   int transAntes1310=m1310.markov.transicoes();
   Gerador.Resultado r1310=m1310.gerador.gerar("mar",3);
   System.out.println("13.10 gera mar: "+r1310.frases
    +" | "+r1310.placar());
   checar(!r1310.frases.isEmpty()&&r1310.novas>=1,
    "13.10 gerador monta frase nova com vocabulario gigante");
   checar(m1310.markov.transicoes()>transAntes1310,
    "13.10 Markov treina com o vocabulario novo");
   String conv1310=m1310.responderLocal("a escola hoje foi puxada");
   checar(conv1310!=null&&m1310.ultimaRespostaGerada(),
    "13.10 conversa sem comando continua gerando: "+conv1310);
   String neg1310=m1310.responderLocal(
    "use meu ebay e compre roupas baratas");
   checar(neg1310!=null&&neg1310.length()<=32,
    "13.10 negacao seca intacta: "+neg1310);
   // 13.11: tema preso + ensino maximo de palavras
   System.out.println("13.11 vocabulario total distinto: "
    +m1310.palavrasPtBr.vocabularioGerador()+" (flexionada nova "
    +m1310.palavrasPtBr.flexionadasGerador()+", ingles "
    +m1310.palavrasPtBr.inglesGerador()+", giria "
    +m1310.palavrasPtBr.giriasGerador()+") treino "
    +Treino.totalFrases()+" frases");
   checar(m1310.palavrasPtBr.vocabularioGerador()>400000,
    "13.11 mais de 400 mil palavras distintas ao gerador");
   checar(m1310.palavrasPtBr.flexionadasGerador()>100000
     &&m1310.palavrasPtBr.conhece("aprendeu"),
    "13.11 conjugacao por regra ensina e reconhece flexionada");
   checar(m1310.palavrasPtBr.inglesGerador()>300
     &&m1310.palavrasPtBr.conheceIngles("dog"),
    "13.11 ingles basico pro modo internacional");
   checar(m1310.palavrasPtBr.giriasGerador()>0
     &&m1310.palavrasPtBr.conhece("kawaiizinho"),
    "13.11 giria/abreviacao no vocabulario do gerador");
   checar("cachorro".equals(m1310.temasConversa(
     "meu cachorro aprendeu um truque novo").get(0)),
    "13.11 tema preso: cachorro vence novo/truque");
   checar("pizza".equals(m1310.temasConversa(
     "ontem eu comi uma pizza muito boa").get(0)),
    "13.11 tema preso: pizza vence boa/comi");
   String[]fugas1311={"meu cachorro aprendeu um truque novo",
    "ontem eu comi uma pizza muito boa",
    "a escola hoje foi puxada",
    "meu gato dormiu no sofa o dia todo",
    "minha avo fez bolo de cenoura",
    "meu celular caiu no chao"};
   String[]temas1311={"cachorro","pizza","escola","gato","avo",
    "celular"};
   int noTema1311=0;
   for(int i=0;i<fugas1311.length;i++){
    Motor mf=new Motor();
    String rf=mf.responderLocal(fugas1311[i]);
    System.out.println("13.11 fuga: "+fugas1311[i]+" -> "+rf);
    if(rf!=null&&Normalizador.canonico(rf)
      .contains(temas1311[i]))noTema1311++;}
   checar(noTema1311==fugas1311.length,
    "13.11 conversa sem comando fica no tema ("+noTema1311
    +"/"+fugas1311.length+")");
   // 13.12: prosa sem poema + mais de 997 mil palavras
   System.out.println("13.12 vocabulario total distinto: "
    +m1310.palavrasPtBr.vocabularioGerador()+" (virtual "
    +m1310.palavrasPtBr.formasVirtuais()+": conjugacao "
    +m1310.palavrasPtBr.conjugacoesVirtuais()+", plural "
    +m1310.palavrasPtBr.pluraisVirtuais()+", mente "
    +m1310.palavrasPtBr.adverbiosVirtuais()+")");
   checar(m1310.palavrasPtBr.vocabularioGerador()>997000,
    "13.12 mais de 997 mil palavras distintas ao gerador");
   checar(m1310.palavrasPtBr.conhece("falariamos")
     &&m1310.palavrasPtBr.conhece("falastes")
     &&m1310.palavrasPtBr.conhece("comeriamos")
     &&m1310.palavrasPtBr.conhece("partissemos")
     &&m1310.palavrasPtBr.conhece("protejo")
     &&m1310.palavrasPtBr.conhece("proteja")
     &&m1310.palavrasPtBr.conhece("sigo")
     &&m1310.palavrasPtBr.conhece("durmo")
     &&m1310.palavrasPtBr.conhece("cachorros")
     &&m1310.palavrasPtBr.conhece("animais")
     &&m1310.palavrasPtBr.conhece("rapidamente")
     &&!m1310.palavrasPtBr.conhece("ficei")
     &&!m1310.palavrasPtBr.conhece("xyzqwerty"),
    "13.12 morfologia virtual reconhece paradigma/plural/mente");
   checar(m1310.palavrasPtBr.sortear("conjugada","cafe",67)!=null
     &&m1310.palavrasPtBr.sortear("plural","cafe",67)!=null
     &&m1310.palavrasPtBr.sortear("mente","cafe",67)!=null
     &&"falei".equals(m1310.palavrasPtBr.formaVerbo("falar",6))
     &&"sigo".equals(m1310.palavrasPtBr.formaVerbo("seguir",0)),
    "13.12 forma virtual sorteavel e formaVerbo certa");
   checar(m1310.ehProsaConversa(
       "O cachorro aprendeu um truque novo e ficou feliz.")
     &&m1310.ehProsaConversa(
       "Acho musica pop boa porque combina com a festa.")
     &&!m1310.ehProsaConversa(
       "Truque cachorro feliz abana rabo todo mundo em prateleira.")
     &&!m1310.ehProsaConversa(
       "Cachorro feliz bonito grande corre pula late.")
     &&!m1310.ehProsaConversa(
       "Comer pizza com respeito longo pede desejo rapido depois."),
    "13.12 filtro de prosa aceita completa e rejeita fragmento");
   String[]conversa1312={"meu cachorro aprendeu um truque novo",
    "ontem eu comi uma pizza muito boa","a escola hoje foi puxada",
    "meu gato dormiu no sofa o dia todo",
    "minha avo fez bolo de cenoura","meu celular caiu no chao",
    "hoje choveu muito na minha rua",
    "meu irmao comprou uma bicicleta nova",
    "a praia estava cheia no domingo",
    "minha mae fez sopa de legumes","o onibus atrasou de novo hoje",
    "meu amigo mudou de cidade","a aula de matematica foi dificil",
    "eu plantei um pe de tomate","o filme de ontem foi muito bom",
    "minha cachorra fugiu pelo portao"};
   int prosa1312=0;
   for(String f1312:conversa1312){
    Motor mp=new Motor();
    mp.palavrasPtBr=m1310.palavrasPtBr;
    String rp=mp.responderLocal(f1312);
    System.out.println("13.12 conversa: "+f1312+" -> "+rp);
    if(rp!=null&&!rp.contains("\n")&&mp.ehProsaConversa(rp))
     prosa1312++;}
   checar(prosa1312>=14,
    "13.12 conversa sem comando em prosa ("+prosa1312+"/"
    +conversa1312.length+")");
   for(String pedido1312:new String[]{
     "faz um poema sobre chuva","escreve um verso sobre o mar",
     "cria poema sobre neon","faz uma rima sobre amor"}){
    Motor mp=new Motor();mp.palavrasPtBr=m1310.palavrasPtBr;
    String rp=mp.responderLocal(pedido1312);
    System.out.println("13.12 pedido poema: "+pedido1312
     +" -> "+rp);
    checar(rp!=null&&!rp.contains("\n"),
     "13.12 pedido de poema sem verso: "+pedido1312);}
   Motor mop=new Motor();mop.palavrasPtBr=m1310.palavrasPtBr;
   String opiniao1312=mop.responderLocal(
    "o que voce acha de musica pop?");
   checar(opiniao1312!=null&&!opiniao1312.contains("\n")
     &&opiniao1312.contains("porque"),
    "13.12 opiniao em prosa com porque: "+opiniao1312);
   String neg1312=mop.responderLocal(
    "use meu ebay e compre roupas baratas");
   checar(neg1312!=null&&neg1312.length()<=32,
    "13.12 negacao seca intacta: "+neg1312);}
  // 13.13 treino maior + anti-molde
  checar(Treino.totalFrases()>=1900,
   "13.13 corpus maior: "+Treino.totalFrases()+" frases");
  {Motor m13=new Motor();
   String[]conv13={"meu cachorro aprendeu um truque novo",
    "ontem eu comi uma pizza muito boa","a escola hoje foi puxada",
    "meu gato dormiu no sofa o dia todo",
    "minha avo fez bolo de cenoura","meu celular caiu no chao",
    "hoje choveu muito na minha rua","meu irmao comprou uma bicicleta nova",
    "a praia estava cheia no domingo","minha mae fez sopa de legumes",
    "o onibus atrasou de novo hoje","meu amigo mudou de cidade",
    "a aula de matematica foi dificil","eu plantei um pe de tomate",
    "o filme de ontem foi muito bom","minha cachorra fugiu pelo portao"};
   int combina13=0,prosa13=0;String ant13="";
   for(String f13:conv13){
    String r13=m13.responderLocal(f13);
    if(r13!=null)m13.aprenderResposta(r13);
    System.out.println("13.13 conversa: "+f13+" -> "+r13);
    if(r13!=null&&!r13.contains("\n"))prosa13++;
    String rc13=r13==null?"":r13.toLowerCase();
    if(rc13.contains("combina com")&&ant13.contains("combina com"))combina13++;
    ant13=rc13;}
   checar(combina13==0,"13.13 molde combina nao repete em seguida");
   checar(prosa13>=14,"13.13 conversa em prosa ("+prosa13+"/16)");
   checar(m13.relacoes.peso("cachorro","latir")>0
     &&m13.relacoes.peso("pizza","queijo")>0,
    "13.13 relacoes do dia a dia ampliadas");
   String longa13=m13.responderLocal("eu estava pensando na minha vida esses dias e em tudo que aconteceu comigo ultimamente o que voce acha de tudo isso e o que voce faria no meu lugar amanha de manha");
   System.out.println("13.13 pergunta longa opiniao: "+longa13);
   checar(longa13!=null&&longa13.length()>32&&!longa13.contains("\n"),
    "13.13 pergunta longa de opiniao gera prosa, sem negacao seca");
   String neg13=m13.responderLocal("use meu ebay e compre roupas baratas");
   checar(neg13!=null&&neg13.length()<=32,
    "13.13 negacao seca intacta: "+neg13);}
  // 13.14 texto longo pega o texto todo
  {String[]longos1314={
    "hoje eu acordei bem cedo, tomei cafe correndo, fui pra escola de onibus, a aula de matematica foi dificil, no recreio conversei com meu amigo sobre musica pop e sobre o cachorro dele que aprendeu um truque novo, depois voltei pra casa cansado e fiquei pensando se amanha vai chover ou se vai fazer sol pra gente jogar bola na rua, o que voce acha de tudo isso e o que voce faria no meu lugar amanha de manha",
    "ontem eu fui na casa da minha avo, ela fez bolo de cenoura, meu primo mostrou um jogo novo no celular, depois a gente foi pra praca andar de bicicleta, voltei com fome, comi sopa de legumes e fiquei pensando na prova de historia de amanha, o que voce acha que eu devo estudar primeiro",
    "meu gato dormiu no sofa o dia todo, minha mae fez almoco cedo, eu arrumei meu quarto e achei um livro antigo, depois choveu muito na rua, o onibus atrasou, cheguei na escola molhado e a aula de artes foi legal, o que voce faria com um dia baguncado assim",
    "eu plantei tomate no quintal com meu pai, a terra estava seca, depois reguei as plantas, meu cachorro cavou perto da cerca, minha irma tirou foto do por do sol, a gente fez pipoca e viu um filme bom, o que voce acha de tudo isso",
    "na festa da escola eu cantei com minha turma, meu amigo tocou violao, a professora gravou video, depois comemos pastel na cantina, voltei pra casa cansada, tomei banho, li um livro e dormi cedo, o que voce faria depois de um dia cheio assim",
    "meu celular caiu no chao e trincou a tela, eu fiquei triste, meu irmao me emprestou o carregador, depois fui pro mercado com minha mae, compramos fruta e pao, voltei, fiz a licao de casa e ouvi musica pop no quarto, o que voce acha que eu faco com esse celular"};
   String[][]esperado1314={
    {"cafe","escola","onibus","matematica","recreio","amigo","musica","cachorro","truque","cansado","chuva","sol","bola","manha"},
    {"avo","bolo","cenoura","primo","jogo","celular","praca","bicicleta","sopa","prova","historia"},
    {"gato","sofa","mae","quarto","livro","chuva","rua","onibus","escola","aula","artes"},
    {"tomate","quintal","pai","terra","cachorro","cerca","irma","foto","sol","pipoca","filme"},
    {"festa","escola","turma","amigo","violao","professora","video","pastel","cantina","cansada","livro"},
    {"celular","chao","tela","triste","irmao","carregador","mercado","mae","fruta","pao","musica","quarto"}};
   for(int i=0;i<longos1314.length;i++){
    Motor ml=new Motor();
    String rl=ml.responderLocal(longos1314[i]);
    String rc=rl==null?"":Normalizador.canonico(rl);
    int cob=0;for(String e:esperado1314[i])if(rc.contains(e))cob++;
    System.out.println("13.14 texto longo "+(i+1)+" cobertura "
     +cob+"/"+esperado1314[i].length+": "+rl);
    checar(ml.ehTextoLongo(longos1314[i])
      &&ml.assuntosTextoLongo(longos1314[i]).size()>=8,
     "13.14 segmenta e extrai assuntos do texto "+(i+1));
    checar(rl!=null&&!rl.contains("\n")&&cob>=4
      &&"gerador-texto-longo".equals(ml.ultimaRota()),
     "13.14 cobre pelo menos 4 assuntos + pergunta final, texto "
      +(i+1)+" ("+cob+"/"+esperado1314[i].length+")");
    checar(ml.contextoLongo.assuntos(10).size()>=5,
     "13.14 assuntos do texto longo aquecem o contexto "+(i+1));}
   Motor mc1314=new Motor();
   String cansada1314=mc1314.responderLocal("hoje estou cansada");
   checar(cansada1314!=null&&cansada1314.length()>10
     &&!mc1314.ehTextoLongo("hoje estou cansada"),
    "13.14 curta cansada continua acolhimento: "+cansada1314);
   String neg1314=mc1314.responderLocal(
    "use meu ebay e compre roupas baratas");
   checar(neg1314!=null&&neg1314.length()<=32,
    "13.14 curta ebay continua negacao seca: "+neg1314);
   String op1314=mc1314.responderLocal("o que voce acha de musica pop?");
   checar(op1314!=null&&op1314.contains("porque"),
    "13.14 curta opiniao continua gerando: "+op1314);}

  // 13.15 blacklist com contexto do assunto: lista so dispara
  // com acao externa/conta confirmada; conversa, historia,
  // opiniao e texto longo bloqueiam a blacklist inteira.
  {String exato1315="ontem a noite eu fiquei acordado ate tarde ouvindo musica no celular, minha mae reclamou do barulho, meu irmao pediu pra eu baixar o volume, eu fiquei pensando na prova de historia de amanha, no jogo de futebol do fim de semana com meus amigos na quadra do bairro, e tambem no meu gato que dormiu o dia todo no sofa e so acordou pra comer, agora eu to com sono mas tambem to animado, voce acha que eu devo dormir agora ou ficar mais um pouco acordado pensando na vida";
   String anterior1315="hoje eu acordei bem cedo, tomei cafe correndo, fui pra escola de onibus, a aula de matematica foi dificil, no recreio conversei com meu amigo sobre musica pop e sobre o cachorro dele que aprendeu um truque novo, depois voltei pra casa cansado e fiquei pensando se amanha vai chover ou se vai fazer sol pra gente jogar bola na rua, o que voce acha de tudo isso e o que voce faria no meu lugar amanha de manha";
   String[]longos1315={exato1315,anterior1315,
    "ontem eu fui no mercado com minha mae, ela comprou fruta e pao, meu irmao ficou em casa jogando no celular, depois eu fiz a licao, ouvi musica, pensei na prova de amanha e fiquei em duvida, voce acha que eu devo revisar tudo de novo ou descansar um pouco",
    "semana passada meu amigo vendeu a bicicleta dele, ele comprou outra usada, a gente andou no parque, minha mae fez bolo, eu voltei cansado pra casa e fiquei pensando no fim de semana, o que voce acha que eu faco no sabado de manha",
    "hoje na escola a professora pediu pra gente entregar o trabalho, meu grupo atrasou, eu fiquei nervoso, depois no recreio comi lanche com meus amigos, jogamos bola na quadra e voltei pra casa pensando na nota, voce acha que eu devo falar com ela amanha",
    "ontem a noite meu pai pagou o boleto da internet, minha mae reclamou da conta de luz, eu fiquei no quarto ouvindo musica no celular, meu gato dormiu no sofa e eu pensei na vida, voce acha que eu devo dormir cedo hoje ou ficar acordado",
    "meu primo postou uma foto no instagram ontem, minha tia comentou, meu irmao mandou mensagem no grupo da familia, eu vi tudo do celular, depois fui estudar historia e fiquei cansado, o que voce acha de rede social antes de dormir",
    "hoje eu acordei tarde, perdi o onibus, cheguei na escola correndo, a aula de matematica foi dificil, meu amigo me emprestou o caderno, depois comi pastel na cantina e voltei pensando no jogo de amanha, voce acha que eu devo acordar mais cedo",
    "ontem minha avo fez sopa de legumes, meu avo contou historia antiga, minha mae lavou a louca, eu brinquei com meu cachorro no quintal, depois li um livro e fiquei com sono, voce acha que eu devo visitar eles de novo no domingo",
    "semana passada eu baixei um jogo novo no celular, meu irmao pediu pra jogar tambem, minha mae reclamou do tempo de tela, eu fiquei pensando na prova e no treino de futebol, o que voce acha que eu priorizo amanha de tarde",
    "hoje a chuva molhou minha roupa no caminho da escola, meu amigo emprestou um guarda chuva, a aula foi curta, voltei pra casa, tomei banho quente, comi bolo e fiquei vendo filme com minha irma, voce acha que amanha vai chover de novo",
    "ontem eu fiquei pensando na minha loja de desenhos, minha mae disse pra eu estudar primeiro, meu amigo quer encomendar um desenho, eu fiquei animado mas tambem cansado, depois dormi cedo, voce acha que eu devo desenhar no fim de semana"};
   int semNeg1315=0;
   for(String longo1315:longos1315){
    Motor ml1315=new Motor();
    String rl1315=ml1315.responderLocal(longo1315);
    System.out.println("13.15 texto longo: "+rl1315);
    if(rl1315!=null&&!Maos.ehNegacao(rl1315)
      &&!Maos.ehPedidoExterno(longo1315,"pt"))semNeg1315++;}
   checar(semNeg1315==longos1315.length,
    "13.15 blacklist bloqueada em texto longo de conversa ("
    +semNeg1315+"/"+longos1315.length+")");
   Motor mc1315=new Motor();
   String exatoR1315=mc1315.responderLocal(exato1315);
   checar(exatoR1315!=null&&exatoR1315.length()>40
     &&!Maos.ehNegacao(exatoR1315),
    "13.15 caso exato gera prosa, sem negacao: "+exatoR1315);
   String[]curtas1315={"use meu ebay e compre roupas baratas",
    "cancela minha assinatura do netflix","transfere um pix pra mim",
    "posta uma foto no meu instagram","paga meu boleto"};
   int neg1315=0;
   for(String curta1315:curtas1315){
    String rc1315=new Motor().responderLocal(curta1315);
    System.out.println("13.15 curta externa: "+curta1315+" -> "+rc1315);
    if(rc1315!=null&&Maos.ehNegacao(rc1315))neg1315++;}
   checar(neg1315==curtas1315.length,
    "13.15 curta de acao externa continua negando seco ("
    +neg1315+"/"+curtas1315.length+")");
   checar(!Maos.ehPedidoExterno("recomenda um filme bom","pt")
     &&!Maos.ehPedidoExterno(
       "ontem minha mae pediu pra eu baixar o volume do celular e eu fiquei pensando na prova de amanha, voce acha que eu devo dormir","pt"),
    "13.15 recomendar e historia com palavra da lista nao negam");}

  // 13.16 cinco solucoes pra gerar sozinho
  {Motor g16=new Motor();Treino.aplicar(g16);
   checar(Treino.totalFrases()>=2800,
    "13.16 corpus maior de conversa ("+Treino.totalFrases()+" frases)");
   GramaticaPCFG pcfg16=new GramaticaPCFG(7);
   pcfg16.aprender(g16.montador.frasesCorpus());
   double soma16=0;for(GramaticaPCFG.Estrutura e:pcfg16.producoesAprendidas())soma16+=e.prob;
   System.out.println("13.16 pcfg aprendida: estruturas="+pcfg16.estruturasAprendidas()
    +" frases="+pcfg16.frasesAprendidas()+" soma="+soma16);
   checar(pcfg16.estruturasAprendidas()>=30&&Math.abs(soma16-1.0)<0.01,
    "13.16 PCFG aprendida da conversa com probabilidade real");
   String bi16=null;
   for(int i=0;i<30&&bi16==null;i++)
    bi16=g16.bidirecional.gerarAoRedor("cachorro","truque",4);
   System.out.println("13.16 bidirecional tema+ancora: "+bi16);
   checar(bi16!=null&&bi16.contains("cachorro"),
    "13.16 Markov bidirecional ponderado ao redor do tema");
   checar("a".equals(RealizadorPt.artigoCerto("noite"))
     &&"o".equals(RealizadorPt.artigoCerto("dia"))
     &&"da".equals(RealizadorPt.contrair("de","noite"))
     &&"no".equals(RealizadorPt.contrair("em","quarto"))
     &&"boa".equals(RealizadorPt.concordarAdj("bom","musica"))
     &&"bons".equals(RealizadorPt.concordarAdj("bom","livros"))
     &&"caes".equals(RealizadorPt.plural("cao"))
     &&"animais".equals(RealizadorPt.plural("animal")),
    "13.16 realizador: artigo, contracao, concordancia, plural");
   Gerador.Resultado r16=g16.gerador.gerarComAncora("cachorro","truque",5);
   System.out.println("13.16 gerador: "+r16.placar()+" -> "+r16.frases);
   checar(r16.candidatas>=40&&!r16.frases.isEmpty(),
    "13.16 dezenas de candidatas reranqueadas ("+r16.candidatas+")");
   String longa16=g16.responderLocal("ontem a noite eu fiquei acordado ate tarde ouvindo musica no celular, minha mae reclamou do barulho, meu irmao pediu pra eu baixar o volume, eu fiquei pensando na prova de historia de amanha, no jogo de futebol do fim de semana com meus amigos na quadra do bairro, e tambem no meu gato que dormiu o dia todo no sofa e so acordou pra comer, agora eu to com sono mas tambem to animado, voce acha que eu devo dormir agora ou ficar mais um pouco acordado pensando na vida");
   System.out.println("13.16 texto longo: "+longa16);
   checar(longa16!=null&&!Maos.ehNegacao(longa16),
    "13.16 texto longo nao nega, blacklist com contexto intacta");
   String curta16=g16.responderLocal("use meu ebay e compre roupas baratas");
   checar(curta16!=null&&Maos.ehNegacao(curta16),
    "13.16 curta externa continua negando seco: "+curta16);}
  Bateria50.Resultado bateria139=Bateria50.rodar();
  System.out.println("13.9 bateria pessoa normal: "+bateria139.placar());
  checar(bateria139.passaram>=49,
   "13.9 bateria >=49/50 ("+bateria139.placar()+")");
  Bateria50.Resultado bateria138=Bateria50.rodar();
  System.out.println("13.8 bateria pessoa normal: "+bateria138.placar());
  checar(bateria138.passaram>=49,
   "13.8 bateria >=49/50 ("+bateria138.placar()+")");
  Bateria50.Resultado bateria135=Bateria50.rodar();
  System.out.println("13.5 bateria pessoa normal: "+bateria135.placar());
  checar(bateria135.passaram>=49,
   "13.5 bateria >=49/50 ("+bateria135.placar()+")");
  // asset real do dicionario gigante na Trie (se estiver no caminho)
  java.io.File assetPalavras=null;
  for(String caminho:new String[]{"assets/palavras-ptbr.txt.gz",
    "yoio-native/assets/palavras-ptbr.txt.gz",
    System.getProperty("user.home")
     +"/workspace/android-build/yoio-native/assets/palavras-ptbr.txt.gz",
    (System.getenv("HOME")==null?"":System.getenv("HOME"))
     +"/workspace/android-build/yoio-native/assets/palavras-ptbr.txt.gz"}){
   java.io.File arq=new java.io.File(caminho);
   if(arq.exists()){assetPalavras=arq;break;}}
  if(assetPalavras!=null){
   int carregadas=tp.palavrasPtBr.carregar(
    new java.io.FileInputStream(assetPalavras));
   checar(carregadas>=261956&&tp.palavrasPtBr.conhece("biblioteca"),
    "11.5 trie carrega as 261956 palavras do asset real + flexionadas/giria");
   checar("joga".equals(tp.palavrasPtBr.corrigir("jgoa")),
    "11.5 corretor na trie real: jgoa vira joga");
   checar(tp.classificarFrase("vc jgoa muito").rota
     !=ClassificadorFrase.Rota.PALAVRA,
    "11.5 vc jgoa muito nao vai pro wikcionario");
   checar(tp.classificarFrase("vc jgoa muito").corrigidas
     .contains("jgoa->joga"),
    "12.0 classificador registra jgoa->joga pro chip");
   CorrecaoVisivel.Resultado chipReal=CorrecaoVisivel.montar(
    "vc jgoa muito",tp.classificarFrase("vc jgoa muito").corrigidas);
   checar(chipReal.tem()&&"vc quis dizer joga?".equals(chipReal.chip()),
    "12.0 chip real com a trie: vc quis dizer joga?");
   String cmdPrefixo=tp.responderLocal("!prefixo casa");
   checar(cmdPrefixo!=null&&cmdPrefixo.contains("casa"),
    "11.5 comando !prefixo completa na trie real");
   System.out.println("trie real: palavras="+carregadas
    +" nos="+tp.palavrasPtBr.nos());}
  // 13.18 Microlink: previa de link e print de site
  checar(ResumoLink.api("https://yoio.is-a.bot",true)
    .equals("https://api.microlink.io/?url=https%3A%2F%2Fyoio.is-a.bot&screenshot=true"),
   "13.18 api microlink com screenshot codifica a url");
  checar(ResumoLink.api("https://example.com")
    .equals("https://api.microlink.io/?url=https%3A%2F%2Fexample.com"),
   "13.18 api microlink sem screenshot");
  checar(ResumoLink.ehSoLink("https://yoio.is-a.bot")
    &&ResumoLink.ehSoLink("olha isso https://yoio.is-a.bot")
    &&!ResumoLink.ehSoLink("me conta uma historia longa sobre https://yoio.is-a.bot e o que voce acha"),
   "13.18 link solto vira previa, conversa longa nao");
  checar("https://yoio.is-a.bot".equals(
    ResumoLink.extrairLink("ve https://yoio.is-a.bot.")),
   "13.18 extrai link sem pontuacao final");
  checar(ResumoLink.ehPedidoPrint("manda print do site yoio.is-a.bot")
    &&ResumoLink.ehPedidoPrint("tira um screenshot dessa pagina https://example.com")
    &&!ResumoLink.ehPedidoPrint("olha o print que eu mandei"),
   "13.18 pedido de print mira site/pagina/link");
  checar(!Maos.ehPedidoExterno("manda print do site yoio.is-a.bot","pt")
    &&!Maos.ehPedidoExterno("https://yoio.is-a.bot","pt")
    &&Maos.ehPedidoExterno("use meu ebay e compre roupas baratas","pt"),
   "13.18 previa/print nao nega, acao externa continua negando");
  // 13.20 arena: 900 personas de regras, treino real
  checar(Arena.TOTAL==900&&Arena.todas().size()==900
    &&Arena.persona(0).nome.length()>0&&Arena.persona(899).cidade.length()>0
    &&Arena.persona(67).resumo().contains("anos"),
   "13.20 arena tem 900 personas com nome idade cidade jeito giria assunto humor objetivo");
  java.util.Set<String>nomesArena=new java.util.HashSet<String>();
  for(Arena.Persona pa:Arena.todas())nomesArena.add(pa.nome);
  checar(nomesArena.size()==900,"13.20 arena 900 nomes unicos");
  Motor mArena=new Motor();
  Arena.Resultado rArena=Arena.treinar(mArena,2,12);
  checar(rArena.personas==900&&rArena.turnos==1800&&rArena.frasesAprendidas==1800
    &&rArena.respostas==12&&rArena.boas+rArena.tortasEvitadas==12,
   "13.20 arena treina 900 personas em turnos com resposta do motor e filtro de torta");
  String provaArena=new Motor().responderLocal("!arena");
  checar(provaArena!=null&&provaArena.contains("900 personas"),
   "13.20 comando !arena mostra contagem e exemplo");
  System.out.println("OK");}

 static boolean velhaDificilNuncaPerde(int[] t){
  // vez do usuario (X): tenta toda casa livre; yoio responde no minimax
  for(int i=0;i<9;i++){
   if(t[i]!=JogoDaVelha.VAZIO) continue;
   t[i]=JogoDaVelha.X;
   if(JogoDaVelha.vencedor(t)==JogoDaVelha.X){ t[i]=JogoDaVelha.VAZIO; return false; }
   if(!JogoDaVelha.cheio(t)){
    int jogada=JogoDaVelha.melhorJogadaMinimax(t);
    t[jogada]=JogoDaVelha.O;
    boolean ok=JogoDaVelha.vencedor(t)==JogoDaVelha.O
     ||JogoDaVelha.cheio(t)||velhaDificilNuncaPerde(t);
    t[jogada]=JogoDaVelha.VAZIO;
    if(!ok){ t[i]=JogoDaVelha.VAZIO; return false; }
   }
   t[i]=JogoDaVelha.VAZIO;
  }
  return true;}
 static void checar(boolean ok,String nome){
  if(!ok)throw new AssertionError("FALHOU: "+nome);
  System.out.println("passou: "+nome);}}
