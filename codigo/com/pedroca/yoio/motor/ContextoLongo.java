package com.pedroca.yoio.motor;
/** Contexto longo: lembra o assunto das últimas mensagens. */
public final class ContextoLongo{
 private String assunto="";
 public void observar(String frase){
  String tema=Entendimento.tema(frase);
  if(tema.length()>3) assunto=tema;
 }
 public String assunto(){ return assunto; }
}
