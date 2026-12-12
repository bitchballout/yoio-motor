package com.pedroca.yoio.motor;
/**
 * Modo offline: responde com o que já sabe (dicionário, memória,
 * reação, sentimento) e manda o resto pro subprocesso de pesquisa.
 */
public final class Offline{
 public static String responder(Motor motor,String raw,PesquisaSubprocesso sub){
  String local=motor.responderLocal(raw);
  if(local!=null) return local;
  String consulta=motor.consultaPesquisa(raw);
  if(consulta==null) return "aham.";
  String pronto=sub==null?null:sub.cache(consulta);
  if(pronto!=null) return pronto;
  if(sub!=null) sub.pesquisar(consulta,null);
  return "tô offline pra isso ainda. guardei a pergunta e pesquiso por trás assim que der: "+consulta;
 }
 private Offline(){}
}
