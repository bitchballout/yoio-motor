package com.pedroca.yoio.motor;
/** Resumo de link via Microlink (sem chave). */
public final class ResumoLink{
 public static String api(String url){
  return "https://api.microlink.io/?url="+url;
 }
 public static boolean ehLink(String texto){
  return texto!=null&&(texto.contains("http://")||texto.contains("https://"));
 }
 private ResumoLink(){}
}
