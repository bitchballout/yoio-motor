package com.pedroca.yoio.motor;
import java.util.*;
/**
 * YIO-2: estado de dialogo por regra (slots).
 * Guarda entidade/tema/ultima pergunta entre turnos e resolve
 * pronome ("e ela?", "quando ela morreu?") trocando pelo nome
 * guardado, em vez de pesquisar "ela" solto e trazer outra pessoa.
 * Correcao ("nao, a outra") limpa o slot em vez de insistir.
 * 10.5: resolve tambem isso/disso/nisso e dela/dele viram
 * "de <entidade>"; frase com entidade nova propria nao e
 * reescrita; o slot serializa pra persistir entre aberturas.
 */
public final class EstadoDialogo{
 private String entidade=null, tema=null, ultimaPergunta=null;
 private int turnosSemEntidade=0;

 public void observar(String frase){
  if(frase==null)return;
  String t=Normalizador.canonico(frase);
  if(t.startsWith("nao a outra")||t.equals("a outra")||t.startsWith("outra pessoa")
     ||t.startsWith("troca de assunto")||t.startsWith("muda de assunto")){
   entidade=null;tema=null;return;}
  String e=Entidade.principal(frase);
  if(e!=null){entidade=e;turnosSemEntidade=0;}
  // follow-up com pronome fala da entidade: nao esfria o slot
  else if(t.matches(".*\\b(ela|ele|dela|dele|isso|disso|nisso)\\b.*"))
   turnosSemEntidade=0;
  else if(++turnosSemEntidade>10)entidade=null;
  ultimaPergunta=frase;}

 public String entidade(){return entidade;}
 public String ultimaPergunta(){return ultimaPergunta;}
 public void definirTema(String tema){this.tema=tema;}
 public String tema(){return tema;}
 /** Entidade vinda de fora (topico da pesquisa, nome minusculo). */
 public void definirEntidade(String e){
  if(e!=null&&e.trim().length()>=2){entidade=e.trim();turnosSemEntidade=0;}}
 public void limpar(){entidade=null;tema=null;ultimaPergunta=null;turnosSemEntidade=0;}

 /** A frase ja traz nome proprio diferente do slot? Entao e outro assunto. */
 private boolean temEntidadePropria(String frase){
  for(String e:Entidade.extrair(frase)){
   String a=Normalizador.canonico(e), b=Normalizador.canonico(entidade);
   if(!a.equals(b)&&!a.contains(b)&&!b.contains(a))return true;}
  return false;}

 /**
  * Troca pronome pela entidade guardada. Sem entidade, devolve a
  * frase como veio (nao inventa referente).
  */
 public String resolverPronome(String frase){
  if(frase==null||entidade==null)return frase;
  String t=Normalizador.canonico(frase);
  if(!t.matches(".*\\b(ela|ele|dela|dele|isso|disso|nisso)\\b.*"))return frase;
  if(temEntidadePropria(frase))return frase;
  String ent=java.util.regex.Matcher.quoteReplacement(entidade);
  t=t.replaceAll("\\b(dela|dele|disso|nisso)\\b","de "+ent);
  t=t.replaceAll("\\b(ela|ele|isso)\\b",ent);
  return t;}

 /** Slot vira texto pra persistir entre aberturas do app. */
 public String serializar(){
  StringBuilder sb=new StringBuilder();
  if(entidade!=null)sb.append("S\tentidade\t").append(limpar(entidade)).append("\n");
  if(tema!=null)sb.append("S\ttema\t").append(limpar(tema)).append("\n");
  if(ultimaPergunta!=null)
   sb.append("S\tpergunta\t").append(limpar(ultimaPergunta)).append("\n");
  sb.append("S\tturnos\t").append(turnosSemEntidade).append("\n");
  return sb.toString();}

 public void desserializar(String dados){
  if(dados==null)return;
  for(String linha:dados.split("\n")){
   String[] p=linha.split("\t",3);
   if(p.length<3||!p[0].equals("S"))continue;
   if(p[1].equals("entidade"))entidade=p[2];
   else if(p[1].equals("tema"))tema=p[2];
   else if(p[1].equals("pergunta"))ultimaPergunta=p[2];
   else if(p[1].equals("turnos")){
    try{turnosSemEntidade=Integer.parseInt(p[2]);}
    catch(NumberFormatException ignored){}}}}

 private static String limpar(String s){
  return s.replace("\t"," ").replace("\n"," ");}
}
