package com.pedroca.yoio.motor;
import java.util.*;
/** Dicionário privado: palavra, significado, categoria e exemplo. */
public final class Dicionario{
 public static final class Verbete{
  public final String palavra,significado,categoria,exemplo;
  Verbete(String p,String s,String c,String e){palavra=p;significado=s;categoria=c;exemplo=e;}}
 private final Map<String,Verbete>mapa=new LinkedHashMap<String,Verbete>();
 public void ensinar(String palavra,String significado,String categoria,String exemplo){
  mapa.put(Normalizador.canonico(palavra),
   new Verbete(palavra,significado,categoria,exemplo));}
 public Verbete buscar(String palavra){return mapa.get(Normalizador.canonico(palavra));}
 public int tamanho(){return mapa.size();}
 public Set<String>palavras(){return mapa.keySet();}
 public String explicar(String palavra){Verbete v=buscar(palavra);
  if(v==null)return null;
  StringBuilder sb=new StringBuilder(v.palavra).append(": ").append(v.significado);
  if(v.categoria!=null&&v.categoria.length()>0)sb.append(" (").append(v.categoria).append(")");
  if(v.exemplo!=null&&v.exemplo.length()>0)sb.append("\nExemplo: ").append(v.exemplo);
  return sb.toString();}}
