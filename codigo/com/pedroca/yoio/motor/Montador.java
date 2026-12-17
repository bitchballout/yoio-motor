package com.pedroca.yoio.motor;
import java.util.*;
/**
 * YIO-2 montador: monta palavra por palavra a partir do que aprendeu
 * (conversa, dicionario, pesquisa cortada em frases) — sem IA e sem
 * resposta pronta. A frase sai de recombinacao: trigramas aprendidos
 * sao costurados em juncoes novas, guiados pelo tema, com penalidade
 * de repeticao. Se o unico caminho possivel for copiar uma frase
 * aprendida, devolve null em vez de ensaiar: copia nao e montar.
 */
public final class Montador{
 private final List<List<String>>corpus=new ArrayList<List<String>>();
 private final List<Set<String>>shinglesCorpus=new ArrayList<Set<String>>();
 private final Map<String,List<Integer>>indiceShingle=new HashMap<String,List<Integer>>();
 private final Map<String,Map<String,Integer>>tri=new HashMap<String,Map<String,Integer>>();
 private final Map<String,Map<String,Integer>>bi=new HashMap<String,Map<String,Integer>>();
 private final List<String[]>inicios=new ArrayList<String[]>();
 private final Set<String>finais=new HashSet<String>();
 private final Map<String,Integer>freq=new HashMap<String,Integer>();
 // Indices/cache p/ montar rapido: sem varrer o corpus a cada candidato.
 private final Set<String>corpusJunto=new HashSet<String>();
 private final List<String>corpusTexto=new ArrayList<String>();
 private final Map<String,List<Integer>>indicePalavra=new HashMap<String,List<Integer>>();
 private final Map<String,List<String[]>>inicioPorPalavra=new HashMap<String,List<String[]>>();
 private List<String>opcoesSalto=null;
 // 12.2: vies de tema da sessao (tema quente/entidade): transicao
 // pra palavra ligada a ele pesa 3x, alem do alvo do pedido.
 private final Set<String>viesTema=new HashSet<String>();
 private final Set<String>viesRadicais=new HashSet<String>();
 private int recuos=0;
 private final Random rnd;
 /** 12.2: tema quente/entidade da sessao pro vies 3x. */
 public void definirViesTema(Collection<String>temaEntidade){
  viesTema.clear();viesRadicais.clear();
  if(temaEntidade==null)return;
  for(String t:temaEntidade)if(t!=null)
   for(String w:palavras(t))if(w.length()>1){
    viesTema.add(w);viesRadicais.add(Radical.radical(w));}}
 public boolean temVies(String palavra){
  return palavra!=null&&(viesTema.contains(palavra)
   ||viesRadicais.contains(Radical.radical(palavra)));}
 /** Quantas vezes o backoff pro unigrama salvou um candidato. */
 public int recuos(){return recuos;}
 /** 12.4 limpar tudo da tela de memoria: corpus aprendido sai. */
 public void limpar(){
  corpus.clear();shinglesCorpus.clear();indiceShingle.clear();
  tri.clear();bi.clear();inicios.clear();finais.clear();freq.clear();
  corpusJunto.clear();corpusTexto.clear();indicePalavra.clear();
  inicioPorPalavra.clear();opcoesSalto=null;
  viesTema.clear();viesRadicais.clear();recuos=0;}
 public Montador(){this(new Random());}
 public Montador(long semente){this(new Random(semente));}
 private Montador(Random r){rnd=r;}

 /** Palavras com artigo/preposicao: montar precisa da frase inteira. */
 static List<String>palavras(String s){
  List<String>o=new ArrayList<String>();
  for(String w:Normalizador.canonico(s).split(" "))if(w.length()>0)o.add(w);
  return o;}

