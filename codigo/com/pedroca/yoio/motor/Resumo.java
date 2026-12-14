package com.pedroca.yoio.motor;
import java.util.*;
/**
 * Resumo extrativo YIO-2: TextRank + MMR, sem IA.
 * TextRank (Mihalcea & Tarau, PageRank no grafo de semelhança):
 * frase é importante se é parecida com muitas frases importantes.
 * MMR: cada frase nova precisa ser relevante E não repetir o que
 * já foi escolhido. Saída na ordem original do texto.
 *
 * 11.5: semelhança pela fórmula original do TextRank (palavras em
 * comum / log dos tamanhos) sobre radicais (stemming) sem palavra
 * de ligação — "cantora cantou" e "cantoras cantando" se enxergam;
 * iteração até convergir (não 30 voltas fixas) com somas de saída
 * pré-calculadas. E TextRank de palavras: grafo de co-ocorrência
 * (janela de 4) extrai as palavras-chave do texto pesquisado.
 */
public final class Resumo{
 private static final double LAMBDA=0.6, AMORTECIMENTO=0.85;
 private static final Set<String>LIGACAO=new HashSet<String>(Arrays.asList(
  "que","com","para","por","uma","uns","umas","dos","das","nos","nas",
  "pelo","pela","como","mais","mas","foi","ser","sao","era","esta",
  "este","essa","esse","isso","aquilo","ele","ela","eles","elas",
  "seu","sua","seus","suas","meu","minha","tambem","muito","ja",
  "quando","onde","quem","qual","sobre","entre","depois","antes",
  "ainda","assim","entao","porque","sem","sob","ate","apos","desde"));

 /** Radicais significativos de um trecho (sem ligação, sem repetir). */
 static Set<String> radicais(String texto){
  Set<String>saida=new LinkedHashSet<String>();
  for(String w:Normalizador.tokens(texto)){
   if(w.length()<3||LIGACAO.contains(w))continue;
   saida.add(Radical.radical(w));}
  return saida;}

 public static String resumir(String texto,int maxFrases){
  return resumir(texto,maxFrases,null);}

 /** Resumo focado na consulta (pergunta da pessoa pesa na escolha). */
 public static String resumir(String texto,int maxFrases,String consulta){
  if(texto==null||maxFrases<=0)return "";
  List<String> frases=new ArrayList<String>();
  for(String f:texto.split("(?<=[.!?])\\s+")){
   String limpa=f.trim();
   if(limpa.length()>=25)frases.add(limpa);}
  if(frases.isEmpty())return texto.trim();
  int n=frases.size();
  List<Set<String>> toks=new ArrayList<Set<String>>();
  for(String f:frases)toks.add(radicais(f));
  // grafo de semelhança TextRank + iteração até convergir
  double[][] sim=new double[n][n];
  double[] saida=new double[n];
  for(int i=0;i<n;i++)for(int j=0;j<n;j++){
   sim[i][j]=i==j?0:semelhanca(toks.get(i),toks.get(j));
   saida[i]+=sim[i][j];}
  double[] rank=new double[n];Arrays.fill(rank,1.0/n);
  for(int iter=0;iter<50;iter++){
   double[] novo=new double[n];double delta=0;
   for(int i=0;i<n;i++){
    double soma=0;
    for(int j=0;j<n;j++)
     if(saida[j]>0)soma+=sim[j][i]/saida[j]*rank[j];
    novo[i]=(1-AMORTECIMENTO)/n+AMORTECIMENTO*soma;
    delta=Math.max(delta,Math.abs(novo[i]-rank[i]));}
   rank=novo;
   if(delta<1e-4)break;}
  // relevância: TextRank + (se houver) semelhança com a consulta
  Set<String> q=consulta==null?null:radicais(consulta);
  double[] rel=new double[n];double maior=0;
  for(int i=0;i<n;i++){
   rel[i]=rank[i]+(q==null||q.isEmpty()?0:1.5*semelhanca(toks.get(i),q));
   if(rel[i]>maior)maior=rel[i];}
  if(maior>0)for(int i=0;i<n;i++)rel[i]/=maior;
  // MMR guloso
  List<Integer> escolhidas=new ArrayList<Integer>();
  while(escolhidas.size()<Math.min(maxFrases,n)){
   int melhor=-1;double melhorNota=-1e9;
   for(int i=0;i<n;i++){
    if(escolhidas.contains(i))continue;
    double redundancia=0;
    for(int e:escolhidas)redundancia=Math.max(redundancia,sim[i][e]);
    double nota=LAMBDA*rel[i]-(1-LAMBDA)*redundancia;
    if(nota>melhorNota){melhorNota=nota;melhor=i;}}
   if(melhor<0)break;
   escolhidas.add(melhor);}
  Collections.sort(escolhidas);
  StringBuilder sb=new StringBuilder();
  for(int i:escolhidas){if(sb.length()>0)sb.append(' ');sb.append(frases.get(i));}
  return sb.toString();}

