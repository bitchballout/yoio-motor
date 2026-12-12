package com.pedroca.yoio.motor;
/** Reação curta responde local, sem pesquisar à toa. */
public final class ReacaoCurta{
 public static String responder(String raw){
  String t=Normalizador.canonico(raw);
  if(t.equals("67"))return "67.";
  if(t.equals("que")||t.equals("q"))return "que foi?";
  if(t.matches("ata|aham|ok|blz|sim"))return "aham.";
  if(t.matches("nao|nn"))return "tá.";
  if(t.matches("eita|uai|oxe|socorro|meu deus"))return "mds.";
  return null;}
 private ReacaoCurta(){}}
