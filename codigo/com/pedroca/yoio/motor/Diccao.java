package com.pedroca.yoio.motor;
/** Dicção: como se fala, como se escreve, sílabas e pronúncia guiada. */
public final class Diccao{
 public static String silabas(String palavra){
  String p=Normalizador.canonico(palavra).replace(" ","");
  if(p.length()==0) return "";
  StringBuilder sb=new StringBuilder();
  for(int i=0;i<p.length();i++){
   char c=p.charAt(i); sb.append(c);
   boolean vogal="aeiou".indexOf(c)>=0;
   if(vogal&&i+1<p.length()&&"aeiou".indexOf(p.charAt(i+1))<0
      &&i+2<p.length()&&"aeiou".indexOf(p.charAt(i+2))>=0) sb.append('-');
  }
  return sb.toString();
 }
 public static String explicar(String palavra){
  String p=palavra==null?"":palavra.trim();
  return p+" se fala assim: "+silabas(p)+". Escreve: "+p.toLowerCase()+".";
 }
 private Diccao(){}
}
