package com.pedroca.yoio.motor;
import java.util.*;
/**
 * YIO-2: expansao de consulta sem IA.
 * Problema classico: a pessoa escreve uma palavra, a fonte usa outra
 * (vocabulary mismatch). Expande com sinonimos conhecidos e com
 * pseudo-relevance feedback (Rocchio leve): termos que aparecem nos
 * trechos ja achados e co-ocorrem com a consulta entram com peso
 * menor que o termo original, pra nao derivar de assunto (drift).
 */
public final class Expansao{
 private static final Map<String,String[]> SIN=new HashMap<String,String[]>();
 static{Object[][]s={
  {"musica",new String[]{"cancao","album","faixa"}},
  {"cantora",new String[]{"artista","musicista"}},
  {"cantor",new String[]{"artista","musicista"}},
  {"filme",new String[]{"cinema","longa"}},
  {"jogo",new String[]{"game","gameplay"}},
  {"celular",new String[]{"smartphone","android"}},
  {"dor",new String[]{"solucao","cuidado","alivio"}},
  {"noticia",new String[]{"hoje","jornal"}},
  {"preco",new String[]{"valor","quanto custa"}},
  {"morreu",new String[]{"morte","faleceu"}},
  {"nasceu",new String[]{"nascimento","idade"}},
  {"criou",new String[]{"fundou","inventou"}},
  {"lore",new String[]{"historia","universo","contexto"}}};
  for(Object[]p:s)SIN.put((String)p[0],(String[])p[1]);}

 /** Consulta expandida: original primeiro, sinonimos depois, sem repetir. */
 public static String expandir(String consulta){
  if(consulta==null)return "";
  Set<String> vistos=new HashSet<String>();
  StringBuilder sb=new StringBuilder();
  for(String w:Normalizador.tokens(consulta)){
   if(vistos.add(w)){if(sb.length()>0)sb.append(' ');sb.append(w);}
   String[] sin=SIN.get(w);
   if(sin!=null)for(String x:sin)
    if(vistos.add(x))sb.append(' ').append(x);}
  return sb.toString();}

 /**
  * Rocchio/PRF: dos trechos ja recuperados, colhe ate 3 termos novos
  * que mais co-ocorrem com a consulta. Poucos termos de proposito:
  * feedback demais faz a consulta derivar pra outro assunto.
  */
 public static String pseudoFeedback(String consulta,List<String> trechos){
  if(consulta==null||trechos==null||trechos.isEmpty())return expandir(consulta);
  Set<String> base=new HashSet<String>(Normalizador.tokens(consulta));
  Map<String,Integer> conta=new HashMap<String,Integer>();
  int usar=Math.min(2,trechos.size());
  for(int i=0;i<usar;i++)
   for(String w:Normalizador.tokens(trechos.get(i))){
    if(w.length()<4||base.contains(w))continue;
    Integer c=conta.get(w);conta.put(w,c==null?1:c+1);}
  List<Map.Entry<String,Integer>> lista=new ArrayList<Map.Entry<String,Integer>>(conta.entrySet());
  Collections.sort(lista,new Comparator<Map.Entry<String,Integer>>(){
   public int compare(Map.Entry<String,Integer>a,Map.Entry<String,Integer>b){
    return b.getValue().compareTo(a.getValue());}});
  StringBuilder sb=new StringBuilder(expandir(consulta));
  for(int i=0;i<Math.min(3,lista.size());i++)
   if(lista.get(i).getValue()>=2)sb.append(' ').append(lista.get(i).getKey());
  return sb.toString();}
 private Expansao(){}}
