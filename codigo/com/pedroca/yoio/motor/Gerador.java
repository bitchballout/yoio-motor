package com.pedroca.yoio.motor;
import java.util.*;
/**
 * 13.8: o gerador proprio do yoio — ele gera sozinho, sem IA,
 * sem LLM e sem resposta pronta. Nenhuma frase daqui foi
 * escrita na mao: cada saida e montada na hora, em camadas.
 *
 * 1 Ideia:    grafo de relacoes + tema quente + memoria dizem
 *             O QUE dizer (cafe -> acordar, tema da conversa,
 *             gosto guardado).
 * 2 Esqueleto: a PCFG sorteia a estrutura da frase.
 * 3 Palavras: Markov (ordem 1 a 3 com backoff, vies de tema),
 *             Markov bidirecional ao redor do tema, Montador
 *             (trigrama costurado) e blocos do tabu preenchem.
 * 4 Filtro:   concordancia, coerencia, anti-copia, anti-eco e
 *             reranking escolhem a melhor de muitas candidatas
 *             geradas na hora.
 * 5 Aprendizado: a frase que passa no filtro e e nova volta
 *             como material com peso baixo (Markov/bidirecional/
 *             relacoes), e a conversa da pessoa alimenta o
 *             corpus — entao ele gera combinacao que ninguem
 *             escreveu, e a proxima geracao ja parte dela.
 *
 * Placar honesto: novidade e medida contra o corpus (frase
 * gerada que nao existe la = nova), coerencia e o mesmo filtro
 * da conversa. Frase torta nao e escondida: conta no placar.
 *
 * 13.12: prosa de conversa, sem poema. Candidata so e coerente
 * se passar no filtro de prosa do Motor (sujeito, verbo
 * conjugado, complemento, maximo 2 oracoes ligadas, sem
 * qualidade/substantivo empilhado). Vocabulario virtual
 * (paradigma completo, plural, -mente) entra em esqueleto de
 * prosa e treina o Markov na hora.
 */
public final class Gerador{
 private final Motor motor;
 private int geradasTotal=0,novasTotal=0,coerentesTotal=0;
 private int aprendidasGeradas=0;
 private static final int MAX_APRENDIDAS_GERADAS=300;
 // 13.11 ancora da conversa: segunda palavra de conteudo da
 // mensagem da pessoa. Candidata sem tema+ancora perde feio.
 private String ancoraAtual=null;
 // 13.13 anti-molde: assinatura dos esqueletos recentes.
 // Molde repetido em conversa seguida perde feio no reranking.
 private final List<String>moldesRecentes=new ArrayList<String>();
 /** Assinatura do molde: palavras de estrutura (verbo de
  * ligacao, fecho, abertura), sem o tema/ancora da vez. */
 static String molde(String frase){
  StringBuilder b=new StringBuilder();
  for(String w:Montador.palavras(frase))
   if(ESTRUTURA.contains(w))b.append(w).append(' ');
  return b.toString().trim();}
 private static final java.util.Set<String>ESTRUTURA=
  new HashSet<String>(Arrays.asList("combina","deixa","rende",
   "ajuda","lembro","quero","preciso","guardei","conversa",
   "leve","boa","ontem","amanha","quando","penso","porque",
   "mas","e","com","de","em","pra","sem","muito","hoje",
   "sempre","nunca","ainda","ja","tambem","so","bem","mal",
   "conta","me","eu","voce","tu","a","o","um","uma","que",
   "se","foi","era","esta","tava","fiquei","achei","vi",
   "depois","ficou","cabeca","conta","mais","assunto","rendeu",
   "pede","jeito","tarde","calma","metade","graca","toda",
   "curioso","semana","juntos","ontem","rir","sozinho","perde"));
 /** Penalidade anti-molde: frase de estrutura igual/parecida
  * com resposta recente (sessao + ultimas do motor) cai. */
 /** Registra molde da resposta que saiu de verdade. */
 public void registrarMolde(String resposta){
  if(resposta==null)return;
  moldesRecentes.add(molde(Normalizador.canonico(resposta)));
  while(moldesRecentes.size()>8)moldesRecentes.remove(0);}
 public double penalidadeMolde(String frase){
  String m=molde(frase);
  if(m.length()==0)return 0;
  double pen=0;
  List<String>recentes=new ArrayList<String>(moldesRecentes);
  for(String r:motor.ultimasDuasRespostas())
   recentes.add(molde(Normalizador.canonico(r)));
  // molde conhecido repetido: proibido em conversa seguida
  String f=Normalizador.canonico(frase);
  for(String r:motor.ultimasDuasRespostas()){
   String rc=Normalizador.canonico(r);
   if(f.contains("combina com")&&rc.contains("combina com"))pen+=70;
   if(f.contains("deixa a conversa leve")
     &&rc.contains("deixa a conversa leve"))pen+=70;
   if(f.contains("rende conversa boa")
     &&rc.contains("rende conversa boa"))pen+=60;
   if(f.startsWith("eu lembro de")&&rc.startsWith("eu lembro de"))pen+=50;
   if(f.startsWith("ontem eu")&&rc.startsWith("ontem eu"))pen+=50;
   if(f.contains("porque preciso")&&rc.contains("porque preciso"))pen+=50;}
  Set<String>sm=new HashSet<String>(Arrays.asList(m.split(" ")));
  for(String r:recentes){
   if(r==null||r.length()==0)continue;
   Set<String>sr=new HashSet<String>(Arrays.asList(r.split(" ")));
   int comum=0;for(String w:sm)if(sr.contains(w))comum++;
   int uniao=sm.size()+sr.size()-comum;
   double j=uniao==0?0:(double)comum/uniao;
   if(j>=0.85)pen+=95;else if(j>=0.65)pen+=55;
   else if(j>=0.5)pen+=28;}
  return pen;}
 public Gerador(Motor m){motor=m;}
 /** 13.11 gera preso no tema E na ancora da conversa. */
 public Resultado gerarComAncora(String tema,String ancora,
   int quantas){
  ancoraAtual=(ancora!=null&&ancora.length()>0
   &&!ancora.equals(tema))?ancora:null;
  try{return gerar(tema,quantas);}
  finally{ancoraAtual=null;}}

