package com.pedroca.yoio.motor;
/**
 * Modo offline: responde com o que já sabe (dicionário, memória,
 * reação, sentimento) e o resto entra na FilaOffline (12.0):
 * card bonitinho na conversa, pergunta guardada e pesquisada
 * na ordem quando a internet voltar.
 */
public final class Offline{
 /** Texto curto do aviso offline (o card lista a fila). */
 public static String aviso(){
  return "tô offline, vei 📴 guardei na fila e pesquiso "
   +"assim que a internet voltar, na ordem que tu mandou.";}
 public static String responder(Motor motor,String raw,PesquisaSubprocesso sub){
  String local=motor.responderLocal(raw);
  if(local!=null) return local;
  String consulta=motor.consultaPesquisa(raw);
  if(consulta==null) return "aham.";
  String pronto=sub==null?null:sub.cache(consulta);
  if(pronto!=null) return pronto;
  return aviso()+"\nna fila: "+consulta;
 }
 private Offline(){}
}
