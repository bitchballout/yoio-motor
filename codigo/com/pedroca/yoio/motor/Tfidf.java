package com.pedroca.yoio.motor;
import java.util.*;
/**
 * TF-IDF + cosseno de verdade, sem IA: acha a frase guardada mais
 * parecida com a consulta. Termos indexados = palavra + radical
 * (stemming, "cantoras" casa com "cantando") + bigrama de radicais
 * (n-gram: "sophie charlotte" pesa mais que "sophie" solto).
 * TF sublinear (1+ln tf, repetir palavra não infla a nota), IDF
 * suavizado ln((N+1)/(df+1))+1 e índice invertido (só compara com
 * documento que compartilha termo). Frase repetida não entra 2x,
 * pra não distorcer o df.
 */
public final class Tfidf{
 private final List<String>docs=new ArrayList<String>();
 private final List<Map<String,Integer>>tfs=new ArrayList<Map<String,Integer>>();
 private final Map<String,Integer>df=new HashMap<String,Integer>();
 private final Map<String,List<Integer>>postings=new HashMap<String,List<Integer>>();
 private final Set<String>vistos=new HashSet<String>();
 /** Termos de um texto: unigrama, radical e bigrama de radicais. */
 static Map<String,Integer> termos(String texto){
  List<String> toks=Normalizador.tokens(texto);
  Map<String,Integer> tf=new HashMap<String,Integer>();
  String radAnterior=null;
  for(String w:toks){
   somar(tf,w);
   String rad=Radical.radical(w);
   somar(tf,"r:"+rad);
   if(radAnterior!=null)somar(tf,"b:"+radAnterior+"_"+rad);
   radAnterior=rad;}
  return tf;}
 private static void somar(Map<String,Integer>tf,String termo){
  Integer n=tf.get(termo);tf.put(termo,n==null?1:n+1);}
 public void adicionar(String doc){
  if(doc==null)return;
  String chave=Normalizador.canonico(doc).trim();
  if(chave.length()==0||!vistos.add(chave))return;
  int idx=docs.size();docs.add(doc);
  Map<String,Integer>tf=termos(doc);tfs.add(tf);
  for(String termo:tf.keySet()){
   Integer n=df.get(termo);df.put(termo,n==null?1:n+1);
   List<Integer>p=postings.get(termo);
   if(p==null){p=new ArrayList<Integer>();postings.put(termo,p);}
   p.add(idx);}}
 public int tamanho(){return docs.size();}
 private double idf(String termo){
  Integer n=df.get(termo);
  return Math.log((docs.size()+1.0)/((n==null?0:n)+1.0))+1.0;}
 private static double tfSublinear(int tf){return 1.0+Math.log(tf);}
 /** Nota cosseno 0..1 de cada documento candidato, melhor primeiro. */
 public List<Double> notas(String consulta){
  Map<String,Integer>q=termos(consulta);
  Map<String,Double>qw=new HashMap<String,Double>();
  double nq=0;
  for(Map.Entry<String,Integer>e:q.entrySet()){
   double a=tfSublinear(e.getValue())*idf(e.getKey());
   qw.put(e.getKey(),a);nq+=a*a;}
  Set<Integer>candidatos=new HashSet<Integer>();
  for(String termo:q.keySet()){
   List<Integer>p=postings.get(termo);
   if(p!=null)candidatos.addAll(p);}
  Map<Integer,Double>notaPorDoc=new HashMap<Integer,Double>();
  for(int i:candidatos){
   double dot=0,nd=0;
   for(Map.Entry<String,Integer>e:tfs.get(i).entrySet()){
    double b=tfSublinear(e.getValue())*idf(e.getKey());nd+=b*b;
    Double a=qw.get(e.getKey());if(a!=null)dot+=a*b;}
   notaPorDoc.put(i,(nq==0||nd==0)?0:dot/Math.sqrt(nq*nd));}
  List<Double>out=new ArrayList<Double>();
  for(int i=0;i<docs.size();i++){
   Double n=notaPorDoc.get(i);out.add(n==null?0.0:n);}
  return out;}
 /** Top-k documentos por nota TF-IDF, melhor primeiro. */
 public List<String> ranking(String consulta,int k){
  final List<Double>notas=notas(consulta);
  List<Integer>idx=new ArrayList<Integer>();
  for(int i=0;i<docs.size();i++)if(notas.get(i)>0)idx.add(i);
  Collections.sort(idx,new Comparator<Integer>(){
   public int compare(Integer a,Integer b){
    return Double.compare(notas.get(b),notas.get(a));}});
  List<String>out=new ArrayList<String>();
  for(int i=0;i<idx.size()&&i<k;i++)out.add(docs.get(idx.get(i)));
  return out;}
 public String maisParecido(String consulta,double limiar){
  List<Double>notas=notas(consulta);
  String melhor=null;double melhorNota=limiar;
  for(int i=0;i<docs.size();i++)
   if(notas.get(i)>melhorNota){melhorNota=notas.get(i);melhor=docs.get(i);}
  return melhor;}}
