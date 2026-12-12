package com.pedroca.yoio.motor;
import java.text.Normalizer;import java.util.*;
/** Normalização pt-BR: acento, gíria, abreviação e repetição de letra. */
public final class Normalizador{
 private static final Map<String,String> GIRIA=new HashMap<String,String>();
 static{String[][]g={{"vc","voce"},{"pq","porque"},{"tbm","tambem"},{"hj","hoje"},{"msg","mensagem"},{"amg","amigo"},{"cmg","comigo"},{"glr","galera"},{"ss","sim"},{"nn","nao"},{"clr","claro"},{"aq","aqui"},{"pft","perfeito"},{"pls","por favor"},{"pprt","papo reto"},{"sla","sei la"},{"dnv","de novo"},{"qria","queria"},{"vms","vamos"},{"mds","meu deus"},{"affs","aff"},{"to","estou"},{"ta","esta"},{"pra","para"},{"pro","para o"}};
  for(String[]p:g)GIRIA.put(p[0],p[1]);}
 public static String semAcento(String s){return Normalizer.normalize(s==null?"":s,Normalizer.Form.NFD).replaceAll("\\p{M}","");}
 public static String canonico(String s){
  String t=semAcento(s).toLowerCase(Locale.US).replaceAll("[^a-z0-9 ]"," ").replaceAll("\\s+"," ").trim();
  StringBuilder out=new StringBuilder();
  for(String w:t.split(" ")){if(w.length()==0)continue;
   w=w.replaceAll("(.)\\1{2,}","$1$1");
   if(GIRIA.containsKey(w))w=GIRIA.get(w);
   if(out.length()>0)out.append(' ');out.append(w);}
  return out.toString();}
 public static List<String> tokens(String s){List<String>o=new ArrayList<String>();
  for(String w:canonico(s).split(" "))if(w.length()>1)o.add(w);return o;}
 private Normalizador(){}}