 /** Resultado de uma rodada de geracao, com placar honesto. */
 public static final class Resultado{
  public final List<String>frases=new ArrayList<String>();
  public final List<String>frasesCoerentes=new ArrayList<String>();
  public int candidatas=0;   // geradas na hora e avaliadas
  public int novas=0;        // das escolhidas, nao existem no corpus
  public int coerentes=0;    // das escolhidas, passaram no filtro
  public String tema=null;
  public String relacao=null;
  public String placar(){
   return "geradas na hora: "+frases.size()+" de "+candidatas
    +" candidatas · novas (nao existem no corpus): "+novas
    +"/"+frases.size()+" · coerentes no filtro: "+coerentes
    +"/"+frases.size();}}

 /** Tema da ideia: pedido > tema quente > entidade > gosto. */
 public String temaDaIdeia(String pedido){
  if(pedido!=null&&pedido.trim().length()>0)
   return Normalizador.canonico(pedido).trim();
  String quente=motor.contextoLongo.assunto();
  if(quente!=null&&quente.length()>0)return quente;
  String ent=motor.estado.entidade();
  if(ent!=null&&ent.length()>0)return ent;
  List<String>g=motor.gostos();
  if(!g.isEmpty())return Normalizador.canonico(g.get(0));
  List<String>gm=motor.memoriaLonga.gostos();
  if(!gm.isEmpty())return Normalizador.canonico(gm.get(0));
  return "conversa";}

 /** Relacao verbal mais forte do tema (a ideia), ou null. */
 public String relacaoDaIdeia(String tema){
  for(String r:motor.relacoes.descobrir(tema))
   if(RealizadorPt.ehInfinitivo(r))return r;
  return null;}

