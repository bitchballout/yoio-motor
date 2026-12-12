package com.pedroca.yoio.motor;
/** Soluções práticas por problema, sem enrolação. */
public final class Solucoes2{
 public static String resolver(String problema){
  String t=Normalizador.canonico(problema);
  if(t.contains("sem wifi")||t.contains("sem internet"))
   return "Sem wifi: usa o pacote offline, fila de pesquisa e o painel wifi.";
  if(t.contains("travou")) return "Travou: fecha e abre, limpa cache, confere memória.";
  if(t.contains("bateria")) return "Bateria: brilho baixo, fecha apps, modo economia.";
  if(t.contains("senha")) return "Senha: usa o link mágico pelo e-mail.";
  return null;
 }
 private Solucoes2(){}
}
