package com.pedroca.yoio.motor;
import java.util.*;
/** Correção ensinada: "corrige: pergunta = resposta certa" nunca mais erra. */
public final class Correcao{
 private final Map<String,String> mapa=new LinkedHashMap<String,String>();
 public boolean ensinar(String raw){
  if(raw==null) return false;
  String t=raw.trim();
  String low=Normalizador.canonico(t);
  if(!low.startsWith("corrige")) return false;
  int eq=t.indexOf('=');
  if(eq<0) return false;
  String pergunta=t.substring(t.indexOf(':')>=0?t.indexOf(':')+1:7,eq).trim();
  String resposta=t.substring(eq+1).trim();
  if(pergunta.length()==0||resposta.length()==0) return false;
  mapa.put(Normalizador.canonico(pergunta),resposta);
  return true;
 }
 public String corrigir(String pergunta){
  return mapa.get(Normalizador.canonico(pergunta));
 }
 public int total(){ return mapa.size(); }
}
