package com.pedroca.yoio.motor;
import java.io.*;
import java.util.*;
import java.util.zip.GZIPInputStream;
/**
 * 11.1: dialetos regionais brasileiros no dicionario do yoio.
 *
 * Fonte: mvfsillva/dialetus-service (database/dialects/*.json),
 * 546 expressoes de 20 regioes, com significados e exemplos,
 * convertidas pra TSV+gzip no asset separado assets/dialetus.txt.gz
 * (tools/gerar-dialetus.py no yoio-bot).
 *
 * Licenca: MIT, Copyright (c) 2018 Marcus Silva, texto em
 * assets/dialetus-LICENSE-MIT.txt e atribuicao em
 * assets/dialetus-NOTICE.txt. A API publica original caiu; os
 * dados vao embutidos, sem depender de servidor.
 *
 * Diferente da lista de palavras (11.0), aqui tem SENTIDO: ele
 * explica a expressao, reconhece no classificador (nao manda
 * giria regional pro Wikcionario) e os exemplos semeiam o corpus
 * do Markov.
 */
public final class Dialetos{
 public static final class Entrada{
  public final String regiao,expressao,significados,exemplo;
  Entrada(String r,String e,String s,String x){
   regiao=r;expressao=e;significados=s;exemplo=x;}}
 private final List<Entrada>entradas=new ArrayList<Entrada>();
 private final Map<String,List<Entrada>>porExpressao=
  new LinkedHashMap<String,List<Entrada>>();
 private final Set<String>palavrasSimples=new HashSet<String>();
 private final Set<String>regioes=new LinkedHashSet<String>();
 /** Carrega o asset TSV+gzip. Retorna quantas expressoes. */
 public synchronized int carregar(InputStream entrada)throws IOException{
  BufferedReader leitor=new BufferedReader(new InputStreamReader(
   new GZIPInputStream(entrada),"UTF-8"));
  String linha;
  while((linha=leitor.readLine())!=null){
   if(linha.length()==0||linha.charAt(0)=='#')continue;
   String[]p=linha.split("\t",-1);
   if(p.length<3)continue;
   Entrada e=new Entrada(p[0].trim(),p[1].trim(),p[2].trim(),
    p.length>3?p[3].trim():"");
   if(e.expressao.length()==0)continue;
   entradas.add(e);regioes.add(e.regiao);
   String chave=Normalizador.canonico(e.expressao);
   List<Entrada>lista=porExpressao.get(chave);
   if(lista==null){lista=new ArrayList<Entrada>();
    porExpressao.put(chave,lista);}
   lista.add(e);
   if(chave.indexOf(' ')<0)palavrasSimples.add(chave);}
  leitor.close();
  return entradas.size();}
 public int total(){return entradas.size();}
 public int totalRegioes(){return regioes.size();}
 public List<Entrada>entradas(){return entradas;}
 /** Palavra solta e expressao regional conhecida? (classificador) */
 public boolean conhece(String palavraCanonica){
  return palavraCanonica!=null&&palavrasSimples.contains(palavraCanonica);}
 /** Explica a expressao em todas as regioes onde ela aparece. */
 public String explicar(String expressao){
  if(expressao==null)return null;
  List<Entrada>lista=porExpressao.get(Normalizador.canonico(expressao));
  if(lista==null||lista.isEmpty())return null;
  StringBuilder sb=new StringBuilder();
  for(Entrada e:lista){
   if(sb.length()>0)sb.append("\n");
   sb.append(e.expressao.toLowerCase(Locale.US))
     .append(" (").append(e.regiao).append("): ")
     .append(e.significados);
   if(e.exemplo.length()>0)sb.append("\nExemplo: ").append(e.exemplo);}
  return sb.toString();}
 /** Expressao regional mais longa presente na frase, ou null. */
 public Entrada buscarNaFrase(String frase){
  if(frase==null)return null;
  String f=" "+Normalizador.canonico(frase)+" ";
  Entrada melhor=null;
  for(Map.Entry<String,List<Entrada>>en:porExpressao.entrySet()){
   String chave=en.getKey();
   if(chave.length()<3)continue;
   if(f.contains(" "+chave+" ")
    &&(melhor==null||chave.length()>
       Normalizador.canonico(melhor.expressao).length()))
    melhor=en.getValue().get(0);}
  return melhor;}
 /** Uma expressao qualquer, pra mostrar a diversidade. */
 public Entrada aleatoria(Random aleatorio){
  if(entradas.isEmpty())return null;
  return entradas.get(aleatorio.nextInt(entradas.size()));}
}
