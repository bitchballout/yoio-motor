package com.pedroca.yoio.motor;
import java.util.*;
/**
 * YIO-2: padrao estilo AIML/ELIZA, sem resposta pronta de conteudo.
 * Categoria = padrao com * (captura) -> modelo com {1}.
 * Reducao (srai): varias formas de dizer a mesma coisa caem numa
 * regra so ("me chamo X" -> "meu nome e X"), entao nao precisa
 * duplicar regra pra cada jeito de falar. Padrao mais especifico
 * (menos wildcard) ganha do generico.
 */
public final class Padrao{
 private static final class Regra{
  final String[] partes;final String modelo;final int wildcards;
  Regra(String padrao,String modelo){
   this.partes=partesDe(padrao);
   this.modelo=modelo;int w=0;for(String p:partes)if(p.equals("*"))w++;
   this.wildcards=w;}}
 private final List<Regra> regras=new ArrayList<Regra>();
 private final List<String[]> reducoes=new ArrayList<String[]>();

 public void ensinar(String padrao,String modelo){regras.add(new Regra(padrao,modelo));}
 /** de: padrao com * ; para: frase canonica com {1} no lugar da captura. */
 public void reduzir(String de,String para){reducoes.add(new String[]{de,para});}

 /** Aplica reducoes ate estabilizar (max 5, sem loop infinito). */
 public String normalizar(String frase){
  String atual=Normalizador.canonico(frase);
  for(int passo=0;passo<5;passo++){
   String proxima=atual;
   for(String[] r:reducoes){
    String cap=capturar(r[0],atual);
    if(cap!=null){proxima=r[1].replace("{1}",cap);break;}}
   if(proxima.equals(atual))break;
   atual=proxima;}
  return atual;}

 /** Resposta do padrao que casa, ou null. */
 public String responder(String frase){
  String t=normalizar(frase);
  Regra melhor=null;String captura=null;
  for(Regra r:regras){
   String cap=capturar(String.join(" ",r.partes),t);
   if(cap==null&&!casaSemCaptura(r,t))continue;
   if(melhor==null||r.partes.length-r.wildcards>melhor.partes.length-melhor.wildcards){melhor=r;captura=cap;}}
  if(melhor==null)return null;
  return melhor.modelo.replace("{1}",captura==null?"":captura);}

 static String[] partesDe(String padrao){
  String[] bruto=padrao.replace("*"," * ").trim().split("\\s+");
  for(int i=0;i<bruto.length;i++)
   if(!bruto[i].equals("*"))bruto[i]=Normalizador.canonico(bruto[i]);
  return bruto;}
 private boolean casaSemCaptura(Regra r,String t){
  return r.wildcards==0&&String.join(" ",r.partes).equals(t);}

 /** Captura do * (um so por padrao), ou null se nao casa. */
 static String capturar(String padrao,String frase){
  String[] p=partesDe(padrao);
  List<String> f=Arrays.asList(Normalizador.canonico(frase).split(" "));
  int star=-1;for(int i=0;i<p.length;i++)if(p[i].equals("*"))star=i;
  if(star<0)return null;
  if(f.size()<p.length-1)return null;
  for(int i=0;i<star;i++)if(!p[i].equals(f.get(i)))return null;
  int depois=p.length-star-1;
  for(int i=0;i<depois;i++)
   if(!p[star+1+i].equals(f.get(f.size()-depois+i)))return null;
  StringBuilder sb=new StringBuilder();
  for(int i=star;i<f.size()-depois;i++){
   if(sb.length()>0)sb.append(' ');sb.append(f.get(i));}
  return sb.length()==0?null:sb.toString();}
}
