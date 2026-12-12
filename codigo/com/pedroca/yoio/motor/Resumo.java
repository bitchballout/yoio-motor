package com.pedroca.yoio.motor;
import java.util.*;
/**
 * Resumo extrativo YIO-2: TextRank + MMR, sem IA.
 * TextRank: frase e importante se e parecida com muitas frases
 * importantes (PageRank no grafo de semelhanca). MMR: cada frase
 * nova precisa ser relevante E nao repetir o que ja foi escolhido
 * (lambda*relevancia - (1-lambda)*redundancia). Saida na ordem
 * original do texto, pra nao virar frase solta fora de ordem.
 */
public final class Resumo{
 private static final double LAMBDA=0.6, AMORTECIMENTO=0.85;

 public static String resumir(String texto,int maxFrases){
  return resumir(texto,maxFrases,null);}

 /** Resumo focado na consulta (pergunta da pessoa pesa na escolha). */
 public static String resumir(String texto,int maxFrases,String consulta){
  if(texto==null||maxFrases<=0)return "";
  List<String> frases=new ArrayList<String>();
  for(String f:texto.split("(?<=[.!?])\\s+")){
   String limpa=f.trim();
   if(limpa.length()>=25)frases.add(limpa);}
  if(frases.isEmpty())return texto.trim();
  int n=frases.size();
  List<Set<String>> toks=new ArrayList<Set<String>>();
  for(String f:frases)toks.add(new HashSet<String>(Normalizador.tokens(f)));
  // grafo de semelhanca (Jaccard) + TextRank iterativo
  double[][] sim=new double[n][n];
  for(int i=0;i<n;i++)for(int j=0;j<n;j++)
   sim[i][j]=i==j?0:jaccard(toks.get(i),toks.get(j));
  double[] rank=new double[n];Arrays.fill(rank,1.0/n);
  for(int iter=0;iter<30;iter++){
   double[] novo=new double[n];
   for(int i=0;i<n;i++){
    double soma=0;
    for(int j=0;j<n;j++){
     double saida=0;for(int k=0;k<n;k++)saida+=sim[j][k];
     if(saida>0)soma+=sim[j][i]/saida*rank[j];}
    novo[i]=(1-AMORTECIMENTO)/n+AMORTECIMENTO*soma;}
   rank=novo;}
  // relevancia: TextRank + (se houver) semelhanca com a consulta
  Set<String> q=consulta==null?null:new HashSet<String>(Normalizador.tokens(consulta));
  double[] rel=new double[n];double maior=0;
  for(int i=0;i<n;i++){
   rel[i]=rank[i]+(q==null||q.isEmpty()?0:1.5*jaccard(toks.get(i),q));
   if(rel[i]>maior)maior=rel[i];}
  if(maior>0)for(int i=0;i<n;i++)rel[i]/=maior;
  // MMR guloso
  List<Integer> escolhidas=new ArrayList<Integer>();
  while(escolhidas.size()<Math.min(maxFrases,n)){
   int melhor=-1;double melhorNota=-1e9;
   for(int i=0;i<n;i++){
    if(escolhidas.contains(i))continue;
    double redundancia=0;
    for(int e:escolhidas)redundancia=Math.max(redundancia,sim[i][e]);
    double nota=LAMBDA*rel[i]-(1-LAMBDA)*redundancia;
    if(nota>melhorNota){melhorNota=nota;melhor=i;}}
   if(melhor<0)break;
   escolhidas.add(melhor);}
  Collections.sort(escolhidas);
  StringBuilder sb=new StringBuilder();
  for(int i:escolhidas){if(sb.length()>0)sb.append(' ');sb.append(frases.get(i));}
  return sb.toString();}

 static double jaccard(Set<String>a,Set<String>b){
  if(a.isEmpty()||b.isEmpty())return 0;
  int inter=0;for(String w:a)if(b.contains(w))inter++;
  int uniao=a.size()+b.size()-inter;
  return uniao==0?0:(double)inter/uniao;}
 private Resumo(){}}
