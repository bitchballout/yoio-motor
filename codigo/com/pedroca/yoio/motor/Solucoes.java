package com.pedroca.yoio.motor;
/** Soluções práticas por problema, passo a passo e sem diagnóstico. */
public final class Solucoes{
 public static String resolver(String problema){
  String t=Normalizador.canonico(problema);
  if(t.contains("dor")) return "Para dor: descansa a parte que dói, evita esforço, observa se piora. Se for forte, com febre, inchaço ou não passar, procura um adulto ou atendimento. Emergência: 192.";
  if(t.contains("sem internet")||t.contains("sem wifi")) return "Sem internet: 1) manda wifi pra abrir o painel, 2) conecta numa rede aberta, 3) ou espera — eu guardo a pergunta na fila e pesquiso quando voltar.";
  if(t.contains("celular travou")||t.contains("travou")) return "Celular travou: 1) espera 30 segundos, 2) fecha o app, 3) reinicia segurando o botão de ligar.";
  if(t.contains("bateria")) return "Bateria acabando: brilho no mínimo, fecha app pesado, modo economia e carrega assim que der.";
  if(t.contains("perdi")||t.contains("perdido")) return "Se perdeu: fica num lugar movimentado, pede ajuda a um adulto de confiança e liga pra alguém conhecido. Emergência: 190.";
  if(t.contains("quebrou")||t.contains("quebrado")) return "Quebrou: não mexe em vidro/fio, afasta do lugar, avisa um adulto. Se machucou, 192.";
  return null;
 }
 private Solucoes(){}
}
