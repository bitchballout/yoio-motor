package com.pedroca.yoio.motor;
import java.util.*;
/** Aprende o jeito de falar da pessoa: gíria, tamanho, emoji.
 * 12.1: ele continua ENTENDENDO "vei" se a pessoa escrever
 * (dicionario/compreensao), mas nao FALA "vei" nas respostas. */
public final class Estilo{
 private int mensagens=0,curtas=0,comGiria=0,comEmoji=0;
 public void observar(String raw){
  if(raw==null||raw.trim().length()==0) return;
  mensagens++;
  if(raw.trim().split("\\s+").length<=4) curtas++;
  String t=Normalizador.canonico(raw);
  if(t.matches(".*\\b(vei|mds|affs|gag|divo|amg|pprt|sla)\\b.*")) comGiria++;
  for(int i=0;i<raw.length();i++) if(raw.charAt(i)>0x2500){ comEmoji++; break; }
 }
 public boolean falaCurto(){ return mensagens>0&&curtas*2>mensagens; }
 public boolean usaGiria(){ return mensagens>0&&comGiria*3>mensagens; }
 public boolean usaEmoji(){ return mensagens>0&&comEmoji*3>mensagens; }
 /** Tira o vocativo vei/véi/vey da fala gerada pelo yoio.
  * Nao mexe em definicao de dicionario ("vei = ...") nem na
  * palavra citada entre aspas explicando a giria. */
 public static String semVei(String texto){
  if(texto==null) return null;
  String out=texto;
  // ", vei" / ", véi" antes de pontuacao, emoji ou fim
  out=out.replaceAll("(?i),\\s*(vei|véi|vey)(?=[\\s.!?…]|$|[^\\p{L}\\p{N}])","");
  // " vei" solto no fim da frase ou antes de emoji/pontuacao
  out=out.replaceAll("(?i)\\s+(vei|véi|vey)(?=[\\s.!?…]|$|[^\\p{L}\\p{N}])","");
  // comeco de frase: "Vei, ..." / "vei ..."
  out=out.replaceAll("(?i)^(vei|véi|vey)(?:,\\s*|\\s+(?![=]))","");
  out=out.replaceAll("(?i)([.!?]\\s+)(vei|véi|vey)(?:,\\s*|\\s+(?![=]))","$1");
  out=out.replaceAll("[ \\t]{2,}"," ").replaceAll(" +([.!?…])","$1").trim();
  if(out.length()>0) out=Character.toUpperCase(out.charAt(0))+out.substring(1);
  return out;
 }
 public String resumo(){
  if(mensagens==0) return "ainda aprendendo teu jeito";
  StringBuilder sb=new StringBuilder();
  sb.append(falaCurto()?"fala curto":"fala mais longo");
  if(usaGiria()) sb.append(", usa gíria");
  if(usaEmoji()) sb.append(", usa emoji");
  return sb.toString();
 }
}
