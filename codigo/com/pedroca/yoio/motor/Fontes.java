package com.pedroca.yoio.motor;
import java.util.*;
/**
 * YIO-2: escolha de trechos da pesquisa.
 * BM25 ranqueia pela consulta, Dedupe tira copia repetida e o
 * resumo focado monta a resposta so com trecho que veio da fonte.
 * Sem trecho relevante, lista vazia = dizer que nao achou, nao inventar.
 */
public final class Fontes{
 public static List<String> escolher(String consulta,List<String> trechos,int max){
  List<String> limpos=Dedupe.limpar(trechos);
  Bm25 bm=new Bm25();
  for(String t:limpos)bm.adicionar(t);
  List<String> out=new ArrayList<String>();
  TipoResposta.Tipo tipo=TipoResposta.esperado(consulta);
  List<Integer> ordem=bm.ranquear(Expansao.expandir(consulta));
  // trecho com pista do tipo esperado (data/numero/lugar) sobe
  ordem.sort((a,b)->Boolean.compare(
   TipoResposta.combina(tipo,limpos.get(b)),
   TipoResposta.combina(tipo,limpos.get(a))));
  for(int i:ordem){
   if(out.size()>=max)break;
   out.add(limpos.get(i));}
  return out;}
 public static String responder(String consulta,List<String> trechos){
  List<String> escolhidos=escolher(consulta,trechos,3);
  if(escolhidos.isEmpty())return null;
  StringBuilder sb=new StringBuilder();
  for(String t:escolhidos){if(sb.length()>0)sb.append(' ');sb.append(t);}
  return Resumo.resumir(sb.toString(),3,consulta);}
 private Fontes(){}}
