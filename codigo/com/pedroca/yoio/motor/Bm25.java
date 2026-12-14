package com.pedroca.yoio.motor;
import java.util.*;
/**
 * BM25 (Okapi) de verdade, sem IA: a formula classica de busca que
 * ainda ranqueia resultado em buscador. TF-IDF cru premia documento
 * longo e repeticao; BM25 satura a frequencia (k1: a decima mencao
 * vale pouco mais que a primeira) e normaliza pelo tamanho do
 * documento (b: trecho curto e direto ganha de pagina enorme que
 * so repete a palavra). IDF na forma de Robertson/Sparck Jones.
 *
 * 11.4: termos sao palavra + radical (stemming) + bigrama de
 * radicais, igual ao TF-IDF — "cantoras cantando" casa com a
 * consulta "cantora cantou" e "sophie charlotte" pesa como par.
 * Documento repetido nao entra 2x (nao distorce o df) e indice
 * invertido so pontua quem compartilha termo com a consulta.
 * Usado pra escolher trecho de pesquisa (Fontes) e pra achar a
 * frase guardada mais relevante na memoria do Motor.
 */
public final class Bm25{
 public static final double K1=1.2, B=0.75;
 private final List<String>docs=new ArrayList<String>();
 private final List<Map<String,Integer>>tfs=
  new ArrayList<Map<String,Integer>>();
 private final List<Integer>tamanhos=new ArrayList<Integer>();
 private final Map<String,Integer>df=new HashMap<String,Integer>();
 private final Map<String,List<Integer>>postings=
  new HashMap<String,List<Integer>>();
 private final Set<String>vistos=new HashSet<String>();
 private double tamanhoMedio=0;

 public void adicionar(String texto){
  if(texto==null)return;
  String chave=Normalizador.canonico(texto).trim();
  if(chave.length()==0||!vistos.add(chave))return;
  Map<String,Integer>tf=Tfidf.termos(texto);
  int n=Normalizador.tokens(texto).size();
  if(n==0||tf.isEmpty())return;
  int idx=docs.size();
  docs.add(texto);tfs.add(tf);tamanhos.add(n);
  for(String termo:tf.keySet()){
   Integer c=df.get(termo);df.put(termo,c==null?1:c+1);
   List<Integer>p=postings.get(termo);
   if(p==null){p=new ArrayList<Integer>();postings.put(termo,p);}
   p.add(idx);}
  long soma=0;for(int t:tamanhos)soma+=t;
  tamanhoMedio=(double)soma/tamanhos.size();}

 public int tamanho(){return docs.size();}

 /** IDF Robertson: log(1 + (N - df + 0.5)/(df + 0.5)). */
 private double idf(String termo){
  Integer n=df.get(termo);int d=n==null?0:n;
  return Math.log(1.0+(docs.size()-d+0.5)/(d+0.5));}

 /** Nota BM25 do documento i pra consulta. */
 public double nota(String consulta,int i){
  if(i<0||i>=docs.size()||consulta==null)return 0;
  double soma=0;
  double norm=1.0-B+B*(tamanhoMedio==0?1.0
   :tamanhos.get(i)/tamanhoMedio);
  for(String termo:Tfidf.termos(consulta).keySet()){
   Integer f=tfs.get(i).get(termo);if(f==null)continue;
   soma+=idf(termo)*(f*(K1+1.0))/(f+K1*norm);}
  return soma;}

 /** Relevancia 0..1: nota dividida pelo teto teorico da consulta
  * (todos os termos saturados), pra limiar fazer sentido. */
 public double relevancia(String consulta,int i){
  if(consulta==null)return 0;
  double teto=0;
  // termo que nao existe no corpus nao entra no teto: senao flexao
  // nova da consulta ("cantou") punia o documento que casa por radical
  for(String termo:Tfidf.termos(consulta).keySet())
   if(df.containsKey(termo))teto+=idf(termo)*(K1+1.0);
  return teto==0?0:Math.min(1.0,nota(consulta,i)/teto);}

 /** Indices ordenados do mais relevante pro menos (so nota > 0). */
 public List<Integer> ranquear(String consulta){
  final Map<Integer,Double>notas=new HashMap<Integer,Double>();
  Set<Integer>candidatos=new HashSet<Integer>();
  if(consulta!=null)for(String termo:Tfidf.termos(consulta).keySet()){
   List<Integer>p=postings.get(termo);
   if(p!=null)candidatos.addAll(p);}
  List<Integer>idx=new ArrayList<Integer>();
  for(int i:candidatos){
   double nota=nota(consulta,i);
   if(nota>0){notas.put(i,nota);idx.add(i);}}
  Collections.sort(idx,new Comparator<Integer>(){
   public int compare(Integer a,Integer b){
    return Double.compare(notas.get(b),notas.get(a));}});
  return idx;}

 /** Top-k documentos por BM25, melhor primeiro. */
 public List<String> ranking(String consulta,int k){
  List<String>out=new ArrayList<String>();
  for(int i:ranquear(consulta)){
   if(out.size()>=k)break;out.add(docs.get(i));}
  return out;}

 /** Documento mais relevante se passar do limiar 0..1, senao null. */
 public String maisRelevante(String consulta,double limiar){
  List<Integer>ordem=ranquear(consulta);
  if(ordem.isEmpty())return null;
  int melhor=ordem.get(0);
  return relevancia(consulta,melhor)>=limiar?docs.get(melhor):null;}}
