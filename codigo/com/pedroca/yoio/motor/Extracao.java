package com.pedroca.yoio.motor;
import java.util.*;
import java.util.regex.*;
/**
 * YIO-2: extracao de resposta curta (span) do trecho da fonte.
 * Tecnica classica de QA extrativo, sem IA: o TipoResposta diz o que
 * a pergunta pede (data/numero/lugar/pessoa) e aqui a gente recorta
 * so esse pedaco do trecho, em vez de despejar o paragrafo inteiro.
 * Regra de ouro: o recorte tem que existir literal no trecho.
 * Sem pista do tipo pedido, devolve null = nao achou, nunca chuta
 * (ano solto nao vira "quantos anos", nome da pergunta nao vira
 * resposta de "quem").
 */
public final class Extracao{
 private static final String MES="(janeiro|fevereiro|mar[cç]o|abril|maio|junho|"
  +"julho|agosto|setembro|outubro|novembro|dezembro)";
 private static final Pattern DATA_CHEIA=Pattern.compile(
  "\\b\\d{1,2} de "+MES+" de (1[0-9]{3}|20[0-9]{2})\\b",Pattern.CASE_INSENSITIVE);
 private static final Pattern MES_ANO=Pattern.compile(
  "\\b"+MES+" de (1[0-9]{3}|20[0-9]{2})\\b",Pattern.CASE_INSENSITIVE);
 private static final Pattern ANO=Pattern.compile("\\b(1[0-9]{3}|20[0-9]{2})\\b");
 private static final Pattern PRECO=Pattern.compile("R\\$\\s*[0-9][0-9.,]*");
 private static final Pattern LUGAR=Pattern.compile(
  "\\b(?:em|no|na|nos|nas)\\s+([A-ZÀ-Þ][\\p{L}'-]+"
  +"(?:\\s+(?:de|do|da|dos|das)\\s+[A-ZÀ-Þ][\\p{L}'-]+|\\s+[A-ZÀ-Þ][\\p{L}'-]+)*)");

 /** Recorte exato do trecho que responde a pergunta, ou null. */
 public static String extrair(String pergunta,String trecho){
  if(pergunta==null||trecho==null)return null;
  String p=Normalizador.canonico(pergunta);
  switch(TipoResposta.esperado(pergunta)){
   case DATA:{
    String d=primeiro(DATA_CHEIA,trecho);
    if(d==null)d=primeiro(MES_ANO,trecho);
    if(d==null)d=primeiro(ANO,trecho);
    return d;}
   case NUMERO:{
    if(p.contains("custa")||p.contains("preco")){
     String preco=primeiro(PRECO,trecho);
     if(preco!=null)return preco;}
    // unidade pedida na pergunta manda: "quantos anos" so aceita "N anos"
    for(String unidade:new String[]{"anos","meses","dias","horas","reais",
        "seguidores","musicas","albuns","pessoas"}){
     if(p.contains(unidade)){
      return primeiro(Pattern.compile(
       "\\b[0-9][0-9.,]*\\s+"+unidade+"\\b",Pattern.CASE_INSENSITIVE),trecho);}}
    // sem unidade: numero que nao seja ano (ano nao e contagem)
    Matcher m=Pattern.compile("\\b[0-9][0-9.,]*\\b").matcher(trecho);
    while(m.find()){
     if(!ANO.matcher(m.group()).matches())return m.group();}
    return null;}
   case LUGAR:{
    Matcher m=LUGAR.matcher(trecho);
    while(m.find()){
     String lugar=m.group(1);
     // mes com maiuscula no comeco de frase nao e lugar
     if(!Normalizador.canonico(lugar).matches(MES.replace("[cç]","c")))
      return lugar;}
    return null;}
   case PESSOA:{
    for(String nome:Entidade.extrair(trecho)){
     // a entidade da propria pergunta nao responde "quem"
     if(!p.contains(Normalizador.canonico(nome)))return nome;}
    return null;}
   default:return null;}}

 /** Tenta os trechos ja ranqueados pelas Fontes; null se nenhum recorta. */
 public static String responderCurto(String pergunta,List<String> trechos){
  for(String t:Fontes.escolher(pergunta,trechos,3)){
   String r=extrair(pergunta,t);
   if(r!=null)return r;}
  return null;}

 private static String primeiro(Pattern padrao,String texto){
  Matcher m=padrao.matcher(texto);
  return m.find()?m.group():null;}
 private Extracao(){}}
