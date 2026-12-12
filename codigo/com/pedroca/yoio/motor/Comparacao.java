package com.pedroca.yoio.motor;
import java.util.*;
/**
 * Comparacao X ou Y sem criterio inventado.
 * So escolhe se a memoria/contexto derem peso real pra um lado;
 * sem isso, devolve os dois lados e pergunta o criterio, em vez
 * de fingir que um "ganha em costume" do nada.
 */
public final class Comparacao{
 public static String[] extrair(String frase){
  String t=Normalizador.canonico(frase);
  int i=t.indexOf(" ou ");
  if(i<0)return null;
  String a=t.substring(0,i).replaceAll("^(voce prefere|prefere|escolhe|qual) ","").trim();
  String b=t.substring(i+4).replaceAll("\\?$","").trim();
  if(a.length()==0||b.length()==0)return null;
  return new String[]{a,b};}
 public static String comparar(String a,String b){
  return comparar(a,b,Collections.<String>emptyList(),null);}
 public static String comparar(String a,String b,List<String>gostos,ContextoLongo contexto){
  double pa=peso(a,gostos,contexto),pb=peso(b,gostos,contexto);
  if(pa==pb)return a+" ou "+b+"? me diz o criterio que eu escolho contigo.";
  String vencedor=pa>pb?a:b;
  return "eu fico com "+vencedor+": e o que mais aparece no que voce gosta e conversa.";}
 private static double peso(String lado,List<String>gostos,ContextoLongo contexto){
  double p=0;
  if(gostos!=null)for(String g:gostos)
   if(Normalizador.canonico(g).contains(Normalizador.canonico(lado)))p+=2;
  if(contexto!=null)for(String w:Normalizador.tokens(lado))p+=contexto.peso(w);
  return p;}
 private Comparacao(){}}
