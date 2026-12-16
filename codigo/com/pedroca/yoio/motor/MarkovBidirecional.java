package com.pedroca.yoio.motor;
import java.util.*;
/**
 * YIO-3 etapa 3 (Escrita): Markov bidirecional. Aprende as
 * transicoes pra frente E pra tras do corpus; dado um ancora
 * (o tema da ideia), cresce a frase pros dois lados a partir
 * dele, em vez de so continuar do comeco. E o preenchimento
 * livre que acompanha o realizador pt no pipeline.
 */
public final class MarkovBidirecional{
 private final Map<String,List<String>>frente=
  new HashMap<String,List<String>>();
 private final Map<String,List<String>>tras=
  new HashMap<String,List<String>>();
 private final Random random=new Random();
 public void aprender(String frase){
  if(frase==null)return;
  List<String>w=Normalizador.tokens(frase);
  for(int i=0;i+1<w.size();i++){
   add(frente,w.get(i),w.get(i+1));
   add(tras,w.get(i+1),w.get(i));}}
 public void aprenderTexto(String texto){
  if(texto==null)return;
  for(String f:texto.split("[.!?\\n]"))aprender(f);}
 private void add(Map<String,List<String>>m,String a,String b){
  List<String>l=m.get(a);
  if(l==null){l=new ArrayList<String>();m.put(a,l);}
  if(l.size()<200)l.add(b);}
 /** Cresce ao redor do ancora: ate maxCadaLado palavras por lado. */
 public String gerarAoRedor(String ancora,int maxCadaLado){
  if(ancora==null)return null;
  String a=Normalizador.canonico(ancora).split(" ")[0];
  if(!frente.containsKey(a)&&!tras.containsKey(a))return null;
  LinkedList<String>frase=new LinkedList<String>();
  frase.add(a);
  String atual=a;
  for(int i=0;i<maxCadaLado;i++){
   List<String>prox=frente.get(atual);
   if(prox==null||prox.isEmpty())break;
   atual=prox.get(random.nextInt(prox.size()));
   if(frase.contains(atual))break;
   frase.addLast(atual);}
  atual=a;
  for(int i=0;i<maxCadaLado;i++){
   List<String>ant=tras.get(atual);
   if(ant==null||ant.isEmpty())break;
   atual=ant.get(random.nextInt(ant.size()));
   if(frase.contains(atual))break;
   frase.addFirst(atual);}
  if(frase.size()<3)return null;
  return String.join(" ",frase);}
 public int tamanho(){return frente.size();}}
