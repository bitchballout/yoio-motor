package com.pedroca.yoio.motor;
import java.util.*;
/**
 * YIO-3 etapa 3 (Escrita): realizador de superficie em portugues,
 * proprio e inspirado no SimpleNLG (que e ingles — nao fingimos
 * usar ele). Preenche o esqueleto da PCFG conjugando o verbo no
 * presente (eu/ele/nos), escolhendo preposicao/artigo e cuidando
 * do genero do substantivo-tema.
 */
public final class RealizadorPt{
 // irregulares frequentes: infinitivo -> {eu, ele, nos}
 private static final Map<String,String[]>IRREGULARES=
  new HashMap<String,String[]>();
 static{String[][]v={
  {"querer","quero","quer","queremos"},
  {"dormir","durmo","dorme","dormimos"},
  {"ler","leio","le","lemos"},
  {"ser","sou","e","somos"},
  {"estar","estou","esta","estamos"},
  {"ter","tenho","tem","temos"},
  {"ir","vou","vai","vamos"},
  {"fazer","faco","faz","fazemos"},
  {"saber","sei","sabe","sabemos"},
  {"conseguir","consigo","consegue","conseguimos"},
  {"pedir","peco","pede","pedimos"},
  {"ouvir","ouco","ouve","ouvimos"}};
  for(String[]x:v)IRREGULARES.put(x[0],
   new String[]{x[1],x[2],x[3]});}
 /** Conjuga no presente: pessoa 0=eu, 1=ele/ela, 2=nos. */
 public static String conjugar(String infinitivo,int pessoa){
  if(infinitivo==null)return "";
  String v=Normalizador.canonico(infinitivo);
  String[]irr=IRREGULARES.get(v);
  if(irr!=null)return irr[Math.max(0,Math.min(2,pessoa))];
  if(v.endsWith("ar")){
   String r=v.substring(0,v.length()-2);
   return pessoa==0?r+"o":pessoa==1?r+"a":r+"amos";}
  if(v.endsWith("er")){
   String r=v.substring(0,v.length()-2);
   return pessoa==0?r+"o":pessoa==1?r+"e":r+"emos";}
  if(v.endsWith("ir")){
   String r=v.substring(0,v.length()-2);
   return pessoa==0?r+"o":pessoa==1?r+"e":r+"imos";}
  return v;}
 public static boolean ehInfinitivo(String w){
  return w!=null&&(w.endsWith("ar")||w.endsWith("er")||w.endsWith("ir"))
   &&w.length()>3;}
 /** Artigo definido pelo genero inferido do Tabu de Blocos. */
 public static String artigo(String substantivo){
  String g=Blocos.generoDe(
   Normalizador.canonico(substantivo).split(" ")[0],Blocos.Classe.OBJETO);
  return "F".equals(g)?"a":"o";}
 /**
  * Realiza um esqueleto da PCFG com tema + relacao (verbo no
  * infinitivo). Devolve a frase pronta, minuscula, sem ponto.
  */
 public static String realizar(GramaticaPCFG.Estrutura e,
   String tema,String relacao){
  String t=Normalizador.canonico(tema);
  String rel=relacao==null?"":Normalizador.canonico(relacao);
  String chave=String.join(" ",e.slots);
  if(chave.equals("PRON VERB NOUN PREP VERB_INF"))
   return "eu "+conjugar("precisar",0)+" de "+t+" pra "+rel;
  if(chave.equals("NOUN PRON_OBJ VERB PREP VERB_INF"))
   return t+" me "+conjugar("ajudar",1)+" a "+rel;
  if(chave.equals("PREP VERB_INF NOUN VERB"))
   return "pra "+rel+", "+t+" "+conjugar("resolver",1);
  if(chave.equals("PRON VERB NOUN CONJ VERB VERB_INF"))
   return "eu "+conjugar("querer",0)+" "+t+" porque "
    +conjugar("precisar",0)+" "+rel;
  if(chave.equals("SEM NOUN PRON NEG VERB_REL"))
   return "sem "+t+" eu nao "+conjugar(rel,0)+" direito";
  if(chave.equals("PRON VERB NOUN ADV"))
   return "eu "+conjugar("querer",0)+" "+t+" agora";
  return "eu "+conjugar("precisar",0)+" de "+t+" pra "+rel;}
 /** 13.2: realiza esqueleto de opiniao com tema+avaliacao+
  * relacao (infinitivo ou null). Genero do tema flexiona
  * bom/boa, chato/chata. Minuscula, sem ponto. */
 public static String realizarOpiniao(GramaticaPCFG.Estrutura e,
   String tema,String avaliacao,String relacao){
  String t=Normalizador.canonico(tema);
  String rel=relacao==null?"":Normalizador.canonico(relacao);
  boolean fem="F".equals(Blocos.generoDe(t.split(" ")[0],
   Blocos.Classe.OBJETO));
  String adj=avaliacao;
  if("bom".equals(adj)&&fem)adj="boa";
  if("ruim".equals(adj))adj="ruim";
  if("chato".equals(adj)&&fem)adj="chata";
  String chave=String.join(" ",e.slots);
  boolean temRel=ehInfinitivo(rel);
  if(chave.startsWith("PRON VERB_OPINIAO")&&chave.contains("CONJ"))
   return "acho "+t+" "+adj+(temRel
     ?" porque me ajuda a "+rel:" porque combina comigo");
  if(chave.startsWith("NOUN VERB_SER"))
   return t+" e "+adj+(temRel
     ?" porque ajuda a "+rel:" e combina com conversa boa");
  if(chave.startsWith("NOUN PRON_OBJ"))
   return temRel?t+" me ajuda a "+rel+" e isso e "+adj
     :"acho "+t+" "+adj+" no meu jeito";
  return "acho "+t+" "+adj+" no meu jeito";}
 private RealizadorPt(){}}