 public static final int MAX_CORPUS=5000;
 public void aprender(String frase){
  List<String>w=palavras(frase);
  if(w.size()<3)return;
  String junto=juntar(w);
  if(corpusJunto.contains(junto))return;
  if(corpus.size()>=MAX_CORPUS){ // memoria tem limite: sai a mais velha
   List<List<String>>restantes=new ArrayList<List<String>>(corpus.subList(500,corpus.size()));
   corpus.clear();shinglesCorpus.clear();indiceShingle.clear();
   tri.clear();bi.clear();inicios.clear();finais.clear();freq.clear();
   corpusJunto.clear();corpusTexto.clear();indicePalavra.clear();
   inicioPorPalavra.clear();opcoesSalto=null;
   for(List<String>r:restantes)aprender(juntar(r));}
  corpus.add(w);corpusJunto.add(junto);corpusTexto.add(junto);opcoesSalto=null;
  Set<String>sh=shingles(w);shinglesCorpus.add(sh);
  for(String x:new HashSet<String>(w)){List<Integer>l=indicePalavra.get(x);
   if(l==null){l=new ArrayList<Integer>();indicePalavra.put(x,l);}
   l.add(corpus.size()-1);}
  for(String x:sh){List<Integer>l=indiceShingle.get(x);
   if(l==null){l=new ArrayList<Integer>();indiceShingle.put(x,l);}
   l.add(corpus.size()-1);}
  String[]ini=new String[]{w.get(0),w.get(1)};inicios.add(ini);
  for(int k=0;k<2;k++){List<String[]>l=inicioPorPalavra.get(ini[k]);
   if(l==null){l=new ArrayList<String[]>();inicioPorPalavra.put(ini[k],l);}
   if(k==0||!ini[1].equals(ini[0]))l.add(ini);}
  finais.add(w.get(w.size()-1));
  for(String x:w){Integer n=freq.get(x);freq.put(x,n==null?1:n+1);}
  for(int i=0;i+2<w.size();i++)contar(tri,w.get(i)+" "+w.get(i+1),w.get(i+2));
  for(int i=0;i+1<w.size();i++)contar(bi,w.get(i),w.get(i+1));}

 /** Pesquisa cortando palavras: texto de fonte vira frases do corpus. */
 private static final java.util.regex.Pattern P_SCRIPT=
  java.util.regex.Pattern.compile("(?is)<script.*?</script>");
 private static final java.util.regex.Pattern P_STYLE=
  java.util.regex.Pattern.compile("(?is)<style.*?</style>");
 private static final java.util.regex.Pattern P_TAG=
  java.util.regex.Pattern.compile("<[^>]+>");
 private static final java.util.regex.Pattern P_ENT=
  java.util.regex.Pattern.compile("&[a-z]+;");
 private static final java.util.regex.Pattern P_CORTE=
  java.util.regex.Pattern.compile("[.!?;\\n]+");
 public int aprenderTexto(String texto){
  if(texto==null)return 0;
  // Fonte de pesquisa vem suja: tira tag/entidade antes de cortar.
  String limpo=P_ENT.matcher(P_TAG.matcher(P_STYLE.matcher(
   P_SCRIPT.matcher(texto).replaceAll(" ")).replaceAll(" "))
   .replaceAll(" ")).replaceAll(" ")
   .replace("&amp;"," e ").replace("&nbsp;"," ");
  int antes=corpus.size();
  for(String parte:P_CORTE.split(limpo))aprender(parte);
  return corpus.size()-antes;}

 private static void contar(Map<String,Map<String,Integer>>m,String k,String v){
  Map<String,Integer>c=m.get(k);
  if(c==null){c=new HashMap<String,Integer>();m.put(k,c);}
  Integer n=c.get(v);c.put(v,n==null?1:n+1);}

 public int tamanhoCorpus(){return corpus.size();}
 /** Frases do corpus (cópia) p/ Markovify local montar do mesmo material. */
 public List<String>frasesCorpus(){
  List<String>out=new ArrayList<String>();
  for(List<String>w:corpus)out.add(juntar(w));
  return out;}
 public int vocabulario(){return freq.size();}
 /** Palavra já vista no corpus (conversa/pesquisa cortada)? */
 public boolean conhece(String palavra){
  return palavra!=null&&freq.containsKey(Normalizador.canonico(palavra));}

 /** 1 = frase nova; 0 = copia de frase aprendida (shingles de 3). */
 public double novidade(String texto){return novidade(palavras(texto));}
 double novidade(List<String>w){
  Set<String>meus=shingles(w);
  if(meus.isEmpty())return 0;
  // So frase que divide shingle pode parecer copia: indice invertido.
  Map<Integer,Integer>inter=new HashMap<Integer,Integer>();
  for(String x:meus){List<Integer>l=indiceShingle.get(x);
   if(l!=null)for(Integer idx:l){
    Integer n=inter.get(idx);inter.put(idx,n==null?1:n+1);}}
  double pior=0;
  for(Map.Entry<Integer,Integer>e:inter.entrySet()){
   int uniao=meus.size()+shinglesCorpus.get(e.getKey()).size()-e.getValue();
   if(uniao>0)pior=Math.max(pior,(double)e.getValue()/uniao);}
  return 1.0-pior;}

