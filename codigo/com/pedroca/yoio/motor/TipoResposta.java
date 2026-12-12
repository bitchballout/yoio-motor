package com.pedroca.yoio.motor;
/**
 * YIO-2: tipo de resposta esperado (Expected Answer Type).
 * "quando" pede data, "quantos" pede numero, "onde" pede lugar:
 * trecho sem esse tipo de pista perde ponto na escolha, em vez de
 * responder pergunta de data com texto generico sobre a pessoa.
 */
public final class TipoResposta{
 public enum Tipo{PESSOA,DATA,LUGAR,NUMERO,DEFINICAO,MOTIVO,METODO,GERAL}
 public static Tipo esperado(String pergunta){
  String t=Normalizador.canonico(pergunta);
  if(t.startsWith("quando")||t.contains("que ano")||t.contains("que dia"))return Tipo.DATA;
  if(t.startsWith("quantos")||t.startsWith("quantas")||t.contains("quanto custa"))return Tipo.NUMERO;
  if(t.startsWith("onde"))return Tipo.LUGAR;
  if(t.startsWith("quem"))return Tipo.PESSOA;
  if(t.startsWith("porque")||t.startsWith("por que"))return Tipo.MOTIVO;
  if(t.startsWith("como"))return Tipo.METODO;
  if(t.startsWith("o que e")||t.startsWith("significado"))return Tipo.DEFINICAO;
  return Tipo.GERAL;}
 /** Trecho tem pista do tipo esperado? */
 public static boolean combina(Tipo tipo,String trecho){
  if(trecho==null)return false;
  String t=Normalizador.canonico(trecho);
  switch(tipo){
   case DATA:return t.matches(".*\\b(1[0-9]{3}|20[0-9]{2})\\b.*")
     ||t.contains("janeiro")||t.contains("fevereiro")||t.contains("marco")
     ||t.contains("abril")||t.contains("maio")||t.contains("junho")
     ||t.contains("julho")||t.contains("agosto")||t.contains("setembro")
     ||t.contains("outubro")||t.contains("novembro")||t.contains("dezembro");
   case NUMERO:return t.matches(".*[0-9].*");
   case LUGAR:return t.contains(" em ")||t.contains("cidade")||t.contains("pais")
     ||t.contains("brasil")||t.contains("rua")||t.contains("estado");
   case PESSOA:return !Entidade.extrair(trecho).isEmpty()
     ||t.contains("cantora")||t.contains("cantor")||t.contains("artista")
     ||t.contains("produtora")||t.contains("produtor");
   default:return true;}}
 private TipoResposta(){}}
