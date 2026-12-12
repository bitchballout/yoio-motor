package com.pedroca.yoio.motor;
/** Sentido da palavra pelo contexto (desambiguação). */
public final class Sentido{
 public static String sentido(String palavra,String contexto){
  String t=Normalizador.canonico(contexto==null?"":contexto);
  String p=Normalizador.canonico(palavra);
  if(p.equals("banco")&&t.contains("dinheiro")) return "banco = instituição financeira";
  if(p.equals("banco")) return "banco = assento comprido";
  if(p.equals("manga")&&t.contains("fruta")) return "manga = fruta";
  if(p.equals("manga")) return "manga = parte da roupa no braço";
  if(p.equals("capital")&&t.contains("cidade")) return "capital = cidade principal";
  if(p.equals("capital")) return "capital = dinheiro guardado";
  return null;
 }
 private Sentido(){}
}
