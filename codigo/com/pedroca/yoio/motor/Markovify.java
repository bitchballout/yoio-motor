package com.pedroca.yoio.motor;
import java.util.*;
/**
 * 10.7: Markovify estilo local, sem API e sem biblioteca morta.
 *
 * Reimplementação em Java puro do jeito Markovify de gerar:
 * cadeia de Markov com state_size configurável (1-3), começo/fim
 * de frase, transições com peso, make_sentence com tentativas e
 * rejeição por overlap (não devolve frase copiada do corpus:
 * maior trecho comum limitado por razão e total), frase curta
 * por caracteres, frase começando com palavra dada e combinação
 * de modelos com pesos. Tudo no aparelho, corpus do próprio yoio.
 *
 * 12.2: backoff de Katz + viés de tema. Se o estado (bigrama,
 * state_size=2) não tem continuação — ou só tem fim de frase e a
 * frase ainda está curta — recua pro unigrama (state_size=1, a
 * última palavra) antes de encerrar. Transição pra palavra ligada
 * ao tema quente/entidade da sessão pesa 3x (PESO_VIES_TEMA).
 */
public final class Markovify{
 private static final String BEGIN="\u0001BEGIN",END="\u0001END";
 private final int stateSize;
 private final Random rnd;
 private final List<List<String>>corpus=new ArrayList<List<String>>();
 private final Map<List<String>,Map<String,Integer>>chain=
  new HashMap<List<String>,Map<String,Integer>>();
 // 12.2: cadeia de unigrama (state_size=1) pro backoff de Katz:
 // ultima palavra -> proximas, sempre aprendida junto da principal.
 private final Map<String,Map<String,Integer>>chain1=
  new HashMap<String,Map<String,Integer>>();
 /** 12.2: multiplicador das transicoes ligadas ao tema/entidade. */
 public static final double PESO_VIES_TEMA=3.0;
 private final Set<String>viesTema=new HashSet<String>();
 private final Set<String>viesRadicais=new HashSet<String>();
 private int recuos=0;

 public Markovify(int stateSize){this(stateSize,new Random());}
 public Markovify(int stateSize,long semente){this(stateSize,new Random(semente));}
 private Markovify(int stateSize,Random rnd){
  this.stateSize=Math.max(1,Math.min(3,stateSize));this.rnd=rnd;}
 public int stateSize(){return stateSize;}
 public int tamanhoCorpus(){return corpus.size();}

 public void aprender(String frase){
  List<String>w=Montador.palavras(frase==null?"":frase);
  if(w.size()<stateSize+1)return;
  corpus.add(w);
  List<String>seq=new ArrayList<String>();
  for(int i=0;i<stateSize;i++)seq.add(BEGIN);
  seq.addAll(w);seq.add(END);
  for(int i=0;i+stateSize<seq.size();i++){
   List<String>estado=new ArrayList<String>(seq.subList(i,i+stateSize));
   Map<String,Integer>prox=chain.get(estado);
   if(prox==null){prox=new HashMap<String,Integer>();chain.put(estado,prox);}
   String palavra=seq.get(i+stateSize);
   Integer n=prox.get(palavra);prox.put(palavra,n==null?1:n+1);}
  // unigrama: cada palavra (e o BEGIN) -> palavra seguinte
  List<String>seq1=new ArrayList<String>();seq1.add(BEGIN);
  seq1.addAll(w);seq1.add(END);
  for(int i=0;i+1<seq1.size();i++){
   Map<String,Integer>prox=chain1.get(seq1.get(i));
   if(prox==null){prox=new HashMap<String,Integer>();chain1.put(seq1.get(i),prox);}
   String palavra=seq1.get(i+1);
   Integer n=prox.get(palavra);prox.put(palavra,n==null?1:n+1);}}
 public int aprenderTexto(String texto){
  if(texto==null)return 0;int antes=corpus.size();
  for(String parte:texto.split("[.!?;\\n]+"))aprender(parte);
  return corpus.size()-antes;}

