package com.pedroca.yoio.motor;
import java.util.*;
/**
 * Correção de digitação YIO-2, sem IA:
 * - Damerau-Levenshtein: quantas trocas/inserções/remoções (troca de
 *   letras vizinhas custa 1, o erro mais comum digitando rápido no
 *   celular: "jgoa" -> "joga", "kawaiiznho" -> "kawaiizinho").
 * - Jaro-Winkler (11.5): semelhança 0..1 que pesa o começo igual da
 *   palavra, porque quem digita erra mais o fim que o início. Serve
 *   pra desempatar candidatas na mesma distância.
 * Limiar por tamanho e margem de segurança: corrigir errado é pior
 * que não corrigir, então empate de verdade fica como a pessoa
 * escreveu (palavra nova de verdade não vira outra palavra).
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

 /** Jaro-Winkler: 1 = igual, 0 = nada a ver. Prefixo igual pesa. */
 public static double jaroWinkler(String a,String b){
  if(a==null||b==null)return 0;
  if(a.equals(b))return 1;
  int n=a.length(),m=b.length();
  if(n==0||m==0)return 0;
  int janela=Math.max(n,m)/2-1;
  if(janela<0)janela=0;
  boolean[]casaA=new boolean[n],casaB=new boolean[m];
  int casamentos=0;
  for(int i=0;i<n;i++){
   int de=Math.max(0,i-janela),ate=Math.min(m,i+janela+1);
   for(int j=de;j<ate;j++)
    if(!casaB[j]&&a.charAt(i)==b.charAt(j)){
     casaA[i]=true;casaB[j]=true;casamentos++;break;}}
  if(casamentos==0)return 0;
  int transposicoes=0,k=0;
  for(int i=0;i<n;i++){
   if(!casaA[i])continue;
   while(!casaB[k])k++;
   if(a.charAt(i)!=b.charAt(k))transposicoes++;
   k++;}
  double jaro=((double)casamentos/n+(double)casamentos/m
   +(double)(casamentos-transposicoes/2)/casamentos)/3;
  int prefixo=0;
  while(prefixo<Math.min(4,Math.min(n,m))
   &&a.charAt(prefixo)==b.charAt(prefixo))prefixo++;
  // reforço de Winkler só quando o Jaro já é alto (padrão clássico)
  return jaro>0.7?jaro+prefixo*0.1*(1-jaro):jaro;}

 static int limiar(int tamanho){
  if(tamanho<4)return 0;
  if(tamanho<=6)return 1;
  return 2;}

 /**
  * Escolhe a correção entre candidatas já ordenadas (distância,
  * depois Jaro-Winkler). Só aceita dentro do limiar e com margem:
  * se a segunda candidata está na mesma distância e quase tão
  * parecida, não corrige.
  */
 public static String escolher(String digitada,List<String>candidatas){
  String p=Normalizador.canonico(digitada);
  if(p.length()==0||candidatas==null||candidatas.isEmpty())return p;
  int max=limiar(p.length());
  if(max==0)return p;
  String melhor=null;int melhorD=Integer.MAX_VALUE;double melhorJ=0;
  String segunda=null;int segundaD=Integer.MAX_VALUE;double segundaJ=0;
  for(String v:candidatas){
   if(v==null||v.equals(p))continue;
   int d=distancia(p,v);
   if(d>max)continue;
   double j=jaroWinkler(p,v);
   if(d<melhorD||(d==melhorD&&j>melhorJ)){
    segunda=melhor;segundaD=melhorD;segundaJ=melhorJ;
    melhor=v;melhorD=d;melhorJ=j;}
   else if(segunda==null||d<segundaD||(d==segundaD&&j>segundaJ)){
    segunda=v;segundaD=d;segundaJ=j;}}
  if(melhor==null)return p;
  if(segunda!=null&&segundaD==melhorD&&melhorJ-segundaJ<0.02)return p;
  return melhor;}

 public static String corrigir(String palavra,Collection<String>vocabulario){
  String p=Normalizador.canonico(palavra);
  if(p.length()==0||vocabulario.contains(p))return p;
  int max=limiar(p.length());
  if(max==0)return p;
  List<String>candidatas=new ArrayList<String>();
  for(String v:vocabulario){
   if(Math.abs(v.length()-p.length())>max)continue;
   if(distancia(p,v)<=max)candidatas.add(v);}
  return escolher(p,candidatas);}
 private Corretor(){}}
