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
 public String gerar(String semente,int maxPalavras){
  List<String>w=Normalizador.tokens(semente);if(w.isEmpty())return null;
  List<String>out=new ArrayList<String>(w);
  while(out.size()<maxPalavras){
   String prox=null;
   if(out.size()>=2){List<String>c=tri.get(out.get(out.size()-2)+" "+out.get(out.size()-1));
    if(c!=null&&!c.isEmpty())prox=c.get(rnd.nextInt(c.size()));}
   if(prox==null){List<String>c=bi.get(out.get(out.size()-1));
    if(c==null||c.isEmpty())break;prox=c.get(rnd.nextInt(c.size()));}
   out.add(prox);}
  StringBuilder sb=new StringBuilder();
  for(String x:out){if(sb.length()>0)sb.append(' ');sb.append(x);}
  return sb.toString();}}
