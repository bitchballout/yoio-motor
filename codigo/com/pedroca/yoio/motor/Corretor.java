package com.pedroca.yoio.motor;
import java.util.*;
/** Correção de digitação por distância de edição contra o vocabulário. */
public final class Corretor{
 public static int distancia(String a,String b){
  int[][]d=new int[a.length()+1][b.length()+1];
  for(int i=0;i<=a.length();i++)d[i][0]=i;
  for(int j=0;j<=b.length();j++)d[0][j]=j;
  for(int i=1;i<=a.length();i++)for(int j=1;j<=b.length();j++){
   int custo=a.charAt(i-1)==b.charAt(j-1)?0:1;
   d[i][j]=Math.min(Math.min(d[i-1][j]+1,d[i][j-1]+1),d[i-1][j-1]+custo);}
  return d[a.length()][b.length()];}
 public static String corrigir(String palavra,Collection<String>vocabulario){
  String p=Normalizador.canonico(palavra);
  if(vocabulario.contains(p))return p;
  String melhor=null;int melhorD=p.length()<=4?1:2;
  for(String v:vocabulario){int d=distancia(p,v);
   if(d<melhorD||(d==melhorD&&melhor==null)){melhorD=d;melhor=v;}}
  return melhor==null?p:melhor;}
 private Corretor(){}}
