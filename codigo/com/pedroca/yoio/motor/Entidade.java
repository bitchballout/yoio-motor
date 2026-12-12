package com.pedroca.yoio.motor;
import java.util.*;
/**
 * YIO-2: extracao de entidade por regra (nome proprio).
 * Palavra com maiuscula no meio da frase, ou tudo maiusculo
 * (SOPHIE), e provavelmente nome: e o tema que a pesquisa tem
 * que respeitar exato, sem trocar por outra pessoa parecida.
 */
public final class Entidade{
 public static List<String> extrair(String frase){
  List<String> out=new ArrayList<String>();
  if(frase==null)return out;
  String[] palavras=frase.replaceAll("[?!.,;:()\"]"," ").split("\\s+");
  StringBuilder atual=new StringBuilder();
  for(int i=0;i<palavras.length;i++){
   String p=palavras[i];
   boolean nome=p.length()>=2&&
    (p.equals(p.toUpperCase(Locale.US))&&p.matches(".*[A-Z].*")
     ||(i>0&&Character.isUpperCase(p.charAt(0))));
   if(nome){if(atual.length()>0)atual.append(' ');atual.append(p);}
   else{if(atual.length()>0){out.add(atual.toString());atual.setLength(0);}}}
  if(atual.length()>0)out.add(atual.toString());
  return out;}
 /** Primeira entidade, ou null. */
 public static String principal(String frase){
  List<String> e=extrair(frase);
  return e.isEmpty()?null:e.get(0);}
 private Entidade(){}}
