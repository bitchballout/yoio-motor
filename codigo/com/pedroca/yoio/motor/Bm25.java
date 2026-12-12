package com.pedroca.yoio.motor;
import java.util.*;
/**
 * YIO-2: BM25 (Okapi) pra ranquear trechos/perguntas guardadas.
 * TF-IDF cru premia documento longo e repeticao; BM25 satura a
 * frequencia (k1) e normaliza pelo tamanho (b), entao trecho curto
 * e direto ganha de pagina enorme que so repete a palavra.
 * Sem IA: formula classica de recuperacao de informacao.
 */
public final class Bm25{
 public static final double K1=1.2, B=0.75;
 private final List<Map<String,Integer>> docs=new ArrayList<Map<String,Integer>>();
 private final List<Integer> tamanhos=new ArrayList<Integer>();
 private final Map<String,Integer> df=new HashMap<String,Integer>();
 private double tamanhoMedio=0;

 public void adicionar(String texto){
  Map<String,Integer> tf=new HashMap<String,Integer>();
  int n=0;
  for(String w:Normalizador.tokens(texto)){
   Integer c=tf.get(w);tf.put(w,c==null?1:c+1);n++;}
  if(n==0)return;
  docs.add(tf);tamanhos.add(n);
  for(String w:tf.keySet()){Integer c=df.get(w);df.put(w,c==null?1:c+1);}
  long soma=0;for(int t:tamanhos)soma+=t;
  tamanhoMedio=(double)soma/tamanhos.size();}

 public int tamanho(){return docs.size();}

 private double idf(String w){
  Integer n=df.get(w);int d=n==null?0:n;
  return Math.log(1.0+(docs.size()-d+0.5)/(d+0.5));}

 /** Nota BM25 do documento i pra consulta. */
 public double nota(String consulta,int i){
  if(i<0||i>=docs.size()||consulta==null)return 0;
  double soma=0;
  for(String w:new HashSet<String>(Normalizador.tokens(consulta))){
   Integer f=docs.get(i).get(w);if(f==null)continue;
   double norm=1.0-B+B*(tamanhoMedio==0?1.0:tamanhos.get(i)/tamanhoMedio);
   soma+=idf(w)*(f*(K1+1.0))/(f+K1*norm);}
  return soma;}

 /** Indices ordenados do mais relevante pro menos (so nota > 0). */
 public List<Integer> ranquear(String consulta){
  final double[] notas=new double[docs.size()];
  List<Integer> idx=new ArrayList<Integer>();
  for(int i=0;i<docs.size();i++){notas[i]=nota(consulta,i);if(notas[i]>0)idx.add(i);}
  Collections.sort(idx,new Comparator<Integer>(){
   public int compare(Integer a,Integer b){return Double.compare(notas[b],notas[a]);}});
  return idx;}
}
