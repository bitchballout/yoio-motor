package com.pedroca.yoio.motor;
import java.util.*;
/**
 * YIO-2: deduplicacao de trechos de pesquisa por shingles.
 * Fonte repetida (mesma pagina copiada em varios sites) nao pode
 * virar "varias fontes concordam". Shingle = janela de 3 palavras;
 * Jaccard alto = quase-duplicado, fica so o primeiro.
 */
public final class Dedupe{
 public static final double LIMIAR=0.6;
 public static Set<String> shingles(String texto){
  List<String> w=Normalizador.tokens(texto);
  Set<String> out=new HashSet<String>();
  if(w.size()<3){if(!w.isEmpty())out.add(String.join(" ",w));return out;}
  for(int i=0;i+2<w.size();i++)
   out.add(w.get(i)+" "+w.get(i+1)+" "+w.get(i+2));
  return out;}
 public static double semelhanca(String a,String b){
  return Resumo.jaccard(shingles(a),shingles(b));}
 /** Remove quase-duplicados mantendo a ordem (primeiro fica). */
 public static List<String> limpar(List<String> trechos){
  List<String> out=new ArrayList<String>();
  for(String t:trechos){
   boolean dup=false;
   for(String o:out)if(semelhanca(t,o)>=LIMIAR){dup=true;break;}
   if(!dup)out.add(t);}
  return out;}
 private Dedupe(){}}
