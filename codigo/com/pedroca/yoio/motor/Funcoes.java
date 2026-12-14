package com.pedroca.yoio.motor;
/** Lista viva de funções/comandos do yoio. */
public final class Funcoes{
 public static String listar(){
  return "Funções do yoio:\n"
   +"• dados <tema> — IBGE\n• pypi <pacote> — Python\n"
   +"• docs <tema> — documentação MDN\n• npm <pacote> · github <repo>\n"
   +"• significado de <palavra> · como se fala <palavra>\n"
   +"• !leitura <frase> — entidade, negação, tempo, número e rota\n"
   +"• !radical <palavra> — stemming pt-BR · !tfidf <frase> — frases parecidas\n"
   +"• !bayes <frase> — rota por Naive Bayes · !hmm <frase> — classes por HMM/Viterbi\n"
   +"• !bm25 <frase> — frases guardadas mais relevantes\n"
   +"• corrige: pergunta = resposta certa\n"
   +"• wifi — painel de rede · socorro — emergência 192\n"
   +"• ocorridos — registro do que aconteceu\n"
   +"• !zoar <tema> — paródia rotulada";
 }
 private Funcoes(){}
}
