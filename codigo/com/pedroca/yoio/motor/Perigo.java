package com.pedroca.yoio.motor;
/** Situações perigosas: reconhece risco e guia pra segurança. */
public final class Perigo{
 public enum Nivel{NENHUM,ATENCAO,URGENTE}
 public static Nivel nivel(String raw){
  String t=Normalizador.canonico(raw);
  if(t.matches(".*\\b(socorro|acidente|incendio|fogo|afogando|desmaiou|sangrando|arma|assalto)\\b.*"))
   return Nivel.URGENTE;
  if(t.matches(".*\\b(perigo|perigoso|medo|sozinho|escuro|estranho me seguindo)\\b.*"))
   return Nivel.ATENCAO;
  return Nivel.NENHUM;
 }
 public static String guiar(String raw){
  Nivel n=nivel(raw);
  if(n==Nivel.URGENTE)
   return "Isso é urgente. Sai do perigo se der, liga 192 (SAMU), 193 (bombeiros) ou 190 (polícia). Ligação de emergência funciona sem wifi e sem crédito.";
  if(n==Nivel.ATENCAO)
   return "Fica perto de gente e de lugar iluminado. Avisa um adulto de confiança onde tu tá. Se piorar, liga 190.";
  return null;
 }
 private Perigo(){}
}
