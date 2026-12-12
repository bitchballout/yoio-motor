package com.pedroca.yoio.motor;
import java.util.*;
/**
 * YIO-2: estado de dialogo por regra (slots).
 * Guarda entidade/tema/ultima pergunta entre turnos e resolve
 * pronome ("e ela?", "quando ela morreu?") trocando pelo nome
 * guardado, em vez de pesquisar "ela" solto e trazer outra pessoa.
 * Correcao ("nao, a outra") limpa o slot em vez de insistir.
 */
public final class EstadoDialogo{
 private String entidade=null, tema=null, ultimaPergunta=null;
 private int turnosSemEntidade=0;

 public void observar(String frase){
  if(frase==null)return;
  String t=Normalizador.canonico(frase);
  if(t.startsWith("nao a outra")||t.equals("a outra")||t.startsWith("outra pessoa")){
   entidade=null;return;}
  String e=Entidade.principal(frase);
  if(e!=null){entidade=e;turnosSemEntidade=0;}
  else if(++turnosSemEntidade>10)entidade=null;
  ultimaPergunta=frase;}

 public String entidade(){return entidade;}
 public String ultimaPergunta(){return ultimaPergunta;}
 public void definirTema(String tema){this.tema=tema;}
 public String tema(){return tema;}

 /**
  * Troca pronome pela entidade guardada. Sem entidade, devolve a
  * frase como veio (nao inventa referente).
  */
 public String resolverPronome(String frase){
  if(frase==null||entidade==null)return frase;
  String t=Normalizador.canonico(frase);
  if(!(t.contains(" ela")||t.contains(" ele")||t.startsWith("ela ")
       ||t.startsWith("ele ")||t.contains(" dela")||t.contains(" dele")))
   return frase;
  return t.replaceAll("\\b(ela|ele|dela|dele)\\b",entidade);}
}
