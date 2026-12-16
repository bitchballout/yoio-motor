package com.pedroca.yoio.motor;
/** Tecnologia do yoio, explicada sem enrolação. */
public final class Tecnologia{
 public static String descrever(){
  return "Tecnologia do yoio: Android nativo em Java, motor YIO-2 de regras "
   +"(sem IA): leitura de frase (letra alongada, flexão, entidade, negação, "
   +"tempo e número), classificador pesquisar/conversar/palavra, tabu de "
   +"blocos tipo Scratch etiquetados por HMM+Viterbi, Naive Bayes "
   +"desempatando a rota pesquisar/conversar, BM25 e TF-IDF com radical "
   +"(stemming) e bigrama, "
   +"Markov n-gram interpolado (4/3/2/1) e Markovify locais, dicionário de 261.956 "
   +"palavras numa Trie (prefixo compartilhado) com corretor de digitação "
   +"(Levenshtein podado na árvore + Jaro-Winkler) antes do Wikcionário, "
   +"resumo TextRank+MMR com radical e palavras-chave, memória local, "
   +"POS Tagger Apache OpenNLP com modelo portugues (tags UD mapeadas "
   +"pros blocos), busca local nas conversas com SQLite FTS5, HTML da "
   +"pesquisa parseado com JSoup, "
   +"pesquisa lida por dentro com fonte, APIs sem "
   +"chave, offline com cache e login só por username.";
 }
 private Tecnologia(){}
}
