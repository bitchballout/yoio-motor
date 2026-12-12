package com.pedroca.yoio.motor;
import java.util.*;
/** Memória longa: muito mais espaço pra frases, gostos, fatos e pessoas. */
public final class MemoriaLonga{
 public static final int MAX_FRASES=5000;
 public static final int MAX_GOSTOS=1000;
 public static final int MAX_FATOS=2000;
 private final List<String> frases=new ArrayList<String>();
 private final List<String> gostos=new ArrayList<String>();
 private final Map<String,String> fatos=new LinkedHashMap<String,String>();
 public void lembrarFrase(String f){
  if(f==null||f.trim().length()<3) return;
  String t=f.trim(); if(frases.contains(t)) return;
  frases.add(t); while(frases.size()>MAX_FRASES) frases.remove(0);
 }
 public void lembrarGosto(String g){
  if(g==null||g.trim().length()==0) return;
  String t=g.trim(); if(gostos.contains(t)) return;
  gostos.add(t); while(gostos.size()>MAX_GOSTOS) gostos.remove(0);
 }
 public void lembrarFato(String chave,String valor){
  if(chave==null||valor==null) return;
  fatos.put(chave.trim().toLowerCase(),valor.trim());
  while(fatos.size()>MAX_FATOS){
   String primeira=fatos.keySet().iterator().next(); fatos.remove(primeira);
  }
 }
 public String fato(String chave){ return fatos.get(chave.trim().toLowerCase()); }
 public int total(){ return frases.size()+gostos.size()+fatos.size(); }
 public String resumo(){
  return "Memória longa: "+frases.size()+" frases, "+gostos.size()
   +" gostos, "+fatos.size()+" fatos guardados.";
 }
 public List<String> frases(){ return frases; }
 public List<String> gostos(){ return gostos; }
 public Map<String,String> fatos(){ return fatos; }
}
