package com.pedroca.yoio.motor;
/** Descrições curtas e claras de qualquer tema conhecido. */
public final class Descricoes{
 public static String descrever(String tema){
  String offline=ConhecimentoOffline.buscar(tema);
  if(offline!=null) return offline;
  return tema+": posso pesquisar e te descrever com o que eu achar.";
 }
 private Descricoes(){}
}