 /**
  * Palavras-chave por TextRank de palavras: cada radical é um nó,
  * co-ocorrência numa janela de 4 palavras é a aresta; palavra
  * importante aparece perto de palavras importantes. Devolve a
  * forma mais comum de cada radical vencedor.
  */
 public static List<String> palavrasChave(String texto,int quantas){
  List<String>saida=new ArrayList<String>();
  if(texto==null||quantas<=0)return saida;
  List<String>seq=new ArrayList<String>();
  Map<String,String>forma=new HashMap<String,String>();
  Map<String,Integer>freqForma=new HashMap<String,Integer>();
  for(String w:Normalizador.tokens(texto)){
   if(w.length()<3||LIGACAO.contains(w))continue;
   String r=Radical.radical(w);
   seq.add(r);
   String chave=r+"|"+w;
   int f=freqForma.containsKey(chave)?freqForma.get(chave)+1:1;
   freqForma.put(chave,f);
   String atual=forma.get(r);
   if(atual==null||f>freqForma.get(r+"|"+atual))forma.put(r,w);}
  List<String>nos=new ArrayList<String>(new LinkedHashSet<String>(seq));
  int n=nos.size();
  if(n==0)return saida;
  Map<String,Integer>indice=new HashMap<String,Integer>();
  for(int i=0;i<n;i++)indice.put(nos.get(i),i);
  double[][] peso=new double[n][n];
  for(int i=0;i<seq.size();i++)
   for(int j=i+1;j<Math.min(seq.size(),i+4);j++){
    int a=indice.get(seq.get(i)),b=indice.get(seq.get(j));
    if(a!=b){peso[a][b]+=1;peso[b][a]+=1;}}
  double[] saidaPeso=new double[n];
  for(int i=0;i<n;i++)for(int j=0;j<n;j++)saidaPeso[i]+=peso[i][j];
  double[] rank=new double[n];Arrays.fill(rank,1.0);
  for(int iter=0;iter<50;iter++){
   double[] novo=new double[n];double delta=0;
   for(int i=0;i<n;i++){
    double soma=0;
    for(int j=0;j<n;j++)
     if(saidaPeso[j]>0)soma+=peso[j][i]/saidaPeso[j]*rank[j];
    novo[i]=(1-AMORTECIMENTO)+AMORTECIMENTO*soma;
    delta=Math.max(delta,Math.abs(novo[i]-rank[i]));}
   rank=novo;
   if(delta<1e-4)break;}
  List<Integer>ordem=new ArrayList<Integer>();
  for(int i=0;i<n;i++)ordem.add(i);
  final double[]nota=rank;
  Collections.sort(ordem,new Comparator<Integer>(){
   public int compare(Integer a,Integer b){
    return nota[a]>nota[b]?-1:nota[a]<nota[b]?1:a-b;}});
  for(int i=0;i<Math.min(quantas,n);i++)
   saida.add(forma.get(nos.get(ordem.get(i))));
  return saida;}

 /** Semelhança TextRank: em comum / (log|a| + log|b|). */
 static double semelhanca(Set<String>a,Set<String>b){
  if(a.isEmpty()||b.isEmpty())return 0;
  int inter=0;for(String w:a)if(b.contains(w))inter++;
  if(inter==0)return 0;
  double denominador=Math.log(a.size())+Math.log(b.size());
  return denominador==0?1.0:inter/denominador;}
 static double jaccard(Set<String>a,Set<String>b){
  if(a.isEmpty()||b.isEmpty())return 0;
  int inter=0;for(String w:a)if(b.contains(w))inter++;
  int uniao=a.size()+b.size()-inter;
  return uniao==0?0:(double)inter/uniao;}
 private Resumo(){}}