 /** Combina modelos (mesmo state_size) com pesos, estilo combine(). */
 public static Markovify combinar(List<Markovify>modelos,double[]pesos){
  if(modelos==null||modelos.isEmpty())return null;
  Markovify out=new Markovify(modelos.get(0).stateSize);
  for(int m=0;m<modelos.size();m++){
   Markovify modelo=modelos.get(m);
   double peso=pesos!=null&&m<pesos.length?pesos[m]:1.0;
   int vezes=Math.max(1,(int)Math.round(peso*10));
   for(List<String>frase:modelo.corpus)
    for(int i=0;i<vezes;i++)out.aprender(juntar(frase));}
  return out;}

 /** 12.2: tema quente/entidade da sessao (palavras canonicas).
  * Transicao pra palavra do vies — ou de mesmo radical — pesa 3x. */
 public void definirViesTema(Collection<String>temaEntidade){
  viesTema.clear();viesRadicais.clear();
  if(temaEntidade==null)return;
  for(String t:temaEntidade)if(t!=null)
   for(String w:Montador.palavras(t))if(w.length()>1){
    viesTema.add(w);viesRadicais.add(Radical.radical(w));}}
 public boolean temVies(String palavra){
  return palavra!=null&&(viesTema.contains(palavra)
   ||viesRadicais.contains(Radical.radical(palavra)));}
 /** Quantas vezes o backoff bigrama->unigrama salvou a frase. */
 public int recuos(){return recuos;}
 private double pesoTransicao(String palavra,int contagem){
  return contagem*(temVies(palavra)?PESO_VIES_TEMA:1.0);}
 /** Distribuicao normalizada da proxima palavra (com vies 3x),
  * ja com backoff se o estado nao tiver continuacao. */
 public Map<String,Double>distribuicaoProxima(List<String>estado){
  return distribuicaoProxima(estado,true);}
 /** podeEncerrar=false: frase curta, backoff antes de encerrar. */
 public Map<String,Double>distribuicaoProxima(List<String>estado,
   boolean podeEncerrar){
  Map<String,Integer>prox=continuacoes(estado,podeEncerrar);
  Map<String,Double>out=new LinkedHashMap<String,Double>();
  if(prox==null||prox.isEmpty())return out;
  List<String>chaves=new ArrayList<String>(prox.keySet());
  Collections.sort(chaves);double total=0;
  for(String k:chaves)total+=pesoTransicao(k,prox.get(k));
  if(total<=0)return out;
  for(String k:chaves)out.put(k,pesoTransicao(k,prox.get(k))/total);
  return out;}
 /** Continuacoes do estado; sem continuacao (ou so END e frase
  * curta), backoff de Katz pro unigrama da ultima palavra. */
 private Map<String,Integer>continuacoes(List<String>estado,
   boolean podeEncerrar){
  Map<String,Integer>prox=chain.get(estado);
  boolean semContinuacao=prox==null||prox.isEmpty();
  boolean soFim=!semContinuacao&&prox.size()==1&&prox.containsKey(END);
  if((semContinuacao||(soFim&&!podeEncerrar))&&stateSize>=2
    &&estado!=null&&!estado.isEmpty()){
   Map<String,Integer>uni=chain1.get(estado.get(estado.size()-1));
   if(uni!=null&&!uni.isEmpty()
     &&!(uni.size()==1&&uni.containsKey(END)&&!podeEncerrar)){
    recuos++;
    if(soFim&&!podeEncerrar&&uni.containsKey(END)&&uni.size()>1){
     // frase curta nao encerra: unigrama sem o END
     Map<String,Integer>semFim=new HashMap<String,Integer>(uni);
     semFim.remove(END);return semFim;}
    return uni;}}
  return prox;}
 private String proxima(List<String>estado){return proxima(estado,true);}
 private String proxima(List<String>estado,boolean podeEncerrar){
  Map<String,Integer>prox=continuacoes(estado,podeEncerrar);
  if(prox==null||prox.isEmpty())return END;
  List<String>chaves=new ArrayList<String>(prox.keySet());
  Collections.sort(chaves); // sorteio deterministico com seed
  double total=0;for(String k:chaves)total+=pesoTransicao(k,prox.get(k));
  double sorteio=rnd.nextDouble()*total;
  for(String k:chaves){
   sorteio-=pesoTransicao(k,prox.get(k));if(sorteio<0)return k;}
  return chaves.get(chaves.size()-1);}

