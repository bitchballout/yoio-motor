package com.pedroca.yoio.motor;
import java.util.*;
/**
 * YIO-3 etapa 3 (Escrita): Markov bidirecional. Aprende as
 * transicoes pra frente E pra tras do corpus; dado um ancora
 * (o tema da ideia), cresce a frase pros dois lados a partir
 * dele, em vez de so continuar do comeco.
 *
 * 13.16 fortalecido (solucao 1): contagem ponderada das
 * transicoes (palavra que andou junto muitas vezes pesa mais),
 * vies pra segunda ancora do assunto (tema+ancora nascem
 * juntos na frase), palavra funcional/comum ganha empurraozinho
 * pra frase nao virar salada de palavra rara, e repeticao de
 * palavra de conteudo e barrada dos dois lados.
 */
public final class MarkovBidirecional{
 private final Map<String,Map<String,Integer>>frente=
  new HashMap<String,Map<String,Integer>>();
 private final Map<String,Map<String,Integer>>tras=
  new HashMap<String,Map<String,Integer>>();
 private final Random random=new Random();
 private static final Set<String>FUNCIONAIS=new HashSet<String>(
  Arrays.asList("a","o","as","os","um","uma","de","do","da",
   "em","no","na","com","sem","pra","para","por","e","mas",
   "que","porque","quando","se","eu","voce","tu","ele","ela",
   "me","te","muito","mais","bem","hoje","ontem","amanha",
   "sempre","depois","antes","tambem","ja","ainda","so"));
 public void aprender(String frase){
  if(frase==null)return;
  List<String>w=Normalizador.tokens(frase);
  for(int i=0;i+1<w.size();i++){
   add(frente,w.get(i),w.get(i+1));
   add(tras,w.get(i+1),w.get(i));}}
 public void aprenderTexto(String texto){
  if(texto==null)return;
  for(String f:texto.split("[.!?\\n]"))aprender(f);}
 private void add(Map<String,Map<String,Integer>>m,String a,String b){
  Map<String,Integer>l=m.get(a);
  if(l==null){l=new HashMap<String,Integer>();m.put(a,l);}
  Integer n=l.get(b);
  l.put(b,n==null?1:Math.min(60,n+1));}
 /** Escolha ponderada: frequencia + vies de ancora/funcional. */
 private String escolher(Map<String,Integer>opcoes,
   Set<String>vies,Set<String>usadas){
  if(opcoes==null||opcoes.isEmpty())return null;
  double total=0;
  List<String>chaves=new ArrayList<String>();
  List<Double>pesos=new ArrayList<Double>();
  for(Map.Entry<String,Integer>e:opcoes.entrySet()){
   String w=e.getKey();
   if(usadas.contains(w)&&!FUNCIONAIS.contains(w))continue;
   double p=1.0+Math.log(1+e.getValue());
   if(vies!=null&&vies.contains(w))p*=6.0;      // ancora do assunto
   if(FUNCIONAIS.contains(w))p*=1.6;            // costura da frase
   if(w.length()>11)p*=0.55;                    // palavra rara nao domina
   chaves.add(w);pesos.add(p);total+=p;}
  if(chaves.isEmpty())return null;
  double x=random.nextDouble()*total;
  for(int i=0;i<chaves.size();i++){
   x-=pesos.get(i);if(x<=0)return chaves.get(i);}
  return chaves.get(chaves.size()-1);}
 /** Cresce ao redor do ancora: ate maxCadaLado palavras por lado. */
 public String gerarAoRedor(String ancora,int maxCadaLado){
  return gerarAoRedor(ancora,null,maxCadaLado);}
 /** 13.16: tema + segunda ancora do assunto com vies forte,
  * pra frase nascer presa nos dois lados da conversa. */
 public String gerarAoRedor(String ancora,String segunda,
   int maxCadaLado){
  if(ancora==null)return null;
  String a=Normalizador.canonico(ancora).split(" ")[0];
  if(!frente.containsKey(a)&&!tras.containsKey(a))return null;
  Set<String>vies=new HashSet<String>();
  vies.add(a);
  String seg=null;
  if(segunda!=null&&segunda.trim().length()>0){
   seg=Normalizador.canonico(segunda).split(" ")[0];
   vies.add(seg);}
  LinkedList<String>frase=new LinkedList<String>();
  frase.add(a);
  Set<String>usadas=new HashSet<String>();usadas.add(a);
  String atual=a;
  for(int i=0;i<maxCadaLado;i++){
   String prox=escolher(frente.get(atual),vies,usadas);
   if(prox==null)break;
   frase.addLast(prox);usadas.add(prox);atual=prox;
   if(seg!=null&&frase.contains(seg)&&i>=2)break;}
  atual=a;
  for(int i=0;i<maxCadaLado;i++){
   String ant=escolher(tras.get(atual),vies,usadas);
   if(ant==null)break;
   frase.addFirst(ant);usadas.add(ant);atual=ant;
   if(seg!=null&&frase.contains(seg)&&i>=2)break;}
  if(frase.size()<4)return null;
  return String.join(" ",frase);}
 public int tamanho(){return frente.size();}
 /** Transicoes distintas aprendidas (prova do treino). */
 public int transicoes(){
  int n=0;for(Map<String,Integer>m:frente.values())n+=m.size();
  return n;}}
