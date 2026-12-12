package com.pedroca.yoio.motor;
import java.util.*;
/**
 * YIO-2: negacao com escopo, sem IA.
 * "nao estou triste" nao e tristeza; "nao gostei" e irritacao.
 * Regra classica: marcador (nao/nunca/nem/sem) inverte o que vem
 * nas proximas 3 palavras, ate uma conjuncao adversativa (mas).
 */
public final class Negacao{
 private static final Set<String> MARCADORES=new HashSet<String>(
  Arrays.asList("nao","nunca","nem","jamais","sem"));
 /** A palavra-alvo esta negada na frase? */
 public static boolean negada(String frase,String alvo){
  List<String> toks=Normalizador.tokens(frase);
  String a=Normalizador.canonico(alvo);
  for(int i=0;i<toks.size();i++){
   if(!toks.get(i).equals(a))continue;
   for(int j=Math.max(0,i-3);j<i;j++){
    if(toks.get(j).equals("mas"))break;
    if(MARCADORES.contains(toks.get(j)))return true;}}
  return false;}
 /** Frase tem negacao antes de alguma destas palavras? */
 public static boolean algumaNegada(String frase,String... alvos){
  for(String a:alvos)if(negada(frase,a))return true;
  return false;}
 private Negacao(){}}