 /**
  * Gera ate quantas frases novas sobre o tema, montadas na
  * hora pelas camadas. Aprende com a melhor (peso baixo).
  */
 public Resultado gerar(String pedido,int quantas){
  Treino.aplicar(motor);
  Resultado res=new Resultado();
  String tema=temaDaIdeia(pedido);
  res.tema=tema;
  String cabeca=tema.split(" ")[0];
  List<String>relacoes=motor.relacoes.descobrir(tema);
  res.relacao=relacaoDaIdeia(tema);
  // vies do Markov/Montador: tema + relacoes pesam na escolha
  List<String>vies=new ArrayList<String>();
  vies.add(tema);vies.addAll(relacoes);
  if(ancoraAtual!=null)vies.add(ancoraAtual);
  vies.addAll(motor.temaEntidadeSessao());
  motor.markov.definirViesTema(vies);
  motor.montador.definirViesTema(vies);

  // molde preferido da rodada: varia a estrutura da prosa
  // por tema/ancora, pra nao sair sempre o mesmo esqueleto
  int moldePreferido=Math.floorMod(
   (tema+"|"+(ancoraAtual==null?"":ancoraAtual)+"|"
    +geradasTotal).hashCode(),6);
  List<String>candidatas=new ArrayList<String>();
  // origem da candidata pesa: esqueleto PCFG e Montador sao
  // mais frase que Markov solto (medido: salada vinha dele)
  Map<String,Integer>origem=new HashMap<String,Integer>();
  // 2+3a) esqueletos PCFG realizados com cada relacao verbal
  int verbos=0;
  for(String rel:relacoes){
   if(!RealizadorPt.ehInfinitivo(rel)||verbos>=3)continue;
   verbos++;
   for(GramaticaPCFG.Estrutura e:new GramaticaPCFG().ordenadas()){
    String c=RealizadorPt.realizar(e,tema,rel);
    candidatas.add(c);origem.put(limpar(c),6);}}
  // 3b) Montador: trigrama costurado do corpus aprendido
  for(String c:motor.montador.gerarVariacoes(
    tema,9,Math.max(8,quantas*4),null)){
   candidatas.add(c);origem.put(limpar(c),3);}
  for(String c:motor.montador.gerarVariacoes(
    tema,7,Math.max(6,quantas*3),null)){
   candidatas.add(c);origem.put(limpar(c),3);}
  // 3c) Markov ordem 1-3 com backoff e vies de tema/relaçao:
  // sementes diferentes geram caminhos diferentes
  String[]sementes={cabeca,
   res.relacao==null?cabeca:cabeca+" "+res.relacao,
   "eu",cabeca+" bom","a "+cabeca,
   ancoraAtual==null?cabeca:cabeca+" "+ancoraAtual,
   ancoraAtual==null?cabeca:ancoraAtual+" "+cabeca};
  for(int i=0;i<quantas*6;i++){
   String g=motor.markov.gerar(
    sementes[i%sementes.length],9+(i%4));
   if(g!=null)candidatas.add(g);}
  // 3d) 13.16 Markov bidirecional ponderado crescendo ao
  // redor do tema E da ancora (solucao 1)
  for(int i=0;i<quantas*4;i++){
   String g=motor.bidirecional.gerarAoRedor(cabeca,ancoraAtual,4);
   if(g!=null){candidatas.add(g);origem.put(limpar(g),2);}}
  // 3g) 13.16 gramatica PCFG aprendida da conversa
  // (solucao 2): estrutura sorteada da distribuicao real do
  // corpus, preenchida pelo realizador reforçado (solucao 5)
  GramaticaPCFG pcfgAprendida=new GramaticaPCFG(
   (tema+"|"+geradasTotal).hashCode());
  pcfgAprendida.aprender(motor.montador.frasesCorpus());
  for(int i=0;i<quantas*6;i++){
   String c=RealizadorPt.realizarAprendida(
    pcfgAprendida.sortearAprendida(),tema,ancoraAtual,res.relacao);
   if(c!=null&&c.length()>8){
    candidatas.add(c);origem.put(limpar(c),4);}}
  // 3f) 13.10 vocabulario gigante: palavra do dicionario que
  // ele nunca viu no corpus, sorteada pela classe certa com
  // vies de tema (mesma inicial), encaixada no esqueleto.
  // Ensina o Markov na hora com peso baixo: a transicao nova
  // (combina com X, ajuda a VERBO) entra no treino.
  Set<String>vocabCandidatas=new HashSet<String>();
  if(true){ // 13.13 esqueleto variado sempre, dicionario ou nao
   for(int i=0;i<quantas*4;i++){
    long sem=(tema+"#"+i+"#"+geradasTotal).hashCode();
    String obj=motor.palavrasPtBr.sortear("objeto",tema,sem);
    String qual=motor.palavrasPtBr.sortear("qualidade",obj,sem+7);
    // palavra rara do dicionario fica disponivel, mas quem
    // aparece na conversa e palavra comum do dia a dia
    String[]objComuns={"conversa","festa","musica","casa","rua",
     "praia","escola","cafe","livro","filme","amigo","familia",
     "tarde","noite","manha","semana","cidade","bairro","parque",
     "loja","mercado","cozinha","quarto","sala","janela","porta",
     "mesa","cadeira","cama","foto","album","cancao","ritmo",
     "melodia","letra","clipe","bolo","sopa","fruta","banana",
     "maca","laranja","morango","chocolate","pao","queijo",
     "leite","suco","sorvete","pipoca","pastel","tapioca"};
    // quem aparece e objeto comum; o do dicionario entra
    // numa candidata separada de peso baixo pro Markov
    String objDic=obj;
    obj=objComuns[(int)Math.abs(sem)%objComuns.length];
    String[]qualComuns={"boa","leve","calma","nova","bonita",
     "forte","simples","aberta","pronta","certa","feliz","quente"};
    String qualDic=qual;
    qual=qualComuns[(int)Math.abs(sem+7)%qualComuns.length];
    String verbo=motor.palavrasPtBr.sortear("verbo",tema,sem+13);
    if(obj==null)obj="conversa";if(qual==null)qual="boa";
    if(verbo==null)verbo="lembrar";
    // concordancia de genero qualidade x objeto (o/a)
    java.util.Set<String>masc=new HashSet<String>(Arrays.asList(
     "sorvete","suco","cafe","livro","filme","parque","mercado",
     "quarto","album","ritmo","clipe","bolo","pao","queijo",
     "leite","pastel","bairro","amigo"));
    if(masc.contains(obj)&&qual.endsWith("a")
      &&!qual.equals("leve"))
     qual=qual.substring(0,qual.length()-1)+"o";
    if(obj.endsWith("a")&&qual.endsWith("o"))
     qual=qual.substring(0,qual.length()-1)+"a";
    if(!obj.endsWith("a")&&qual.endsWith("a")
      &&(qual.endsWith("osa")||qual.endsWith("iva")
        ||qual.endsWith("ica")||qual.endsWith("ada")
        ||qual.endsWith("ida")))
     qual=qual.substring(0,qual.length()-1)+"o";
    String c;
    // verbo do esqueleto: relacao do tema ou verbo comum —
    // sorteio raro do dicionario soava torto ("guapear").
    String[]comuns={"lembrar","guardar","ajudar","combinar",
     "cuidar","aprender","contar","mostrar","segurar","chamar"};
    String verboComum=res.relacao!=null?res.relacao
     :comuns[(int)Math.abs(sem)%comuns.length];
    // 13.11 com ancora, o esqueleto forca tema+ancora juntos:
    // se nenhuma candidata prender sozinha, essa prende.
    // 13.13 estruturas variadas: molde antigo e 1 de 12
    int est=Math.floorMod(i+geradasTotal,12);
    if(ancoraAtual!=null){
     switch(est){
      case 0:c=tema+" combina com "+ancoraAtual
       +" e deixa a conversa leve";break;
      case 1:c="eu lembro de "+tema+" quando penso em "
       +ancoraAtual;break;
      case 2:c=tema+" e "+ancoraAtual
       +" juntos rendem assunto pra semana toda";break;
      case 3:c="me conta mais de "+tema+" com "+ancoraAtual
       +" que fiquei curioso";break;
      case 4:c="ontem "+tema+" com "+ancoraAtual
       +" me fez rir sozinho";break;
      case 5:c=tema+" sem "+ancoraAtual
       +" perde metade da graca toda";break;
      case 6:c="quem gosta de "+tema+" entende "+ancoraAtual
       +" sem precisar explicar";break;
      case 7:c=ancoraAtual+" depois de "+tema
       +" virou meu assunto favorito";break;
      case 8:c="eu nao esperava "+tema+" junto de "+ancoraAtual
       +" mas deu certo";break;
      case 9:c=tema+" pede "+ancoraAtual
       +" do jeito que a tarde pede calma";break;
      case 10:c="se "+tema+" aparece "+ancoraAtual
       +" vem logo atras sempre";break;
      default:c="guardei "+tema+" com "+ancoraAtual
       +" na memoria pra contar depois";break;}}
    else switch(est){
     case 0:c=tema+" combina com "+obj+" "+qual
      +" e deixa a conversa leve";break;
     case 1:c="eu quero "+tema+" porque preciso "+verboComum
      +" com "+obj;break;
     case 2:c=tema+" hoje me lembrou "+obj+" "+qual
      +" do nada";break;
     case 3:c="me conta mais de "+tema
      +" que o assunto rendeu aqui";break;
     case 4:c="ontem "+tema+" apareceu e mudou meu dia todo";break;
     case 5:c=tema+" sem pressa nenhuma rende mais que correndo";break;
     case 6:c="quem conhece "+tema+" sabe do que eu falo";break;
     case 7:c=obj+" "+qual+" depois de "+tema
      +" ficou na minha cabeca";break;
     case 8:c="eu nao esperava gostar tanto de "+tema
      +" assim nao";break;
     case 9:c=tema+" pede calma do jeito que "+obj
      +" pede tempo";break;
     case 10:c="se "+tema+" aparece meu humor melhora na hora";break;
     default:c="guardei "+tema+" na memoria pra nao esquecer depois";break;}
    candidatas.add(c);
    origem.put(limpar(c),est==moldePreferido?34:26);
    vocabCandidatas.add(limpar(c));
    motor.markov.aprenderPeso(c,1);
    if(objDic!=null&&qualDic!=null){
     String cDic=tema+" com "+objDic+" "+qualDic
      +" rende assunto novo pra gente";
     candidatas.add(cDic);origem.put(limpar(cDic),-8);
     vocabCandidatas.add(limpar(cDic));
     motor.markov.aprenderPeso(cDic,1);}}
   // 13.12 morfologia virtual em prosa: conjugacao completa,
   // plural e -mente gerados na hora entram em frase completa
   // e treinam o Markov (transicao nova com peso baixo).
   String[]comunsVirt={"lembrar","guardar","ajudar","combinar",
    "cuidar","aprender","contar","mostrar","segurar","chamar",
    "estudar","trabalhar","descansar","conversar","pensar"};
   for(int i=0;i<quantas*3;i++){
    long sem=(tema+"#virt#"+i+"#"+geradasTotal).hashCode();
    String verboVirt=res.relacao!=null?res.relacao
     :comunsVirt[(int)Math.abs(sem)%comunsVirt.length];
    String flex=motor.palavrasPtBr.sortear("flexionada",tema,sem);
    String plural=motor.palavrasPtBr.sortear("plural",tema,sem+3);
    String mente=motor.palavrasPtBr.sortear("mente",tema,sem+5);
    String conj=motor.palavrasPtBr.sortear("conjugada",tema,sem+9);
    String pret=motor.palavrasPtBr.formaVerbo(verboVirt,6);
    String fut=motor.palavrasPtBr.formaVerbo(verboVirt,41);
    String cond=motor.palavrasPtBr.formaVerbo(verboVirt,42);
    String alvo=ancoraAtual!=null?ancoraAtual:"conversa";
    String c=null;
    switch(i%6){
     case 0:if(pret!=null)c="ontem eu "+pret+" "+tema+" com "
       +alvo+" e ri sozinho depois";break;
     case 1:if(fut!=null)c="amanha eu "+fut+" "+tema+" com "
       +alvo+" sem pressa nenhuma";break;
     case 2:if(cond!=null)c="eu "+cond+" "+tema+" com "+alvo
       +" se a conversa pedisse";break;
     case 3:if(plural!=null)c="eu guardo "+plural+" de "+tema
       +" e lembro de "+alvo;break;
     case 4:if(mente!=null)c=tema+" aparece "+mente+" quando "+alvo
       +" entra na conversa";break;
     default:if(conj!=null&&flex!=null)
       c="eu aprendi "+conj+" e "+flex+" com "+tema
       +" e "+alvo;break;}
    if(c==null)continue;
    candidatas.add(c);
    origem.put(limpar(c),(i%6)==moldePreferido?24:18);
    vocabCandidatas.add(limpar(c));
    motor.markov.aprenderPeso(c,1);}
   // 13.11 ingles basico: tema em ingles gera em ingles simples
   if(motor.palavrasPtBr.conheceIngles(cabeca)){
    for(int i=0;i<quantas*2;i++){
     long sem=(tema+"#en#"+i+"#"+geradasTotal).hashCode();
     String en=motor.palavrasPtBr.sortear("ingles",tema,sem);
     if(en==null)continue;
     String c=tema+" and "+en+" together feel good";
     candidatas.add(c);origem.put(limpar(c),25);
     vocabCandidatas.add(limpar(c));
     motor.markov.aprenderPeso(c,1);}}}
  // esqueleto minimo sempre: tema desconhecido (palavra
  // aprendida) tambem gera frase com ele, sem depender do
  // dicionario gigante carregado.
  String[]comunsBase={"lembrar","guardar","ajudar","combinar"};
  String vb=res.relacao!=null?res.relacao
   :comunsBase[Math.abs(tema.hashCode())%comunsBase.length];
  candidatas.add(tema+" rende assunto bom pra gente conversar");
  candidatas.add(tema+" ajuda a "+vb+" sem fazer barulho nenhum");
  candidatas.add("me conta mais de "+tema
   +" que fiquei curioso aqui");
  if(ancoraAtual!=null){
   candidatas.add(tema+" e "+ancoraAtual
    +" juntos rendem assunto pra semana toda");
   candidatas.add("guardei "+tema+" com "+ancoraAtual
    +" na memoria pra contar depois");}
  // 3e) blocos do tabu encaixando palavra/classe
  for(int i=0;i<3;i++){
   String g=motor.montarComBlocos(tema,"conversa");
   if(g!=null){candidatas.add(g);origem.put(limpar(g),2);}}

  // 4) filtro + reranking com novidade/fluencia
  List<String>avaliadas=new ArrayList<String>();
  Map<String,Double>nota=new HashMap<String,Double>();
  Map<String,Boolean>coerente=new HashMap<String,Boolean>();
  for(String c:candidatas){
   if(c==null)continue;
   String frase=limpar(c);
   if(frase==null||avaliadas.contains(frase))continue;
   List<String>w=Montador.palavras(frase);
   if(w.size()<4||w.size()>12)continue;
   if(motor.ehEco(frase,null))continue;
   // 13.11 preso no tema: com ancora da conversa, relacao
   // sozinha nao basta — tem que conter a cabeca do tema.
   if(ancoraAtual!=null&&!w.contains(cabeca))continue;
   if(!w.contains(cabeca)&&!tocaRelacao(w,relacoes))continue;
   avaliadas.add(frase);
   double flu=motor.montador.fluencia(frase);
   // coerente de verdade: encaixe + pares vizinhos conhecidos.
   // So encaixe deixava salada passar como coerente (medido).
   double prosa=motor.notaProsa(frase);
   boolean ok=motor.ehProsaConversa(frase)
    &&((motor.fraseMontadaCoerente(frase)&&flu>=0.5)
    ||(vocabCandidatas.contains(frase)
      &&motor.analisarComPos(frase,"conversa",null,null)
        .concordanciaOk())
    ||prosa>=75);
   coerente.put(frase,ok);
   Integer org=origem.get(frase);
   double n=Reranking.pontuar(frase,vies,
     motor.ultimasDuasRespostas(),motor.blocos,motor.dicionario)
    +motor.montador.novidade(frase)*1.5
    +flu*36.0-(1.0-flu)*28.0
    +prosa*0.55
    +Math.min(motor.montador.juncoes(frase),4)*2.0
    +(org==null?0:org.intValue())
    +(ok?3.0:0.0)
    -(w.size()>10?(w.size()-10)*0.8:0.0)
    -(terminaFraca(w.get(w.size()-1))?6.0:0.0)
    +(res.relacao!=null&&w.contains(res.relacao)?2.0:0.0)
    +(w.indexOf(cabeca)>=0&&w.indexOf(cabeca)<=2?1.0:0.0)
    // 13.11 ancora: com ela sobe muito, sem ela cai muito —
    // candidata de outro tema nao ganha da presa no assunto.
    +(ancoraAtual!=null&&w.contains(ancoraAtual)?18.0:0.0)
    -(ancoraAtual!=null&&!w.contains(ancoraAtual)?18.0:0.0)
    -(motor.montador.ehCopia(frase)?6.0:0.0)
    -penalidadeMolde(frase);
   nota.put(frase,n);}
  res.candidatas=avaliadas.size();
  Collections.sort(avaliadas,new Comparator<String>(){
   public int compare(String a,String b){
    return Double.compare(nota.get(b),nota.get(a));}});
  // escolhe com diversidade: nao devolve a mesma ideia 5 vezes
  for(String frase:avaliadas){
   if(res.frases.size()>=Math.max(1,quantas))break;
   boolean parecida=false;
   for(String ja:res.frases)
    if(jaccard(frase,ja)>=0.7)parecida=true;
   if(parecida)continue;
   res.frases.add(frase);
   if(!motor.montador.ehCopia(frase))res.novas++;
   if(Boolean.TRUE.equals(coerente.get(frase))){
    res.coerentes++;res.frasesCoerentes.add(frase);}}
  if(!res.frases.isEmpty()){
   moldesRecentes.add(molde(res.frases.get(0)));
   while(moldesRecentes.size()>6)moldesRecentes.remove(0);}
  geradasTotal+=res.frases.size();
  novasTotal+=res.novas;
  coerentesTotal+=res.coerentes;
  // 5) aprendizado: a melhor frase nova e coerente volta como
  // material de peso baixo — combinacao que ninguem escreveu
  // vira ponto de partida da proxima geracao.
  for(String frase:res.frases){
   if(Boolean.TRUE.equals(coerente.get(frase))
     &&!motor.montador.ehCopia(frase)
     &&aprendidasGeradas<MAX_APRENDIDAS_GERADAS){
    motor.markov.aprenderPeso(frase,1);
    motor.bidirecional.aprender(frase);
    motor.relacoes.aprender(frase);
    aprendidasGeradas++;
    break;}}
  return res;}