 /** Copia/ensaiada: igual a uma aprendida ou contida nela. */
 public boolean ehCopia(String texto){return ehCopia(palavras(texto));}
 boolean ehCopia(List<String>w){
  if(w.isEmpty())return true;
  String junto=juntar(w);
  if(corpusJunto.contains(junto))return true;
  // Contida/contendo implica shingle em comum: so olha candidatas
  // do indice invertido, nao o corpus inteiro a cada montagem.
  Set<Integer>candidatas=new HashSet<Integer>();
  for(String x:shingles(w)){List<Integer>l=indiceShingle.get(x);
   if(l!=null)candidatas.addAll(l);}
  for(Integer idx:candidatas){
   String dela=corpusTexto.get(idx);
   if(dela.contains(junto)||junto.contains(dela))return true;}
  return false;}

 /**
  * Fluencia: fracao dos pares vizinhos (bigramas) que ele ja viu
  * andando juntos. Montar bem e costurar pedaco conhecido em ordem
  * nova — juncao nova de trigrama com bigrama fluente soa frase,
  * nao sorteio de palavra. 1 = todo par ja existia; 0 = nenhum.
  */
 public double fluencia(String texto){return fluencia(palavras(texto));}
 double fluencia(List<String>w){
  if(w.size()<2)return 0;
  int vistos=0;
  for(int i=0;i+1<w.size();i++){
   Map<String,Integer>c=bi.get(w.get(i));
   if(c!=null&&c.containsKey(w.get(i+1)))vistos++;}
  return (double)vistos/(w.size()-1);}

 /** Juncoes novas: trigramas da saida que nunca existiram no corpus. */
 public int juncoes(String texto){return juncoes(palavras(texto));}
 int juncoes(List<String>w){int n=0;
  for(int i=0;i+2<w.size();i++){
   Map<String,Integer>c=tri.get(w.get(i)+" "+w.get(i+1));
   if(c==null||!c.containsKey(w.get(i+2)))n++;}
  return n;}

 public String gerar(String tema,int palavras){return gerar(tema,palavras,null);}

 /**
  * Monta texto de exatamente N palavras sobre o tema (tema pode ser
  * null). Gera muitos candidatos e fica com o melhor por: tema,
  * novidade, juncoes novas e diversidade. Null se nao der pra montar
  * sem copiar — ai o certo e pesquisar/aprender mais, nao ensaiar.
  */
 /** Frases do corpus onde tema e palavra andam juntos: e dai que
  * sai a avaliacao (bom/ruim) da opiniao, nao de frase pronta. */
 public int contarJunto(Collection<String>tema,Collection<String>palavrasAlvo){
  Set<Integer>comTema=new HashSet<Integer>();
  for(String w:new HashSet<String>(tema)){List<Integer>l=indicePalavra.get(w);
   if(l!=null)comTema.addAll(l);}
  if(comTema.isEmpty())return 0;
  Set<Integer>comPalavra=new HashSet<Integer>();
  for(String w:new HashSet<String>(palavrasAlvo)){List<Integer>l=indicePalavra.get(w);
   if(l!=null)comPalavra.addAll(l);}
  comTema.retainAll(comPalavra);
  return comTema.size();}

 /** Monta exigindo palavras na saida (ex.: a avaliacao bom/ruim
  * tem que aparecer montada na frase, nao colada depois). */
 public String gerarCom(String tema,int palavras,Collection<String>extras,
   Collection<String>obrigatorias){
  return gerarInterno(tema,palavras,extras,obrigatorias);}

 public String gerar(String tema,int palavras,Collection<String>extras){
  return gerarInterno(tema,palavras,extras,null);}

