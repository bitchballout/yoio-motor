package com.pedroca.yoio.motor;
import java.io.*;
import java.util.*;
import opennlp.tools.postag.POSModel;
import opennlp.tools.postag.POSTaggerME;
/** 12.3 POS Tagger de verdade: Apache OpenNLP 1.9.4 (Apache-2.0,
 * classes sem modificacao, jar enxuto so com postag/ml/util/
 * dictionary/tokenize em libs/) + modelo portugues treinado por
 * nos com o proprio OpenNLP a partir do UD Portuguese-GSD
 * (CC BY-SA 4.0; ver assets/opennlp-NOTICE.txt e
 * tools/treinar-pos/). O modelo oficial pt atual (UD 1.3) exige
 * OpenNLP 2.5.4/Java 17, que nao roda no Android deste build
 * (javac 8 + d8); o 1.9.4 e Java 8 e o modelo treinado nele
 * carrega igual. Sem IA/LLM: e o classificador estatistico
 * classico do OpenNLP (maxent), offline, no aparelho.
 * As tags UD (PRON/VERB/NOUN/ADJ/...) sao mapeadas pras classes
 * do Tabu de Blocos, entao o !blocos e o !pos falam a mesma
 * lingua. Se o modelo nao carregou, descrever() diz isso e o
 * HMM local continua etiquetando (fallback honesto). */
public final class PosOpenNlp{
 private POSTaggerME tagger;
 public synchronized boolean carregar(InputStream in){
  try{
   POSModel modelo=new POSModel(in);
   tagger=new POSTaggerME(modelo);
   return true;
  }catch(Throwable e){ tagger=null; return false; }
  finally{ try{ if(in!=null)in.close(); }catch(Throwable ignored){} }}
 public synchronized boolean pronto(){ return tagger!=null; }
 /** Tokens simples: palavra e pontuacao separados, caixa original
  * (o modelo aprendeu com caixa; nome proprio com maiuscula). */
 public static List<String> tokens(String frase){
  List<String> out=new ArrayList<String>();
  if(frase==null)return out;
  for(String parte:frase.trim().split("\\s+")){
   if(parte.length()==0)continue;
   int ini=0;
   for(int i=0;i<parte.length();i++){
    char c=parte.charAt(i);
    if(".,!?;:()\"".indexOf(c)>=0){
     if(i>ini)out.add(parte.substring(ini,i));
     out.add(String.valueOf(c)); ini=i+1;}}
   if(ini<parte.length())out.add(parte.substring(ini));}
  return out;}
 /** Etiquetas UD na ordem dos tokens, ou null sem modelo. */
 public synchronized List<String> etiquetar(List<String> tokens){
  if(tagger==null||tokens==null||tokens.isEmpty())return null;
  String[] tags=tagger.tag(tokens.toArray(new String[0]));
  return new ArrayList<String>(Arrays.asList(tags));}
 /** Tag UD -> classe do Tabu de Blocos. */
 public static Blocos.Classe classeDe(String tag){
  if(tag==null)return Blocos.Classe.DESCONHECIDA;
  switch(tag){
   case "PRON": return Blocos.Classe.SUJEITO;
   case "VERB": case "AUX": return Blocos.Classe.VERBO;
   case "NOUN": return Blocos.Classe.OBJETO;
   case "PROPN": return Blocos.Classe.ENTIDADE;
   case "ADJ": return Blocos.Classe.QUALIDADE;
   case "ADV": return Blocos.Classe.TEMPO;
   case "DET": case "ADP": case "CCONJ": case "SCONJ":
   case "PART": return Blocos.Classe.LIGACAO;
   case "NUM": return Blocos.Classe.OBJETO;
   case "INTJ": return Blocos.Classe.QUALIDADE;
   default: return Blocos.Classe.DESCONHECIDA;}}
 /** 12.4: tokens normalizados pra analise (vc->voce com acento,
  * pq->porque, tb->tambem, tava->estava), alinhados aos tokens
  * originais: cada original vira 1..n tokens de analise. A frase
  * original nunca e alterada — memoria/historico/FTS5 guardam ela. */
 public static List<List<String>> normalizarTokens(List<String> originais){
  List<List<String>> out=new ArrayList<List<String>>();
  if(originais==null)return out;
  for(String t:originais){
   List<String> grupo=new ArrayList<String>();
   if(t.length()==1&&".,!?;:()\"".indexOf(t.charAt(0))>=0)grupo.add(t);
   else for(String w:Normalizador.expandirParaPos(t).split(" "))
    if(w.length()>0)grupo.add(w);
   if(grupo.isEmpty())grupo.add(t);
   out.add(grupo);}
  return out;}
 /** Tags UD alinhadas aos tokens ORIGINAIS (expansao multi-palavra
  * junta com +), ou null sem modelo. */
 public synchronized List<String> etiquetarFrase(String frase){
  List<String> originais=tokens(frase);
  List<List<String>> grupos=normalizarTokens(originais);
  List<String> analise=new ArrayList<String>();
  for(List<String> g:grupos)analise.addAll(g);
  List<String> tags=etiquetar(analise);
  if(tags==null)return null;
  List<String> out=new ArrayList<String>();
  int i=0;
  for(List<String> g:grupos){
   StringBuilder sb=new StringBuilder();
   for(int j=0;j<g.size()&&i<tags.size();j++,i++){
    if(sb.length()>0)sb.append('+');
    sb.append(tags.get(i));}
   out.add(sb.toString());}
  return out;}
 /** Classes dos blocos alinhadas as palavras (sem pontuacao),
  * pro !blocos usar o POS normalizado. Null sem modelo. */
 public synchronized List<Blocos.Classe> classesDaFrase(String frase){
  List<String> originais=tokens(frase);
  List<String> tags=etiquetarFrase(frase);
  if(tags==null)return null;
  List<Blocos.Classe> out=new ArrayList<Blocos.Classe>();
  for(int i=0;i<originais.size()&&i<tags.size();i++){
   String t=originais.get(i);
   if(t.length()==1&&".,!?;:()\"".indexOf(t.charAt(0))>=0)continue;
   out.add(classeDe(tags.get(i).split("\\+")[0]));}
  return out;}
 /** "vc -> voce = PRON / sujeito" pro !pos: mostra original e
  * normalizado quando a normalizacao pre-POS mexeu no token. */
 public String descrever(String frase){
  List<String> toks=tokens(frase);
  List<String> tags=etiquetarFrase(frase);
  if(tags==null)
   return "pos tagger (Apache OpenNLP) ainda carregando o modelo "
    +"portugues, tenta de novo ja ja — o HMM local segue etiquetando";
  List<List<String>> grupos=normalizarTokens(toks);
  StringBuilder sb=new StringBuilder(
   "pos tagger (Apache OpenNLP, modelo portugues UD, sem IA; "
   +"abreviacao normalizada so pra analise, original guardado):");
  for(int i=0;i<toks.size()&&i<tags.size();i++){
   String norm=String.join(" ",grupos.get(i));
   sb.append("\n").append(toks.get(i));
   if(!norm.equals(toks.get(i)))sb.append(" -> ").append(norm);
   String[] partes=tags.get(i).split("\\+");
   sb.append(" = ").append(tags.get(i)).append(" / ");
   for(int j=0;j<partes.length;j++){
    if(j>0)sb.append('+');
    sb.append(classeDe(partes[j]).name().toLowerCase(Locale.US));}}
  return sb.toString();}
}
