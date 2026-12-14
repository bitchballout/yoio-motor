package com.pedroca.yoio.motor;
import java.util.*;
/**
 * 11.5: Trie (árvore de prefixos) pras 261.956 palavras do
 * dicionário pt-BR, sem IA. Palavras que começam igual dividem o
 * caminho ("casa", "casamento", "casarão" dividem c-a-s-a), então
 * procurar palavra ou prefixo custa o tamanho da palavra, não o
 * tamanho da lista — e completar prefixo é descer a árvore.
 *
 * Nós em arrays paralelos (filho/irmão/letra/fim) em vez de um
 * objeto + HashMap por nó: no celular isso é bem mais leve que
 * 262 mil Strings num HashSet, e a busca difusa (correção de
 * digitação) poda ramo inteiro quando a linha de Levenshtein já
 * passou do limite, sem varrer o dicionário todo.
 */
public final class Trie{
 private int[]filho=new int[1024];   // primeiro filho, -1 = nenhum
 private int[]irmao=new int[1024];   // próximo irmão, -1 = nenhum
 private char[]letra=new char[1024];
 private boolean[]fim=new boolean[1024];
 private int nos=1;                  // nó 0 = raiz
 private int palavras=0;
 public Trie(){filho[0]=-1;irmao[0]=-1;}

 private int novoNo(char c){
  if(nos==filho.length){
   int n=filho.length*2;
   filho=Arrays.copyOf(filho,n);irmao=Arrays.copyOf(irmao,n);
   letra=Arrays.copyOf(letra,n);fim=Arrays.copyOf(fim,n);}
  int id=nos++;filho[id]=-1;irmao[id]=-1;letra[id]=c;fim[id]=false;
  return id;}

 public synchronized void inserir(String palavra){
  if(palavra==null||palavra.length()==0)return;
  int atual=0;
  for(int i=0;i<palavra.length();i++){
   char c=palavra.charAt(i);
   int filhoAtual=filho[atual],anterior=-1,achado=-1;
   // irmãos em ordem alfabética: prefixo sai ordenado de graça
   while(filhoAtual!=-1&&letra[filhoAtual]<c){
    anterior=filhoAtual;filhoAtual=irmao[filhoAtual];}
   if(filhoAtual!=-1&&letra[filhoAtual]==c)achado=filhoAtual;
   else{
    achado=novoNo(c);
    irmao[achado]=filhoAtual;
    if(anterior==-1)filho[atual]=achado;else irmao[anterior]=achado;}
   atual=achado;}
  if(!fim[atual]){fim[atual]=true;palavras++;}}

 private int descer(String prefixo){
  int atual=0;
  for(int i=0;i<prefixo.length();i++){
   char c=prefixo.charAt(i);int f=filho[atual];
   while(f!=-1&&letra[f]<c)f=irmao[f];
   if(f==-1||letra[f]!=c)return -1;
   atual=f;}
  return atual;}

 public boolean contem(String palavra){
  if(palavra==null||palavra.length()==0)return false;
  int no=descer(palavra);
  return no!=-1&&fim[no];}

 /** Completar prefixo: palavras que começam assim, em ordem. */
 public List<String> prefixo(String inicio,int limite){
  List<String>saida=new ArrayList<String>();
  if(inicio==null||limite<=0)return saida;
  int no=descer(inicio);
  if(no==-1)return saida;
  coletar(no,new StringBuilder(inicio),saida,limite);
  return saida;}
 private void coletar(int no,StringBuilder atual,List<String>saida,int limite){
  if(saida.size()>=limite)return;
  if(fim[no])saida.add(atual.toString());
  for(int f=filho[no];f!=-1&&saida.size()<limite;f=irmao[f]){
   atual.append(letra[f]);
   coletar(f,atual,saida,limite);
   atual.deleteCharAt(atual.length()-1);}}

 /**
  * Candidatas a correção: palavras da árvore a até maxDist de
  * Levenshtein da digitada. A travessia carrega a linha da matriz
  * de distância e poda o ramo quando o menor valor da linha já
  * passou do limite — erro de digitação não varre 262 mil palavras.
  * Troca de letras vizinhas ("jgoa") entra tentando também a
  * variante com cada par vizinho trocado (Damerau de custo 1).
  */
 public List<String> candidatas(String digitada,int maxDist){
  LinkedHashSet<String>achadas=new LinkedHashSet<String>();
  if(digitada==null||digitada.length()==0||maxDist<0)return new ArrayList<String>(achadas);
  buscar(digitada,maxDist,achadas);
  for(int i=0;i+1<digitada.length();i++){
   if(digitada.charAt(i)==digitada.charAt(i+1))continue;
   String trocada=digitada.substring(0,i)+digitada.charAt(i+1)
    +digitada.charAt(i)+digitada.substring(i+2);
   if(contem(trocada))achadas.add(trocada);}
  List<String>lista=new ArrayList<String>(achadas);
  final String alvo=digitada;
  Collections.sort(lista,new Comparator<String>(){
   public int compare(String a,String b){
    int da=Corretor.distancia(alvo,a),db=Corretor.distancia(alvo,b);
    if(da!=db)return da-db;
    double ja=Corretor.jaroWinkler(alvo,a),jb=Corretor.jaroWinkler(alvo,b);
    return ja>jb?-1:ja<jb?1:a.compareTo(b);}});
  return lista;}
 private void buscar(String alvo,int maxDist,Set<String>achadas){
  int[]linha=new int[alvo.length()+1];
  for(int i=0;i<=alvo.length();i++)linha[i]=i;
  for(int f=filho[0];f!=-1;f=irmao[f])
   descerDifuso(f,alvo,maxDist,linha,new StringBuilder(),achadas);}
 private void descerDifuso(int no,String alvo,int maxDist,int[]anterior,
   StringBuilder atual,Set<String>achadas){
  atual.append(letra[no]);
  int[]linha=new int[alvo.length()+1];
  linha[0]=anterior[0]+1;
  int menor=linha[0];
  for(int i=1;i<=alvo.length();i++){
   int custo=alvo.charAt(i-1)==letra[no]?0:1;
   linha[i]=Math.min(Math.min(linha[i-1]+1,anterior[i]+1),anterior[i-1]+custo);
   if(linha[i]<menor)menor=linha[i];}
  if(fim[no]&&linha[alvo.length()]<=maxDist)achadas.add(atual.toString());
  if(menor<=maxDist)
   for(int f=filho[no];f!=-1;f=irmao[f])
    descerDifuso(f,alvo,maxDist,linha,atual,achadas);
  atual.deleteCharAt(atual.length()-1);}

 public int tamanho(){return palavras;}
 public int nos(){return nos;}
}