 private String gerarInterno(String tema,int palavras,Collection<String>extras,
   Collection<String>obrigatorias){
  // Montar e recombinar fontes: com menos de 3 frases so da recorte.
  if(palavras<3||corpus.size()<3)return null;
  Set<String>alvo=new HashSet<String>();
  if(tema!=null)alvo.addAll(palavras(tema));
  if(extras!=null)for(String e:extras)alvo.addAll(palavras(e));
  if(obrigatorias!=null)alvo.addAll(obrigatorias);
  // Palavra de funcao nao e tema: "e" do significado do dicionario
  // nao pode fazer qualquer frase passar como "sobre lore".
  alvo.removeIf(w->pendurada(w)||w.length()<=1); // "ia" e tema, nao funcao
  List<String>temaPalavras=tema==null?null:palavras(tema);
  if(tema!=null&&!temaPalavras.isEmpty()){
   boolean conhece=false;
   for(String w:alvo)if(freq.containsKey(w))conhece=true;
   if(!conhece)return null;} // tema nunca aprendido: pesquisar antes
  String melhor=null;double melhorNota=-1e9;
  for(int tentativa=0;tentativa<48;tentativa++){ // 13.3 corpus maior, menos tentativas
   List<String>c=candidato(alvo,palavras);
   if(c==null||c.size()!=palavras)continue;
   if(pendurada(c.get(c.size()-1))||ehCopia(c))continue;
   double nov=novidade(c);
   if(nov<0.25)continue;
   String texto=juntar(c);
   if(tema!=null){boolean temTema=false;
    for(String w:temaPalavras)if(c.contains(w))temTema=true;
    // Tema via dicionario (lore->historia) tambem conta como tema.
    if(!temTema)for(String w:c)if(alvo.contains(w))temTema=true;
    if(!temTema)continue;}
   if(obrigatorias!=null&&!c.containsAll(obrigatorias))continue;
   double nota=pontuar(c,alvo,nov,temaPalavras);
   if(nota>melhorNota){melhorNota=nota;melhor=texto;}
   if((tentativa>=16&&melhorNota>8.5)||(tentativa>=8&&melhorNota>11))break;} // ja montou bem: nao gasta tempo
  // Sem juncao nova nao houve montagem, so recorte: recusa.
  if(melhor==null||juncoes(melhor)==0)return null;
  return melhor;}

 private double pontuar(List<String>c,Set<String>alvo,double nov,List<String>temaExato){
  int tema=0;for(String w:c)if(alvo.contains(w))tema++;
  // Palavra exata do tema ("ia") pesa mais que parente do dicionario:
  // opiniao sobre ia tem que falar de ia, nao de qualquer tecnologia.
  int exato=0;if(temaExato!=null)for(String w:c)if(temaExato.contains(w))exato++;
  double diversidade=(double)new HashSet<String>(c).size()/c.size();
  double fim=finais.contains(c.get(c.size()-1))?0.5:0;
  int repetidas=c.size()-new HashSet<String>(c).size();
  // Fluencia pesa junto da novidade: novo no conjunto, conhecido
  // no par vizinho. Sem isso ele costurava "do celular a tela".
  return Math.min(tema,3)*1.5+Math.min(exato,2)*3.0+nov*4.0+juncoes(c)*0.7
   +fluencia(c)*2.0+diversidade*2.5+fim-repetidas*1.2;}
 /** Frase nao termina em artigo/preposicao: isso e pedaco, nao texto. */
 static boolean pendurada(String w){
  return w.equals("a")||w.equals("o")||w.equals("e")||w.equals("de")
   ||w.equals("do")||w.equals("da")||w.equals("no")||w.equals("na")
   ||w.equals("em")||w.equals("com")||w.equals("para")||w.equals("que")
   ||w.equals("um")||w.equals("uma")||w.equals("meu")||w.equals("minha")
   ||w.equals("seu")||w.equals("sua")||w.equals("eu")||w.equals("ele")||w.equals("ela");}

 private List<String>candidato(Set<String>alvo,int palavras){
  String[]inicio=escolherInicio(alvo);
  if(inicio==null)return null;
  List<String>out=new ArrayList<String>(Arrays.asList(inicio));
  while(out.size()<palavras){
   Map<String,Integer>cand=null;
   // Juncao: as vezes segue o bigrama em vez do trigrama — e ai que
   // dois pedacos aprendidos se costuram numa frase que nunca existiu.
   boolean costurar=out.size()>=3&&rnd.nextDouble()<0.45;
   if(out.size()>=2&&!costurar)cand=tri.get(out.get(out.size()-2)+" "+out.get(out.size()-1));
   if(cand==null||cand.isEmpty())cand=bi.get(out.get(out.size()-1));
   if((cand==null||cand.isEmpty())&&out.size()>=2)
    cand=tri.get(out.get(out.size()-2)+" "+out.get(out.size()-1));
   if(cand==null||cand.isEmpty()){
    // 12.2 backoff de Katz: bigrama sem continuacao recua pro
    // unigrama (frequencia no corpus) antes de encerrar/desistir.
    cand=backoffUnigrama();
    if(cand!=null&&!cand.isEmpty())recuos++;}
   if(cand==null||cand.isEmpty()){
    // Beco sem saida: salta pra palavra do tema/vocabulario que
    // continua a frase (juncao), em vez de desistir ou copiar.
    String salto=salto(out,alvo);
    if(salto==null||out.size()>=palavras-1)return null;
    out.add(salto);continue;}
   String prox=sortear(cand,out,alvo,palavras);
   if(prox==null)return null;
   out.add(prox);}
  return out;}

