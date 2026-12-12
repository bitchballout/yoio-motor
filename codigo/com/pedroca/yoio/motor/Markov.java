package com.pedroca.yoio.motor;
import java.util.*;
/** Markov trigram→bigram: monta frase própria a partir do que aprendeu. */
public final class Markov{
 private final Map<String,List<String>>tri=new HashMap<String,List<String>>();
 private final Map<String,List<String>>bi=new HashMap<String,List<String>>();
 private final Random rnd=new Random();
 public void aprender(String frase){List<String>w=Normalizador.tokens(frase);
  for(int i=0;i+2<w.size();i++){String k=w.get(i)+" "+w.get(i+1);
   if(!tri.containsKey(k))tri.put(k,new ArrayList<String>());tri.get(k).add(w.get(i+2));}
  for(int i=0;i+1<w.size();i++){String k=w.get(i);
   if(!bi.containsKey(k))bi.put(k,new ArrayList<String>());bi.get(k).add(w.get(i+1));}}
 /** Proxima palavra mais provavel com backoff trigram->bigram->null. */
 public String provavel(String anterior,String atual){
  List<String>c=tri.get(anterior+" "+atual);
  if(c==null||c.isEmpty())c=bi.get(atual);
  if(c==null||c.isEmpty())return null;
  Map<String,Integer>conta=new HashMap<String,Integer>();
  for(String w:c){Integer n=conta.get(w);conta.put(w,n==null?1:n+1);}
  String melhor=null;int maior=0;
  for(Map.Entry<String,Integer>e:conta.entrySet())
   if(e.getValue()>maior){maior=e.getValue();melhor=e.getKey();}
  return melhor;}
 public String gerar(String semente,int maxPalavras){
  List<String>w=Normalizador.tokens(semente);if(w.isEmpty())return null;
  List<String>out=new ArrayList<String>(w);
  while(out.size()<maxPalavras){
   String prox=null;
   if(out.size()>=2){List<String>c=tri.get(out.get(out.size()-2)+" "+out.get(out.size()-1));
    if(c!=null&&!c.isEmpty())prox=c.get(rnd.nextInt(c.size()));}
   if(prox==null){List<String>c=bi.get(out.get(out.size()-1));
    if(c==null||c.isEmpty())break;prox=c.get(rnd.nextInt(c.size()));}
   if(out.size()>=2&&prox.equals(out.get(out.size()-1))&&prox.equals(out.get(out.size()-2)))break;
   out.add(prox);}
  StringBuilder sb=new StringBuilder();
  for(String x:out){if(sb.length()>0)sb.append(' ');sb.append(x);}
  return sb.toString();}}
