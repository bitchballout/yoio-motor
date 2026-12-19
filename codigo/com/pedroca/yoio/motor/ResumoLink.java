package com.pedroca.yoio.motor;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Microlink (api.microlink.io): metadados e screenshot de pagina
 * publica, sem chave, sem login, sem pagar. 13.18: link mandado
 * na conversa vira card de previa (titulo, descricao, imagem e
 * print da pagina) e pedido de print de site mostra a imagem
 * real da pagina. Aqui fica so a logica pura (URL da API,
 * deteccao de link/print); a chamada HTTP e o card moram no app
 * e no site, com cache por URL e timeout curto pra nao travar
 * nem estourar o limite gratuito.
 */
public final class ResumoLink{

 /** URL da API. screenshot=true pede tambem o print da pagina. */
 public static String api(String url,boolean screenshot){
  String u=url==null?"":url.trim();
  StringBuilder sb=new StringBuilder("https://api.microlink.io/?url=");
  try{ sb.append(URLEncoder.encode(u,"UTF-8")); }
  catch(UnsupportedEncodingException e){ sb.append(u); }
  if(screenshot) sb.append("&screenshot=true");
  return sb.toString();}

 public static String api(String url){ return api(url,false); }

 private static final Pattern LINK=Pattern.compile(
  "(?i)(https?://[^\\s]+|www\\.[^\\s]+)");

 public static boolean ehLink(String texto){
  return texto!=null&&LINK.matcher(texto).find();}

 /** Primeiro link http/www do texto, sem pontuacao final, ou "". */
 public static String extrairLink(String texto){
  if(texto==null)return "";
  Matcher m=LINK.matcher(texto);
  if(!m.find())return "";
  return m.group(1).replaceAll("[?!.,;:)\"]+$","");}

 /**
  * Mensagem que e basicamente so o link (com no maximo um
  * "olha isso" curto em volta): vira previa, nao leitura longa.
  */
 public static boolean ehSoLink(String texto){
  String link=extrairLink(texto);
  if(link.length()==0)return false;
  String resto=texto.replace(link," ")
   .toLowerCase(Locale.US)
   .replaceAll("[^a-z ]"," ").replaceAll("\\s+"," ").trim();
  if(resto.length()==0)return true;
  return resto.matches(
   "(olha|ve|veja|olha isso|ve isso|olha esse|olha essa|"
   +"esse|essa|isso|aqui|link|site|pagina|preview|microlink|"
   +"o que e isso|que isso|que site e esse|que link e esse|"
   +"explica esse link|explica esse site|resumo do link|"
   +"resumo do site|metadados)( de| do| da)?");}

 /**
  * Pedido de print/screenshot de site ou pagina. "print"
  * sozinho nao conta (pode ser print que a pessoa mandou);
  * precisa mirar site/pagina/link ou trazer o link/dominio.
  */
 public static boolean ehPedidoPrint(String texto){
  if(texto==null)return false;
  String t=texto.toLowerCase(Locale.US)
   .replaceAll("[áàâã]","a").replaceAll("[éèê]","e")
   .replaceAll("[íìî]","i").replaceAll("[óòôõ]","o")
   .replaceAll("[úùû]","u").replace("ç","c");
  boolean palavra=Pattern.compile(
   "\\b(print|screenshot|captura de tela|foto da tela)\\b")
   .matcher(t).find();
  if(!palavra)return false;
  boolean alvo=Pattern.compile(
   "\\b(site|pagina|link|url|home|homepage)\\b").matcher(t).find()
   ||ehLink(texto)
   ||Pattern.compile("\\b[a-z0-9][a-z0-9\\-]*\\.[a-z]{2,}\\b")
     .matcher(t).find();
  return alvo;}

 /** Previa/print de link nao e acao externa: nunca nega. */
 public static boolean ehPreviaDeLink(String texto){
  return ehSoLink(texto)||ehPedidoPrint(texto);}

 private ResumoLink(){}
}
