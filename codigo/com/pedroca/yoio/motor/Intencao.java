package com.pedroca.yoio.motor;
/** Classificador de intenção por regra: decide o tipo antes de pesquisar. */
public final class Intencao{
 public enum Tipo{QUEM,O_QUE,QUANDO,ONDE,PORQUE,COMO,QUAL,QUANTOS,COMANDO,CONVERSA,PESSOAL,FOLLOWUP}
 public static Tipo classificar(String raw){
  String t=Normalizador.canonico(raw);
  if(t.matches("^(dados|pypi|docs|npm|github|pesquisa|busca|procura)\\b.*"))return Tipo.COMANDO;
  if(t.startsWith("quem "))return Tipo.QUEM;
  if(t.startsWith("quando "))return Tipo.QUANDO;
  if(t.startsWith("onde "))return Tipo.ONDE;
  if(t.startsWith("porque ")||t.startsWith("por que "))return Tipo.PORQUE;
  if(t.startsWith("como "))return Tipo.COMO;
  if(t.startsWith("qual ")||t.startsWith("quais "))return Tipo.QUAL;
  if(t.startsWith("quantos ")||t.startsWith("quantas "))return Tipo.QUANTOS;
  if(t.startsWith("o que "))return Tipo.O_QUE;
  // frase pessoal ("eu estou pensando em criar uma lore") e conversa,
  // nao consulta: pesquisar isso devolve pagina aleatoria, o erro chato
  if(t.contains("pensando em")||t.startsWith("eu estou ")||t.startsWith("eu vou ")
     ||t.startsWith("eu quero ")||t.startsWith("meu nome"))return Tipo.PESSOAL;
  if(t.matches("mais|continua|porque|por que|e ele|e ela|e isso|como assim"))return Tipo.FOLLOWUP;
  return Tipo.CONVERSA;}
 private Intencao(){}}
