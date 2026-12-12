package com.pedroca.yoio.motor;
/** Entendimento: intenção + tema + sentimento numa leitura só. */
public final class Entendimento{
 public static String ler(String frase){
  return "intenção="+Intencao.classificar(frase)
   +" sentimento="+Sentimento.analisar(frase)
   +" tema="+tema(frase);
 }
 public static String tema(String frase){
  String melhor=""; int maior=0;
  for(String w:Normalizador.canonico(frase).split(" ")){
   if(w.length()>maior&&w.length()>3){ maior=w.length(); melhor=w; }
  }
  return melhor;
 }
 private Entendimento(){}
}
