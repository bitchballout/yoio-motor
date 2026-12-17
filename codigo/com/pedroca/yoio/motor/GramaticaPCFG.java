package com.pedroca.yoio.motor;
import java.util.*;
/**
 * YIO-3 etapa 2 (Esqueleto): gramatica gerativa probabilistica
 * (PCFG) de verdade, pequena e legivel. Cada producao S -> ...
 * tem probabilidade; sortear estrutura e amostrar dessa
 * distribuicao. O esqueleto sorteado e preenchido depois pelo
 * realizador pt (etapa 3) com tema + relacao da ideia.
 */
public final class GramaticaPCFG{
 public static final class Estrutura{
  public final String[]slots;public final double prob;
  Estrutura(double p,String...s){prob=p;slots=s;}
  public String descrever(){
   StringBuilder sb=new StringBuilder("S ->");
   for(String s:slots)sb.append(" [").append(s).append("]");
   return sb.toString();}}
 // Probabilidades somam 1.0
 public static final Estrutura[]PRODUCOES={
  new Estrutura(0.30,"PRON","VERB","NOUN","PREP","VERB_INF"),
  new Estrutura(0.20,"NOUN","PRON_OBJ","VERB","PREP","VERB_INF"),
  new Estrutura(0.15,"PREP","VERB_INF","NOUN","VERB"),
  new Estrutura(0.15,"PRON","VERB","NOUN","CONJ","VERB","VERB_INF"),
  new Estrutura(0.10,"SEM","NOUN","PRON","NEG","VERB_REL"),
  new Estrutura(0.10,"PRON","VERB","NOUN","ADV")};
 /** 13.2: esqueleto de opiniao (soma 1.0): avaliacao + motivo
  * ligado a relacao da ideia, sorteado igual ao resto. */
 public static final Estrutura[]PRODUCOES_OPINIAO={
  new Estrutura(0.35,"PRON","VERB_OPINIAO","NOUN","ADJ","CONJ","VERB_REL"),
  new Estrutura(0.25,"NOUN","VERB_SER","ADJ","CONJ","VERB_REL"),
  new Estrutura(0.20,"PRON","VERB_OPINIAO","NOUN","ADJ"),
  new Estrutura(0.20,"NOUN","PRON_OBJ","VERB","PREP","VERB_INF","ADJ")};
 private final Random random;
 public GramaticaPCFG(){this(new Random());}
 public GramaticaPCFG(long semente){this(new Random(semente));}
 private GramaticaPCFG(Random r){random=r;}
 /** Amostra uma estrutura pela distribuicao da PCFG. */
 public Estrutura sortear(){
  double x=random.nextDouble(),acc=0;
  for(Estrutura e:PRODUCOES){acc+=e.prob;if(x<acc)return e;}
  return PRODUCOES[0];}
 /** Amostra estrutura de opiniao pela distribuicao. */
 public Estrutura sortearOpiniao(){
  double x=random.nextDouble(),acc=0;
  for(Estrutura e:PRODUCOES_OPINIAO){acc+=e.prob;if(x<acc)return e;}
  return PRODUCOES_OPINIAO[0];}
 /** Estruturas em ordem de probabilidade (pra variantes distintas). */
 public List<Estrutura>ordenadas(){
  List<Estrutura>out=new ArrayList<Estrutura>(Arrays.asList(PRODUCOES));
  Collections.sort(out,new Comparator<Estrutura>(){
   public int compare(Estrutura a,Estrutura b){
    return Double.compare(b.prob,a.prob);}});
  return out;}}
