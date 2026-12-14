package com.pedroca.yoio.motor;
import java.io.*;
import java.util.*;
import java.util.zip.GZIPInputStream;
/**
 * 11.0: lista de palavras pt-BR no dicionario do yoio.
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
 * palavra comum pro Wikcionario como se fosse desconhecida.
 */
public final class PalavrasPtBr{
 private final Set<String>palavras=new HashSet<String>();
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
   palavras.add(palavra);anterior=palavra;}
  leitor.close();
  return palavras.size();}
 /** Palavra canonica existe na lista? */
 public boolean conhece(String palavraCanonica){
  return palavraCanonica!=null&&palavras.contains(palavraCanonica);}
 public int tamanho(){return palavras.size();}
}
