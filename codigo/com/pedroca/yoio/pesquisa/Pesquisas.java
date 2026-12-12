package com.pedroca.yoio.pesquisa;
/** Rotas de pesquisa do motor: dados, PyPI, docs, npm e GitHub. */
public final class Pesquisas{
 public static String rota(String comando,String termo){
  String t=termo==null?"":termo.trim();
  if("dados".equals(comando))
   return "https://servicodados.ibge.gov.br/api/v3/agregados?busca="+Http.enc(t);
  if("pypi".equals(comando))
   return "https://pypi.org/pypi/"+Http.enc(t.split("\\\\s+")[0])+"/json";
  if("docs".equals(comando))
   return "https://developer.mozilla.org/api/v1/search?q="+Http.enc(t)+"&locale=pt-BR";
  if("npm".equals(comando))
   return "https://registry.npmjs.org/-/v1/search?text="+Http.enc(t)+"&size=3";
  if("github".equals(comando))
   return "https://api.github.com/search/repositories?q="+Http.enc(t)+"&per_page=3";
  return null;}
 public static String buscar(String comando,String termo){
  String url=rota(comando,termo);
  return url==null?null:Http.get(url);}
 private Pesquisas(){}}