 /** Unigrama do corpus: palavra -> frequencia, so palavra de
  * conteudo que tem continuacao (senao o beco so muda de lugar). */
 Map<String,Integer>backoffUnigrama(){
  Map<String,Integer>uni=new HashMap<String,Integer>();
  for(Map.Entry<String,Integer>e:freq.entrySet())
   if(bi.containsKey(e.getKey())&&!pendurada(e.getKey()))
    uni.put(e.getKey(),e.getValue());
  return uni.isEmpty()?null:uni;}
 private String salto(List<String>out,Set<String>alvo){
  if(opcoesSalto==null){opcoesSalto=new ArrayList<String>();
   for(String w:freq.keySet())
    if(bi.containsKey(w)&&!pendurada(w))opcoesSalto.add(w);}
  List<String>opcoes=new ArrayList<String>();
  for(String w:opcoesSalto)if(!out.contains(w))opcoes.add(w);
  if(opcoes.isEmpty())return null;
  List<String>doTema=new ArrayList<String>();
  for(String w:opcoes)if(alvo.contains(w))doTema.add(w);
  List<String>fonte=doTema.isEmpty()?opcoes:doTema;
  return fonte.get(rnd.nextInt(fonte.size()));}
 private String[]escolherInicio(Set<String>alvo){
  if(inicios.isEmpty())return null;
  if(rnd.nextDouble()>=0.35){
   List<String[]>doTema=null;
   for(String w:alvo){List<String[]>l=inicioPorPalavra.get(w);
    if(l!=null&&!l.isEmpty()){
     if(doTema==null)doTema=new ArrayList<String[]>(l);
     else doTema.addAll(l);}}
   if(doTema!=null&&!doTema.isEmpty())
    return doTema.get(rnd.nextInt(doTema.size()));}
  return inicios.get(rnd.nextInt(inicios.size()));}

 private String sortear(Map<String,Integer>cand,List<String>out,
   Set<String>alvo,int palavras){
  double total=0;Map<String,Double>pesos=new HashMap<String,Double>();
  for(Map.Entry<String,Integer>e:cand.entrySet()){
   String w=e.getKey();
   double peso=Math.sqrt(e.getValue()); // temperatura: achata o obvio
   if(alvo.contains(w))peso*=4.0;
   if(temVies(w))peso*=3.0; // 12.2: tema quente/entidade da sessao
   int usados=0;for(String x:out)if(x.equals(w))usados++;
   if(usados>0)peso*=Math.pow(0.12,usados); // anti-repeticao
   if(usados>=1&&!pendurada(w)&&!alvo.contains(w))peso=0; // conteudo nao repete
   if(usados>=2&&!pendurada(w))peso=0; // tema no maximo 2x
   if(out.size()>=2){ // trigrama repetido = loop, proibido
    String novo=out.get(out.size()-2)+" "+out.get(out.size()-1)+" "+w;
    for(int i=0;i+2<out.size();i++)
     if((out.get(i)+" "+out.get(i+1)+" "+out.get(i+2)).equals(novo))peso=0;}
   if(w.equals(out.get(out.size()-1)))peso*=0.01;
   if(pendurada(w)&&pendurada(out.get(out.size()-1)))peso*=0.05;
   if(w.equals("e")){int es=0;for(String x:out)if(x.equals("e"))es++;
    if(es>=2)peso*=0.08;} // "e ... e ... e" cansa
   if(out.size()==palavras-1&&finais.contains(w))peso*=2.5;
   pesos.put(w,peso);total+=peso;}
  double r=rnd.nextDouble()*total;
  for(Map.Entry<String,Double>e:pesos.entrySet()){
   r-=e.getValue();if(r<=0)return e.getKey();}
  return null;}

