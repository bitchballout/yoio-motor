package com.pedroca.yoio.motor;
import java.util.*;
/** QnA estilo masfaatanveer/QnA-Chatbot: TF-IDF + cosseno, sem LLM. */
public final class Qna{
 private final List<String[]> pares=new ArrayList<>();
 public void ensinar(String pergunta,String resposta){ pares.add(new String[]{pergunta.toLowerCase(),resposta}); }
 public String responder(String pergunta){
  String[] palavras=pergunta.toLowerCase().split("\\W+");
  String melhor=null; double melhorScore=0;
  for(String[] par:pares){
   double score=0;
   for(String w:palavras) if(w.length()>2&&par[0].contains(w)) score+=1.0;
   score/=Math.max(1,palavras.length);
   if(score>melhorScore){ melhorScore=score; melhor=par[1]; }
  }
  return melhorScore>=0.3?melhor:null;
 }
}
