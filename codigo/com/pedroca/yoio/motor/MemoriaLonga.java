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
 /**
  * YIO-2: extrai fato pessoal da conversa por regra ("meu nome e X",
  * "gosto de Y", "moro em Z", "nao gosto de W") e guarda pra lembrar
  * depois, sem a pessoa precisar ensinar com comando.
  */
 public boolean extrairFato(String frase){
  if(frase==null)return false;
  String t=Normalizador.canonico(frase);
  String[][] regras={
   {"meu nome e ","nome"},{"me chamo ","nome"},
   {"moro em ","cidade"},{"sou de ","cidade"},
   {"meu aniversario e ","aniversario"},
   {"nao gosto de ","nao_gosta"},{"odeio ","nao_gosta"},
   {"gosto de ","gosta"},{"amo ","gosta"},{"adoro ","gosta"}};
  for(String[] r:regras){
   int i=t.indexOf(r[0]);
   if(i>=0){
    String valor=t.substring(i+r[0].length()).trim();
    if(valor.length()>=2){
     if(r[1].equals("gosta")){lembrarGosto(valor);
      if(valor.equals(fato("nao_gosta")))fatos.remove("nao_gosta");}
     if(r[1].equals("nao_gosta"))gostos.remove(valor);
     lembrarFato(r[1],valor);return true;}}}
  return false;}

 /** Pergunta sobre a propria pessoa responde da memoria, ou null. */
 public String responderFato(String pergunta){
  String t=Normalizador.canonico(pergunta);
  if(t.contains("meu nome")||t.contains("como me chamo")){
   String v=fato("nome");return v==null?null:"seu nome e "+v+".";}
  if(t.contains("onde moro")||t.contains("minha cidade")){
   String v=fato("cidade");return v==null?null:"voce mora em "+v+".";}
  if(t.contains("o que eu gosto")||t.contains("do que eu gosto")||t.contains("meus gostos")){
   if(gostos.isEmpty())return null;
   return "voce gosta de "+String.join(", ",gostos)+".";}
  if(t.contains("o que eu nao gosto")||t.contains("do que eu nao gosto")){
   String v=fato("nao_gosta");return v==null?null:"voce nao gosta de "+v+".";}
  if(t.contains("meu aniversario")){
   String v=fato("aniversario");return v==null?null:"seu aniversario e "+v+".";}
  return null;}
 public String fato(String chave){ return chave==null?null:fatos.get(chave.trim().toLowerCase()); }
 public int total(){ return frases.size()+gostos.size()+fatos.size(); }
 public String resumo(){
  return "Memória longa: "+frases.size()+" frases, "+gostos.size()
   +" gostos, "+fatos.size()+" fatos guardados.";
 }
 public List<String> frases(){ return frases; }
 public List<String> gostos(){ return gostos; }
 public Map<String,String> fatos(){ return fatos; }
}