 /** Maior trecho comum (palavras seguidas) com alguma frase do corpus. */
 public int maiorOverlap(List<String>w){
  int maior=0;
  for(List<String>frase:corpus){
   // LCS de subsequência contígua, corpus local é pequeno o bastante
   int[]prev=new int[frase.size()+1];
   for(int i=1;i<=w.size();i++){
    int[]cur=new int[frase.size()+1];
    for(int j=1;j<=frase.size();j++){
     if(w.get(i-1).equals(frase.get(j-1))){
      cur[j]=prev[j-1]+1;if(cur[j]>maior)maior=cur[j];}}
    prev=cur;}}
  return maior;}
 /** test_output do Markovify: overlap dentro do limite? */
 public boolean aceita(List<String>w,double maxOverlapRatio,int maxOverlapTotal){
  if(w.isEmpty())return false;
  int overlap=maiorOverlap(w);
  int limite=Math.min(maxOverlapTotal,
   (int)Math.floor(maxOverlapRatio*w.size()));
  return overlap<=Math.max(stateSize,limite);}

 public String makeSentence(){return makeSentence(10,0.7,15,4,18,null);}
 public String makeSentence(int tries,double maxOverlapRatio,
     int maxOverlapTotal,int minWords,int maxWords){
  return makeSentence(tries,maxOverlapRatio,maxOverlapTotal,minWords,maxWords,null);}
 /** Frase começando com a palavra dada (strict: só se ela abre frase). */
 public String makeSentenceWithStart(String inicio,int tries){
  List<String>w=Montador.palavras(inicio==null?"":inicio);
  if(w.isEmpty())return null;
  return makeSentence(tries,0.7,15,4,18,w.get(0));}
 public String makeShortSentence(int maxChars){
  for(int i=0;i<20;i++){
   String s=makeSentence(10,0.7,15,3,12,null);
   if(s!=null&&s.length()<=maxChars)return s;}
  return null;}

 private String makeSentence(int tries,double maxOverlapRatio,
     int maxOverlapTotal,int minWords,int maxWords,String inicio){
  if(corpus.size()<3)return null;
  for(int t=0;t<Math.max(1,tries);t++){
   List<String>estado=new ArrayList<String>();
   for(int i=0;i<stateSize;i++)estado.add(BEGIN);
   List<String>w=new ArrayList<String>();
   if(inicio!=null){
    // semeia num estado real que termina na palavra dada
    // ("a musica" -> continua daí), frase montada a partir dela
    List<List<String>>candidatos=new ArrayList<List<String>>();
    for(List<String>e:chain.keySet())
     if(e.get(e.size()-1).equals(inicio))candidatos.add(e);
    if(candidatos.isEmpty())return null;
    estado=new ArrayList<String>(
     candidatos.get(rnd.nextInt(candidatos.size())));
    for(String x:estado)if(!BEGIN.equals(x))w.add(x);}
   while(w.size()<maxWords){
    String prox=proxima(estado,w.size()>=minWords);
    if(END.equals(prox))break;
    w.add(prox);estado.remove(0);estado.add(prox);}
   if(w.size()<minWords)continue;
   if(inicio!=null&&!w.contains(inicio))continue;
   if(!aceita(w,maxOverlapRatio,maxOverlapTotal))continue;
   String frase=juntar(w);
   return Character.toUpperCase(frase.charAt(0))+frase.substring(1)+".";}
  return null;}
 private static String juntar(List<String>w){
  StringBuilder sb=new StringBuilder();
  for(String x:w){if(sb.length()>0)sb.append(' ');sb.append(x);}
  return sb.toString();}}
