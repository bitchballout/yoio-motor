package com.pedroca.yoio.motor;
import java.util.*;
/** TF-IDF + cosseno: acha a frase guardada mais parecida com a pergunta. */
public final class Tfidf{
 private final List<String>docs=new ArrayList<String>();
 private final List<Map<String,Integer>>tfs=new ArrayList<Map<String,Integer>>();
 private final Map<String,Integer>df=new HashMap<String,Integer>();
 public void adicionar(String doc){docs.add(doc);Map<String,Integer>tf=new HashMap<String,Integer>();
  for(String w:Normalizador.tokens(doc)){Integer n=tf.get(w);tf.put(w,n==null?1:n+1);}
  tfs.add(tf);for(String w:tf.keySet()){Integer n=df.get(w);df.put(w,n==null?1:n+1);}}
 private double idf(String w){Integer n=df.get(w);return Math.log(1.0+(double)docs.size()/(1+(n==null?0:n)));}
 public String maisParecido(String consulta,double limiar){
  Map<String,Integer>q=new HashMap<String,Integer>();
  for(String w:Normalizador.tokens(consulta)){Integer n=q.get(w);q.put(w,n==null?1:n+1);}
  String melhor=null;double melhorNota=limiar;
  for(int i=0;i<docs.size();i++){double dot=0,nq=0,nd=0;
   for(Map.Entry<String,Integer>e:q.entrySet()){double a=e.getValue()*idf(e.getKey());nq+=a*a;
    Integer d=tfs.get(i).get(e.getKey());if(d!=null)dot+=a*d*idf(e.getKey());}
   for(Map.Entry<String,Integer>e:tfs.get(i).entrySet()){double b=e.getValue()*idf(e.getKey());nd+=b*b;}
   double nota=(nq==0||nd==0)?0:dot/Math.sqrt(nq*nd);
   if(nota>melhorNota){melhorNota=nota;melhor=docs.get(i);}}
  return melhor;}}
