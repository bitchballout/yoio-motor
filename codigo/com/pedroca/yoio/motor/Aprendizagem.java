package com.pedroca.yoio.motor;
/** Aprendizagem: aprende com correção, repetição e pesquisa. */
public final class Aprendizagem{
 private int correcoes=0;
 public void corrigiu(){ correcoes++; }
 public int correcoes(){ return correcoes; }
 public String nivel(){
  if(correcoes>50) return "aprendendo rápido";
  if(correcoes>10) return "aprendendo";
  return "começando a aprender";
 }
}
