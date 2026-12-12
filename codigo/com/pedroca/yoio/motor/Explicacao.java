package com.pedroca.yoio.motor;
/** Explicação em camadas: simples primeiro, detalhe depois. */
public final class Explicacao{
 public static String explicar(String tema,String fato){
  if(fato==null||fato.length()==0) return tema+": ainda não sei explicar isso, mas posso pesquisar.";
  String simples=fato.split("\\.")[0]+".";
  return "Simples: "+simples+"\nDetalhe: "+fato;
 }
 private Explicacao(){}
}
