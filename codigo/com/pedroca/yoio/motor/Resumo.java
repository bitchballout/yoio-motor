package com.pedroca.yoio.motor;
import java.util.*;
/** Resumo extrativo: pontua frase por palavra rara e corta repetição (MMR). */
public final class Resumo{
 public static String resumir(String texto,int maxFrases){
  if(texto==null)return "";
  String[]frases=texto.split("(?<=[.!?])\\s+");
  Map<String,Integer>freq=new HashMap<String,Integer>();
  for(String w:Normalizador.tokens(texto)){Integer n=freq.get(w);freq.put(w,n==null?1:n+1);}
  List<String>escolhidas=new ArrayList<String>();Set<String>usadas=new HashSet<String>();
  for(int k=0;k<maxFrases;k++){String melhor=null;double melhorNota=0;
   for(String f:frases){String limpa=f.trim();
    if(limpa.length()<25||usadas.contains(limpa))continue;
    double nota=0;int n=0;
    for(String w:Normalizador.tokens(limpa)){Integer c=freq.get(w);if(c!=null&&c<=3){nota+=1.0/c;n++;}}
    if(n>0)nota/=Math.sqrt(n);
    if(nota>melhorNota){melhorNota=nota;melhor=limpa;}}
   if(melhor==null)break;escolhidas.add(melhor);usadas.add(melhor);}
  StringBuilder sb=new StringBuilder();
  for(String f:escolhidas){if(sb.length()>0)sb.append(' ');sb.append(f);}
  return sb.toString();}
 private Resumo(){}}