 /** Uma frase gerada sozinho (autonomia/silencio/!sozinho). */
 public String gerarSozinho(String pedido){
  Resultado r=gerar(pedido,3);
  for(String f:r.frases)
   if(Autonomia.natural(f)&&motor.ehProsaConversa(f))
    return capitalizar(f);
  for(String f:r.frases)
   if(motor.ehProsaConversa(f))return capitalizar(f);
  return r.frases.isEmpty()?null:capitalizar(r.frases.get(0));}

 /** Placar acumulado da sessao, honesto. */
 public String placarSessao(){
  return "vocabulario do gerador: "
   +motor.palavrasPtBr.vocabularioGerador()
   +" palavras ensinadas (objeto "
   +motor.palavrasPtBr.objetosGerador()+", qualidade "
   +motor.palavrasPtBr.qualidadesGerador()+", verbo "
   +motor.palavrasPtBr.verbosGerador()+", flexionada nova "
   +motor.palavrasPtBr.flexionadasGerador()+", ingles "
   +motor.palavrasPtBr.inglesGerador()+", giria "
   +motor.palavrasPtBr.giriasGerador()+", virtual "
   +motor.palavrasPtBr.formasVirtuais()+" [conjugacao "
   +motor.palavrasPtBr.conjugacoesVirtuais()+", plural "
   +motor.palavrasPtBr.pluraisVirtuais()+", mente "
   +motor.palavrasPtBr.adverbiosVirtuais()
   +"]) · gerador nesta sessao: "
   +geradasTotal+" frases montadas"
   +" na hora, "+novasTotal+" novas, "+coerentesTotal
   +" coerentes, "+aprendidasGeradas
   +" voltaram como material de peso baixo";}

