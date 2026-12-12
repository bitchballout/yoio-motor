package com.pedroca.yoio.motor;
/** Raciocínio em cadeia: se-então a partir de fatos guardados. */
public final class Raciocinio{
 public static String deduzir(String premissa,String fato){
  if(fato==null) return "Não tenho fato guardado pra deduzir de: "+premissa;
  return "Se "+premissa+", então "+fato+".";
 }
 private Raciocinio(){}
}
