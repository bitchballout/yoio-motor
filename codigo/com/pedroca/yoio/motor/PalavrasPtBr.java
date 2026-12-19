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
 // 13.10: vocabulario do gerador — as mesmas palavras da Trie,
 // classificadas por forma (sufixo) em objeto/qualidade/verbo,
 // pra ele montar frase com palavra que nunca viu no corpus.
 private final List<String>objetos=new ArrayList<String>();
 private final List<String>qualidades=new ArrayList<String>();
 private final List<String>verbos=new ArrayList<String>();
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
   trie.inserir(palavra);classificar(palavra);anterior=palavra;}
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
 /** 13.10: classe pela forma da palavra (sufixo denuncia). */
 private void classificar(String w){
  int n=w.length();
  if(n<4||n>14)return;
  if(n>=5&&(w.endsWith("ar")||w.endsWith("er")||w.endsWith("ir"))
    &&!w.equals("lugar")&&!w.equals("particular"))
   verbos.add(w);
  else if(w.matches(".*(oso|osa|ivo|iva|ante|ente|avel|ivel|"
    +"ico|ica|ado|ada|ido|ida)$"))qualidades.add(w);
  else objetos.add(w);}
 /** Palavras distintas disponiveis pro gerador montar frase. */
 public int vocabularioGerador(){
  return objetos.size()+qualidades.size()+verbos.size();}
 public int objetosGerador(){return objetos.size();}
 public int qualidadesGerador(){return qualidades.size();}
 public int verbosGerador(){return verbos.size();}
 /**
  * Sorteia palavra da classe, vies de tema: mesma inicial do
  * tema quando existe (aliteracao ajuda a soar junto), palavra
  * curta pesa mais (rara/longa nao domina). Deterministico
  * pela semente: mesma conversa, mesma escolha.
  */
 public String sortear(String classe,String tema,long semente){
  List<String>lista="verbo".equals(classe)?verbos
   :"qualidade".equals(classe)?qualidades:objetos;
  if(lista.isEmpty())return null;
  Random rnd=new Random(semente*31L+classe.hashCode());
  List<String>pool=lista;
  if(tema!=null&&tema.length()>0){
   char ini=tema.charAt(0);
   int lo=0,hi=lista.size();
   while(lo<hi){int mid=(lo+hi)/2;
    if(lista.get(mid).charAt(0)<ini)lo=mid+1;else hi=mid;}
   int fim=lo;
   while(fim<lista.size()&&lista.get(fim).charAt(0)==ini)fim++;
   if(fim-lo>=20)pool=lista.subList(lo,fim);}
  // palavra comum pesa: curta, com vogal, sem encontro
  // consonantal estranho — rara nao domina a frase
  String melhor=null;
  for(int t=0;t<40;t++){
   String w=pool.get(rnd.nextInt(pool.size()));
   if(melhor==null)melhor=w;
   if(w.length()>=4&&w.length()<=8
     &&w.matches(".*[aeiou].*")
     &&!w.matches(".*[^aeiou]{3,}.*")
     &&!w.endsWith("x")&&!w.endsWith("z"))return w;}
  return melhor;}
 public int tamanho(){return trie.tamanho();}
 /** Nós da árvore: prova de que prefixo é compartilhado. */
 public int nos(){return trie.nos();}
}