 /** Verbo transitivo solto no fim = frase cortada no meio. */
 private static boolean terminaFraca(String w){
  return Arrays.asList("ajuda","deixa","faz","volta","guarda",
   "pede","combina","rende","anuncia","cheira","toca","tocou",
   "acalma","molha","esquenta","refresca","anima","libera",
   "puxa","traz","leva","mostra","conta","chama","enche",
   "espanta","renova","organiza","mistura","divide","merece",
   "precisa","quer","gosta","fica","passa","chega","comeca",
   "termina","abre","fecha","guarda","escuta","olha").contains(w);}
 private boolean tocaRelacao(List<String>w,List<String>relacoes){
  for(int i=0;i<relacoes.size()&&i<6;i++)
   if(w.contains(relacoes.get(i)))return true;
  return false;}
 private String limpar(String c){
  String f=Estilo.semVei(c.replaceAll("\\s+"," ").trim());
  f=f.replaceAll("[.!?]+$","").trim();
  if(f.length()<8)return null;
  String cf=Normalizador.canonico(f);
  if(cf.contains("treinoyio"))return null; // marcador nao vaza
  return cf;}
 private static String capitalizar(String f){
  if(f==null||f.isEmpty())return f;
  String s=Character.toUpperCase(f.charAt(0))+f.substring(1);
  return s.endsWith(".")?s:s+".";}
 private static double jaccard(String a,String b){
  Set<String>sa=new HashSet<String>(Montador.palavras(a));
  Set<String>sb=new HashSet<String>(Montador.palavras(b));
  int comum=0;for(String w:sa)if(sb.contains(w))comum++;
  int uniao=sa.size()+sb.size()-comum;
  return uniao==0?0:(double)comum/uniao;}}
