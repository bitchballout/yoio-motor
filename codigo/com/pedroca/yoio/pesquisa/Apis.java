package com.pedroca.yoio.pesquisa;
/**
 * APIs sem chave do motor YIO-2.
 * Cada método devolve a URL; buscar() faz o GET de verdade.
 */
public final class Apis{
 public static String wikipedia(String termo){
  return "https://pt.wikipedia.org/api/rest_v1/page/summary/"+Http.enc(termo.replace(' ','_'));}
 public static String wikipediaEn(String termo){
  return "https://en.wikipedia.org/api/rest_v1/page/summary/"+Http.enc(termo.replace(' ','_'));}
 public static String duckduckgo(String termo){
  return "https://api.duckduckgo.com/?q="+Http.enc(termo)+"&format=json&no_html=1";}
 public static String clima(double lat,double lon){
  return "https://api.open-meteo.com/v1/forecast?latitude="+lat+"&longitude="+lon
       +"&current=temperature_2m,weather_code&timezone=America%2FSao_Paulo";}
 public static String itunes(String termo){
  return "https://itunes.apple.com/search?term="+Http.enc(termo)+"&media=music&limit=5&country=BR";}
 public static String deezer(String termo){
  return "https://api.deezer.com/search?q="+Http.enc(termo)+"&limit=5";}
 public static String ibgeDados(String termo){
  return "https://servicodados.ibge.gov.br/api/v3/agregados?busca="+Http.enc(termo);}
 public static String brasilApiCep(String cep){
  return "https://brasilapi.com.br/api/cep/v2/"+Http.enc(cep);}
 public static String openLibrary(String termo){
  return "https://openlibrary.org/search.json?q="+Http.enc(termo)+"&limit=5";}
 public static String gdeltNoticias(String termo){
  return "https://api.gdeltproject.org/api/v2/doc/doc?query="+Http.enc(termo)
       +"&mode=ArtList&format=json&maxrecords=5";}
 public static String traduzir(String texto,String de,String para){
  return "https://api.mymemory.translated.net/get?q="+Http.enc(texto)
       +"&langpair="+de+"|"+para;}
 public static String wikidata(String termo){
  return "https://www.wikidata.org/w/api.php?action=wbsearchentities&search="
       +Http.enc(termo)+"&language=pt&format=json";}
 public static String openAlex(String termo){
  return "https://api.openalex.org/works?search="+Http.enc(termo)+"&per-page=3";}
 public static String buscar(String url){ return Http.get(url); }
 private Apis(){}}
