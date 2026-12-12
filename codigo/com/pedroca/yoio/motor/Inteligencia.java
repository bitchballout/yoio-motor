package com.pedroca.yoio.motor;
/** Inteligência de regra: pensar em passos antes de responder. */
public final class Inteligencia{
 public static String[] pensar(String pergunta){
  Intencao.Tipo tipo=Intencao.classificar(pergunta);
  return new String[]{
   "1. entendi a intenção: "+tipo,
   "2. procurei na memória e no dicionário",
   "3. se faltou fato, mandei pro subprocesso de pesquisa",
   "4. montei a resposta do meu jeito, sem frase pronta"};
 }
 public static String explicarPensamento(String pergunta){
  StringBuilder sb=new StringBuilder("Como eu pensei:");
  for(String passo:pensar(pergunta)) sb.append("\n").append(passo);
  return sb.toString();
 }
 private Inteligencia(){}
}
