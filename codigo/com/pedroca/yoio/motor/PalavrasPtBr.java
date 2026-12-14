package com.pedroca.yoio.motor;
import java.io.*;
import java.util.*;
import java.util.zip.GZIPInputStream;
/**
 * 11.0: lista de palavras pt-BR no dicionario do yoio.
 * 11.5: a lista mora numa Trie (árvore de prefixos) em vez de
 * HashSet — busca por palavra/prefixo custa o tamanho da palavra,
 * completar prefixo é descer a árvore e a correção de digitação
 * (Levenshtein podado na árvore + Jaro-Winkler) não varre as
 * 261.956 palavras uma a uma.
 *
 * Fonte: pythonprobr/palavras (palavras.txt, derivada do dicionario
 * do corretor ortografico do LibreOffice), filtrada pra forma
 * canonica (minuscula, sem acento, so letras, 4-18 letras, sem
 * repetidas) e comprimida com front-coding + gzip no asset
 * separado assets/palavras-ptbr.txt.gz.
 *
 * Licenca: a LISTA continua MPL-2.0 (copyleft por arquivo), com o
 * texto em assets/palavras-LICENSE-MPL-2.0.txt e atribuicao em
 * assets/palavras-NOTICE.txt. O resto do yoio segue MIT.
 *
 * Ela so prova que a palavra EXISTE em portugues: nao traz classe,
 * sentido nem frequencia. Serve pro classificador nao mandar
 * palavra comum pro Wikcionario como se fosse desconhecida — e,
 * desde a 11.5, pra corrigir erro de digitacao antes disso.
 */
public final class PalavrasPtBr{
 private final Trie trie=new Trie();
 /** Carrega o asset front-coded+gzip. Retorna quantas palavras. */
 public synchronized int carregar(InputStream entrada)throws IOException{
  BufferedReader leitor=new BufferedReader(new InputStreamReader(
   new GZIPInputStream(entrada),"UTF-8"));
  String linha,anterior="";
  while((linha=leitor.readLine())!=null){
   if(linha.length()==0||linha.charAt(0)=='#')continue;
   int i=0;while(i<linha.length()&&Character.isDigit(linha.charAt(i)))i++;
   if(i==0)continue;
   int comum=Integer.parseInt(linha.substring(0,i));
   if(comum>anterior.length())comum=anterior.length();
   String palavra=anterior.substring(0,comum)+linha.substring(i);
   trie.inserir(palavra);anterior=palavra;}
  leitor.close();
  return trie.tamanho();}
 /** Palavra canonica existe na lista? */
 public boolean conhece(String palavraCanonica){
  return palavraCanonica!=null&&trie.contem(palavraCanonica);}
 /** Completar prefixo na árvore, em ordem alfabética. */
 public List<String> prefixo(String inicio,int limite){
  return trie.prefixo(Normalizador.canonico(inicio),limite);}
 /**
  * Correção de digitação contra o dicionário inteiro: candidatas
  * por Levenshtein podado na Trie, escolha com margem por
  * Jaro-Winkler. Devolve a própria palavra quando não há correção
  * segura (palavra nova de verdade continua nova).
  */
 public String corrigir(String digitada){
  String p=Normalizador.canonico(digitada);
  if(p.length()==0||trie.contem(p))return p;
  int max=Corretor.limiar(p.length());
  if(max==0||trie.tamanho()==0)return p;
  return Corretor.escolher(p,trie.candidatas(p,max));}
 public int tamanho(){return trie.tamanho();}
 /** Nós da árvore: prova de que prefixo é compartilhado. */
 public int nos(){return trie.nos();}
}
