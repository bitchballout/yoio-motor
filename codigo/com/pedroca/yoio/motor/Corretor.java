package com.pedroca.yoio.motor;
import java.util.*;
/**
 * Correcao de digitacao YIO-2: Damerau-Levenshtein (troca de letras
 * vizinhas custa 1, que e o erro mais comum digitando rapido),
 * limiar por tamanho da palavra e empate = nao corrige.
 * Corrigir errado e pior que nao corrigir: palavra curta ou empate
 * entre candidatos fica como a pessoa escreveu.
 */
public final class Corretor{
 public static int distancia(String a,String b){
  int n=a.length(),m=b.length();
  int[][]d=new int[n+1][m+1];
  for(int i=0;i<=n;i++)d[i][0]=i;
  for(int j=0;j<=m;j++)d[0][j]=j;
  for(int i=1;i<=n;i++)for(int j=1;j<=m;j++){
   int custo=a.charAt(i-1)==b.charAt(j-1)?0:1;
   d[i][j]=Math.min(Math.min(d[i-1][j]+1,d[i][j-1]+1),d[i-1][j-1]+custo);
   if(i>1&&j>1&&a.charAt(i-1)==b.charAt(j-2)&&a.charAt(i-2)==b.charAt(j-1))
    d[i][j]=Math.min(d[i][j],d[i-2][j-2]+1);}
  return d[n][m];}
 static int limiar(int tamanho){
  if(tamanho<4)return 0;
  if(tamanho<=6)return 1;
  return 2;}
 public static String corrigir(String palavra,Collection<String>vocabulario){
  String p=Normalizador.canonico(palavra);
  if(p.length()==0||vocabulario.contains(p))return p;
  int max=limiar(p.length());
  if(max==0)return p;
  String melhor=null;int melhorD=Integer.MAX_VALUE;boolean empate=false;
  for(String v:vocabulario){
   if(Math.abs(v.length()-p.length())>max)continue;
   int d=distancia(p,v);
   if(d<melhorD){melhorD=d;melhor=v;empate=false;}
   else if(d==melhorD&&!v.equals(melhor))empate=true;}
  if(melhor==null||melhorD>max||empate)return p;
  return melhor;}
 private Corretor(){}}

