package com.pedroca.yoio.motor;
import java.text.Normalizer;import java.util.*;
/** Normalização pt-BR: acento, gíria, abreviação e repetição de letra. */
public final class Normalizador{
 private static final Map<String,String> GIRIA=new HashMap<String,String>();
 static{String[][]g={{"vc","voce"},{"pq","porque"},{"tbm","tambem"},{"hj","hoje"},{"msg","mensagem"},{"amg","amigo"},{"cmg","comigo"},{"glr","galera"},{"ss","sim"},{"nn","nao"},{"clr","claro"},{"aq","aqui"},{"pft","perfeito"},{"pls","por favor"},{"pprt","papo reto"},{"sla","sei la"},{"dnv","de novo"},{"qria","queria"},{"vms","vamos"},{"mds","meu deus"},{"affs","aff"},{"to","estou"},{"ta","esta"},{"pra","para"},{"pro","para o"},{"oq","o que"},{"oque","o que"},{"agr","agora"},{"dps","depois"},{"obg","obrigado"},{"vlw","valeu"},{"flw","falou"},{"tmj","tamo junto"},{"sdd","saudade"},{"pfv","por favor"},{"dms","demais"},{"mt","muito"},{"mto","muito"},{"td","tudo"},{"ngm","ninguem"},{"algm","alguem"},{"qnd","quando"},{"ond","onde"},{"msm","mesmo"},{"tb","tambem"},{"neh","ne"},{"tah","esta"},{"toh","estou"},{"vo","vou"},{"qro","quero"},{"intao","entao"},{"amnh","amanha"},{"hj","hoje"},{"cmg","comigo"},{"cntg","contigo"}};
  for(String[]p:g)GIRIA.put(p[0],p[1]);}
 private static final java.util.regex.Pattern P_MARCA=java.util.regex.Pattern.compile("\\p{M}");
 private static final java.util.regex.Pattern P_FORA=java.util.regex.Pattern.compile("[^a-z0-9 ]");
 private static final java.util.regex.Pattern P_ESPACO=java.util.regex.Pattern.compile("\\s+");
 private static final java.util.regex.Pattern P_REPETE=java.util.regex.Pattern.compile("(.)\\1{2,}");
 public static String semAcento(String s){return P_MARCA.matcher(Normalizer.normalize(s==null?"":s,Normalizer.Form.NFD)).replaceAll("");}
 public static String canonico(String s){
  String t=P_ESPACO.matcher(P_FORA.matcher(semAcento(s).toLowerCase(Locale.US)).replaceAll(" ")).replaceAll(" ").trim();
  StringBuilder out=new StringBuilder();
  for(String w:t.split(" ")){if(w.length()==0)continue;
   if(w.length()>2)w=P_REPETE.matcher(w).replaceAll("$1"); // dormiiiii->dormi, disse fica
   if(GIRIA.containsKey(w))w=GIRIA.get(w);
   if(out.length()>0)out.append(' ');out.append(w);}
  return out.toString();}
 public static List<String> tokens(String s){List<String>o=new ArrayList<String>();
  for(String w:canonico(s).split(" "))if(w.length()>1)o.add(w);return o;}
 private Normalizador(){}}
