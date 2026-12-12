package com.pedroca.yoio.motor;
/** Causa e efeito em frases do usuário. */
public final class CausaEfeito{
 public static String analisar(String frase){
  String t=Normalizador.canonico(frase);
  if(t.contains("porque")) return "Causa: "+frase.split("(?i)porque")[1].trim();
  if(t.contains("entao")) return "Efeito: "+frase.split("(?i)ent[aã]o")[1].trim();
  return null;
 }
 private CausaEfeito(){}
}
