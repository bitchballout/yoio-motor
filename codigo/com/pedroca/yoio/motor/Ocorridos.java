package com.pedroca.yoio.motor;
import java.util.*;
/** Registro de ocorridos: o que aconteceu, quando, e o que foi feito. */
public final class Ocorridos{
 private final List<String> lista=new ArrayList<String>();
 public void registrar(String ocorrido){
  if(ocorrido==null||ocorrido.trim().length()==0) return;
  String hora=new java.text.SimpleDateFormat("dd/MM HH:mm").format(new Date());
  lista.add(hora+" — "+ocorrido.trim());
 }
 public String relatorio(){
  if(lista.isEmpty()) return "nenhum ocorrido registrado";
  StringBuilder sb=new StringBuilder("Ocorridos:");
  for(String o:lista) sb.append("\n• ").append(o);
  return sb.toString();
 }
 public int total(){ return lista.size(); }
}
