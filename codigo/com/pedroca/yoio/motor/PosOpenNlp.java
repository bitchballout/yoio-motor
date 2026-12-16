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
 /** "eu=PRON/sujeito dormi=VERB/verbo ..." pro !pos. */
 public String descrever(String frase){
  List<String> toks=tokens(frase);
  List<String> tags=etiquetar(toks);
  if(tags==null)
   return "pos tagger (Apache OpenNLP) ainda carregando o modelo "
    +"portugues, tenta de novo ja ja — o HMM local segue etiquetando";
  StringBuilder sb=new StringBuilder(
   "pos tagger (Apache OpenNLP, modelo portugues UD, sem IA):");
  for(int i=0;i<toks.size()&&i<tags.size();i++)
   sb.append("\n").append(toks.get(i)).append(" = ").append(tags.get(i))
     .append(" / ").append(classeDe(tags.get(i)).name()
       .toLowerCase(Locale.US));
  return sb.toString();}}
