package com.pedroca.yoio.motor;
/** Leitura simples de sentimento para responder no tom certo. */
public final class Sentimento{
 public enum Tom{TRISTE,CANSADO,ANSIOSO,FELIZ,IRRITADO,NEUTRO}
 public static Tom ler(String raw){String t=Normalizador.canonico(raw);
  if((t.contains("triste")&&!Negacao.negada(raw,"triste"))||t.contains("estou mal"))return Tom.TRISTE;
  if(t.contains("cansado")&&!Negacao.negada(raw,"cansado")||t.contains("exausto"))return Tom.CANSADO;
  if(t.contains("ansioso")&&!Negacao.negada(raw,"ansioso")||t.contains("nervoso"))return Tom.ANSIOSO;
  if(t.contains("amei")||t.contains("adorei")||t.contains("feliz")&&!Negacao.negada(raw,"feliz"))return Tom.FELIZ;
  if(t.contains("odiei")||t.contains("nao gostei")||t.contains("aff"))return Tom.IRRITADO;
  return Tom.NEUTRO;}
 public static String responder(Tom tom){
  switch(tom){
   case TRISTE:return "quer me contar o que pegou? fico aqui.";
   case CANSADO:return "descansa um pouco. eu guardo o assunto pra depois.";
   case ANSIOSO:return "respira comigo: inspira, segura, solta devagar. quer falar do que é?";
   case FELIZ:return "sabia que você ia gostar.";
   case IRRITADO:return "justo. o que pegou mais: o assunto ou o jeito?";
   default:return null;}}
 private Sentimento(){}}
