package com.pedroca.yoio.motor;
import java.util.*;
/** Markov trigram→bigram: monta frase própria a partir do que aprendeu.
 *  Contagens guardadas prontas: provavel/gerar nao recontam a lista. */
public final class Markov{
 private final Map<String,Map<String,Integer>>tri=new HashMap<String,Map<String,Integer>>();
 private final Map<String,Map<String,Integer>>bi=new HashMap<String,Map<String,Integer>>();
 private final Map<String,Integer>triTotal=new HashMap<String,Integer>();
 private final Map<String,Integer>biTotal=new HashMap<String,Integer>();
 private final Random rnd=new Random();
 private static void contar(Map<String,Map<String,Integer>>m,
   Map<String,Integer>tot,String k,String v){
  Map<String,Integer>c=m.get(k);
  if(c==null){c=new HashMap<String,Integer>();m.put(k,c);}
  Integer n=c.get(v);c.put(v,n==null?1:n+1);
  Integer t=tot.get(k);tot.put(k,t==null?1:t+1);}
 public void aprender(String frase){List<String>w=Normalizador.tokens(frase);
  for(int i=0;i+2<w.size();i++)contar(tri,triTotal,w.get(i)+" "+w.get(i+1),w.get(i+2));
  for(int i=0;i+1<w.size();i++)contar(bi,biTotal,w.get(i),w.get(i+1));}
 /** Proxima palavra mais provavel com backoff trigram->bigram->null. */
 public String provavel(String anterior,String atual){
  Map<String,Integer>c=tri.get(anterior+" "+atual);
  if(c==null||c.isEmpty())c=bi.get(atual);
  if(c==null||c.isEmpty())return null;
  String melhor=null;int maior=0;
  for(Map.Entry<String,Integer>e:c.entrySet())
   if(e.getValue()>maior){maior=e.getValue();melhor=e.getKey();}
  return melhor;}
 private String sortear(Map<String,Integer>c,int total){
  if(c==null||c.isEmpty()||total<=0)return null;
  int r=rnd.nextInt(total);
  for(Map.Entry<String,Integer>e:c.entrySet()){
   r-=e.getValue();if(r<0)return e.getKey();}
  return null;}
 public String gerar(String semente,int maxPalavras){
  List<String>w=Normalizador.tokens(semente);if(w.isEmpty())return null;
  List<String>out=new ArrayList<String>(w);
  while(out.size()<maxPalavras){
   String prox=null;
   if(out.size()>=2){String k=out.get(out.size()-2)+" "+out.get(out.size()-1);
    Integer t=triTotal.get(k);prox=sortear(tri.get(k),t==null?0:t);}
   if(prox==null){String k=out.get(out.size()-1);
    Integer t=biTotal.get(k);prox=sortear(bi.get(k),t==null?0:t);
    if(prox==null)break;}
   if(out.size()>=2&&prox.equals(out.get(out.size()-1))&&prox.equals(out.get(out.size()-2)))break;
   out.add(prox);}
  StringBuilder sb=new StringBuilder();
  for(String x:out){if(sb.length()>0)sb.append(' ');sb.append(x);}
  return sb.toString();}}
