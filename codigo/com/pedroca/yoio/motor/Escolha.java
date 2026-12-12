package com.pedroca.yoio.motor;
import java.util.*;
/** "X ou Y": escolhe usando os gostos guardados, senão decide estável. */
public final class Escolha{
 public static String escolher(String raw,Collection<String>gostos){
  String t=Normalizador.canonico(raw);
  int i=t.indexOf(" ou ");if(i<0)return null;
  String a=t.substring(0,i).trim(),b=t.substring(i+4).trim();
  if(a.length()<2||b.length()<2)return null;
  for(String g:gostos){String gl=Normalizador.canonico(g);
   if(gl.contains(a))return a+", porque combina com o que você já me contou que gosta.";
   if(gl.contains(b))return b+", porque combina com o que você já me contou que gosta.";}
  String vencedor=Math.abs((a+b).hashCode())%2==0?a:b;
  return vencedor+". sem pensar muito: "+a+" é mais direto, "+b+" é mais diferente.";}
 private Escolha(){}}
