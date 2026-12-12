package com.pedroca.yoio.motor;
/** Analogia: explicar comparando com algo conhecido. */
public final class Analogia{
 public static String comparar(String tema){
  String t=Normalizador.canonico(tema);
  if(t.contains("internet")) return "Internet é tipo uma cidade de estradas: cada site é uma casa.";
  if(t.contains("memoria")) return "Memória é tipo uma mochila: cabe muita coisa, mas tem limite.";
  if(t.contains("motor")) return "Motor é tipo o coração do yoio: bate por regras.";
  return tema+" é tipo uma caixa: por fora simples, por dentro cheio de peças.";
 }
 private Analogia(){}
}