 /** Varias montagens do mesmo pedido: nenhuma igual a outra. */
 public List<String>gerarVariacoes(String tema,int palavras,int quantas,
   Collection<String>extras){
  List<String>out=new ArrayList<String>();
  for(int t=0;t<quantas*12&&out.size()<quantas;t++){
   String g=gerar(tema,palavras,extras);
   if(g!=null&&!out.contains(g))out.add(g);}
  return out;}

 /**
  * Poema montado verso a verso: cada verso e geracao nova sobre o
  * tema, sem repetir verso, preferindo rima de sufixo com o anterior
  * quando o corpus oferece. Null se nao der pra montar os versos.
  */
 public String gerarPoema(String tema,int versos,int palavrasPorVerso,
   Collection<String>extras){
  List<String>linhas=new ArrayList<String>();
  List<Set<String>>conjuntos=new ArrayList<Set<String>>();
  for(int v=0;v<versos;v++){
   String melhor=null;double melhorNota=-1e9;
   for(int t=0;t<24;t++){
    int tam=palavrasPorVerso+(t<12?0:(t%2==0?1:-1));
    String linha=gerar(tema,Math.max(4,tam),extras);
    if(linha==null||linhas.contains(linha))continue;
    double nota=novidade(linha);
    Set<String>a=new HashSet<String>(palavras(linha));
    for(Set<String>outra:conjuntos){ // verso parecido demais: penaliza
     int comum=0;for(String w:outra)if(a.contains(w))comum++;
     nota-=comum*0.35;}
    if(!linhas.isEmpty()&&rima(linhas.get(linhas.size()-1),linha))nota+=2.5;
    if(nota>melhorNota){melhorNota=nota;melhor=linha;}}
   if(melhor==null)return linhas.isEmpty()?null:juntarLinhas(linhas);
   linhas.add(melhor);conjuntos.add(new HashSet<String>(palavras(melhor)));}
  return juntarLinhas(linhas);}

 /** Avaliacao em massa: quantas montagens, copias, novidade media. */
 public String avaliar(String tema,int palavras,int vezes,Collection<String>extras){
  int montou=0,copias=0;double nov=0,flu=0;int junc=0;
  for(int i=0;i<vezes;i++){
   String g=gerar(tema,palavras,extras);
   if(g==null)continue;
   montou++;if(ehCopia(g))copias++;
   nov+=novidade(g);flu+=fluencia(g);junc+=juncoes(g);}
  return "montou="+montou+"/"+vezes+" copias="+copias
   +" novidadeMedia="+(montou==0?"0":String.format(java.util.Locale.US,"%.2f",nov/montou))
   +" fluenciaMedia="+(montou==0?"0":String.format(java.util.Locale.US,"%.2f",flu/montou))
   +" juncoesMedia="+(montou==0?"0":String.format(java.util.Locale.US,"%.1f",(double)junc/montou));}
 /** Corpus salvo entre aberturas: uma frase aprendida por linha. */
 public String serializar(){
  StringBuilder sb=new StringBuilder();
  for(List<String>s:corpus){if(sb.length()>0)sb.append('\n');sb.append(juntar(s));}
  return sb.toString();}
 public void desserializar(String dados){
  if(dados==null)return;
  for(String linha:dados.split("\n"))aprender(linha);}
 public static boolean rima(String a,String b){
  List<String>wa=palavras(a),wb=palavras(b);
  if(wa.isEmpty()||wb.isEmpty())return false;
  String x=wa.get(wa.size()-1),y=wb.get(wb.size()-1);
  if(x.equals(y)||x.length()<3||y.length()<3)return false;
  return x.substring(x.length()-2).equals(y.substring(y.length()-2));}

 private static Set<String>shingles(List<String>w){
  Set<String>s=new HashSet<String>();
  for(int i=0;i+2<w.size();i++)s.add(w.get(i)+" "+w.get(i+1)+" "+w.get(i+2));
  return s;}
 private static String juntar(List<String>w){
  StringBuilder sb=new StringBuilder();
  for(String x:w){if(sb.length()>0)sb.append(' ');sb.append(x);}
  return sb.toString();}
 private static String juntarLinhas(List<String>linhas){
  StringBuilder sb=new StringBuilder();
  for(String l:linhas){if(sb.length()>0)sb.append('\n');sb.append(l);}
  return sb.toString();}}
