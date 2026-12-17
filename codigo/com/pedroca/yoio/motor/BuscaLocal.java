package com.pedroca.yoio.motor;
import java.util.*;
/** 12.3 Busca local com SQLite FTS5 (fallback FTS4/LIKE):
 * a logica/SQL mora aqui (testavel no harness com sqlite3),
 * quem executa no aparelho e o BancoLocal (Android SQLite).
 * Indexa as mensagens das conversas salvas; !busca-local
 * <termo> acha onde ja falaram disso, sem internet.
 * H2 nao entrou: SQLite ja vem no Android, sem jar extra. */
public final class BuscaLocal{
 /** 13.2: fonte de memoria buscavel. No aparelho e o BancoLocal
  * (SQLite FTS5/FTS4/LIKE); no harness, um indice simples. Cada
  * item e {autor, texto}. Apagar na tela de memoria tira do
  * indice, entao o que foi apagado nao volta como contexto. */
 public interface Fonte{
  java.util.List<String[]>buscar(String termo,int max);}
 public static final String SQL_DOCS=
  "CREATE TABLE IF NOT EXISTS docs("
  +"id INTEGER PRIMARY KEY AUTOINCREMENT, chat_id INTEGER,"
  +"autor TEXT, texto TEXT, ts INTEGER)";
 public static final String SQL_FTS5=
  "CREATE VIRTUAL TABLE IF NOT EXISTS docs_fts USING fts5("
  +"texto, chat_id UNINDEXED, autor UNINDEXED,"
  +" tokenize='unicode61 remove_diacritics 2')";
 public static final String SQL_FTS4=
  "CREATE VIRTUAL TABLE IF NOT EXISTS docs_fts USING fts4("
  +"texto, chat_id, autor, tokenize=unicode61)";
 /** Consulta MATCH segura: cada termo vira "termo"* (prefixo),
  * aspas escapadas — entrada do usuario nunca vira sintaxe FTS. */
 public static String montarConsultaFts(String termo){
  List<String> partes=new ArrayList<String>();
  for(String w:Normalizador.canonico(termo).split(" ")){
   if(w.length()<2)continue;
   partes.add("\""+w.replace("\"","")+"\"*");}
  return String.join(" ",partes);}
 /** Padrao LIKE do fallback, com % e _ escapados. */
 public static String montarLike(String termo){
  String t=Normalizador.canonico(termo).trim();
  return "%"+t.replace("\\","\\\\").replace("%","\\%")
   .replace("_","\\_")+"%";}
 /** Trecho em volta do termo pra mostrar no resultado. */
 public static String trecho(String texto,String termo,int max){
  if(texto==null)return "";
  String limpo=texto.replaceAll("\\s+"," ").trim();
  if(limpo.length()<=max)return limpo;
  String alvo=Normalizador.canonico(termo).split(" ")[0];
  int i=Normalizador.canonico(limpo).indexOf(alvo);
  if(i<0)i=0;
  int ini=Math.max(0,i-max/3);
  int fim=Math.min(limpo.length(),ini+max);
  return (ini>0?"…":"")+limpo.substring(ini,fim).trim()
   +(fim<limpo.length()?"…":"");}
 private BuscaLocal(){}}
