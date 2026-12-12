package com.pedroca.yoio.motor;
import java.util.*;
/**
 * YIO-2: avaliacao do motor com numeros, nao achismo.
 * Roda pares pergunta->resposta esperada e mede acerto, recusa
 * correta (null = pesquisar, nao chutar) e MRR do QnA.
 */
public final class Avaliacao{
 public static final class Resultado{
  public int total,acertos,recusasCertas,chutes;
  public double precisao(){return total==0?0:(double)acertos/total;}
  public String resumo(){return "total="+total+" acertos="+acertos
   +" recusasCertas="+recusasCertas+" chutes="+chutes
   +" precisao="+String.format(Locale.US,"%.2f",precisao());}}
 /** casos: {pergunta, respostaEsperadaOuNullPraPesquisar} */
 public static Resultado avaliarQna(Qna qna,String[][] casos){
  Resultado r=new Resultado();
  for(String[] c:casos){
   r.total++;
   String resp=qna.responder(c[0]);
   if(c[1]==null){if(resp==null)r.recusasCertas++;else r.chutes++;}
   else if(c[1].equals(resp))r.acertos++;
   else if(resp!=null)r.chutes++;}
  return r;}
 private Avaliacao(){}}
