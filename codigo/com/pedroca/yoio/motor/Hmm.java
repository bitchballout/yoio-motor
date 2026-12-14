package com.pedroca.yoio.motor;
import java.util.*;
/**
 * HMM (modelo oculto de Markov) + Viterbi de verdade, sem IA:
 * o etiquetador classico de classes gramaticais. Estados ocultos =
 * classes dos blocos do tabu (sujeito, verbo, objeto, qualidade,
 * ligacao, tempo, lugar, negacao, pergunta, entidade). Ele aprende
 * tres contagens de frases etiquetadas: com que classe a frase
 * comeca, que classe costuma vir depois de qual (transicao) e que
 * palavra cada classe costuma emitir (emissao, com recuo pro sufixo
 * da palavra quando ela e nova: "-ando" cheira a verbo).
 *
 * Etiquetar = Viterbi: programacao dinamica em log que acha a
 * sequencia de classes mais provavel pra frase inteira de uma vez,
 * em vez de decidir palavra por palavra sem olhar o vizinho. E assim
 * que "eu sou kawaiizinho" mantem qualidade depois do verbo e uma
 * palavra desconhecida ganha classe pelo contexto.
 */
public final class Hmm{
 private static final Blocos.Classe[]ESTADOS=Blocos.Classe.values();
 private static final double ALFA=0.1; // suavizacao das contagens
 private final Map<Blocos.Classe,Integer>inicio=
  new EnumMap<Blocos.Classe,Integer>(Blocos.Classe.class);
 private final Map<Blocos.Classe,Map<Blocos.Classe,Integer>>transicao=
  new EnumMap<Blocos.Classe,Map<Blocos.Classe,Integer>>(Blocos.Classe.class);
 private final Map<Blocos.Classe,Map<String,Integer>>emissao=
  new EnumMap<Blocos.Classe,Map<String,Integer>>(Blocos.Classe.class);
 private final Map<Blocos.Classe,Map<String,Integer>>sufixo=
  new EnumMap<Blocos.Classe,Map<String,Integer>>(Blocos.Classe.class);
 private final Map<Blocos.Classe,Integer>totalEstado=
  new EnumMap<Blocos.Classe,Integer>(Blocos.Classe.class);
 private final Set<String>vocabulario=new HashSet<String>();
 private int frasesTreinadas=0;

 public Hmm(){semear();}
 public int frasesTreinadas(){return frasesTreinadas;}
 public int vocabulario(){return vocabulario.size();}

 private static String sufixoDe(String w){
  return w.length()<=3?w:w.substring(w.length()-3);}
 private static void somar(Map<String,Integer>m,String k,int n){
  Integer v=m.get(k);m.put(k,(v==null?0:v)+n);}

 /** Aprende de uma sequencia ja etiquetada (blocos do tabu). */
 public void aprender(List<Blocos.Bloco>sequencia){
  if(sequencia==null||sequencia.isEmpty())return;
  Blocos.Classe anterior=null;boolean contou=false;
  for(Blocos.Bloco b:sequencia){
   if(b==null||b.classe==Blocos.Classe.DESCONHECIDA)continue;
   contou=true;
   if(anterior==null){
    Integer v=inicio.get(b.classe);
    inicio.put(b.classe,(v==null?0:v)+1);}
   else{
    Map<Blocos.Classe,Integer>t=transicao.get(anterior);
    if(t==null){t=new EnumMap<Blocos.Classe,Integer>(Blocos.Classe.class);
     transicao.put(anterior,t);}
    Integer v=t.get(b.classe);t.put(b.classe,(v==null?0:v)+1);}
   Map<String,Integer>e=emissao.get(b.classe);
   if(e==null){e=new HashMap<String,Integer>();emissao.put(b.classe,e);}
   somar(e,b.palavra,1);vocabulario.add(b.palavra);
   Map<String,Integer>s=sufixo.get(b.classe);
   if(s==null){s=new HashMap<String,Integer>();sufixo.put(b.classe,s);}
   somar(s,sufixoDe(b.palavra),1);
   Integer tot=totalEstado.get(b.classe);
   totalEstado.put(b.classe,(tot==null?0:tot)+1);
   anterior=b.classe;}
  if(contou)frasesTreinadas++;}

 /** Frase etiquetada na mao: "eu/SUJEITO dormi/VERBO nada/OBJETO". */
 public void aprenderEtiquetada(String frase){
  if(frase==null)return;
  List<Blocos.Bloco>seq=new ArrayList<Blocos.Bloco>();
  for(String parte:frase.trim().split("\\s+")){
   int i=parte.lastIndexOf('/');
   if(i<=0)continue;
   try{seq.add(new Blocos.Bloco(
     Normalizador.canonico(parte.substring(0,i)),
     Blocos.Classe.valueOf(parte.substring(i+1)),"hmm"));}
   catch(Exception ignorado){}}
  aprender(seq);}

 private double logInicio(Blocos.Classe c){
  int total=0;for(int v:inicio.values())total+=v;
  Integer n=inicio.get(c);
  return Math.log(((n==null?0:n)+ALFA)
   /(total+ALFA*ESTADOS.length));}
 private double logTransicao(Blocos.Classe de,Blocos.Classe para){
  Map<Blocos.Classe,Integer>t=transicao.get(de);
  int total=0;if(t!=null)for(int v:t.values())total+=v;
  Integer n=t==null?null:t.get(para);
  // encaixe do tabu como conhecimento previo: peca que nao encaixa
  // nao e impossivel, mas paga caro na conta
  double prior=Blocos.encaixa(de,para)?1.0:0.02;
  return Math.log((((n==null?0:n)+ALFA)
   /(total+ALFA*ESTADOS.length))*prior);}
 private double logEmissao(Blocos.Classe c,String palavra){
  Integer tot=totalEstado.get(c);
  int total=tot==null?0:tot;
  Map<String,Integer>e=emissao.get(c);
  Integer n=e==null?null:e.get(palavra);
  if(n!=null&&n>0)
   return Math.log((n+ALFA)/(total+ALFA*Math.max(1,vocabulario.size())));
  // palavra nova: recuo pro sufixo aprendido ("-ndo" verbo,
  // "-oso" qualidade, "-cao" objeto...) com peso menor
  Map<String,Integer>s=sufixo.get(c);
  Integer ns=s==null?null:s.get(sufixoDe(palavra));
  double pSufixo=((ns==null?0:ns)+ALFA)
   /(total+ALFA*200.0);
  double pChao=ALFA/(total+ALFA*Math.max(1,vocabulario.size()));
  return Math.log(0.5*pSufixo+0.5*pChao);}

 /** Resultado do Viterbi: blocos etiquetados + log da sequencia. */
 public static final class Etiquetas{
  public final List<Blocos.Bloco>blocos=new ArrayList<Blocos.Bloco>();
  public final double logProbabilidade;
  Etiquetas(double lp){logProbabilidade=lp;}
  public String descrever(){
   StringBuilder sb=new StringBuilder();
   for(int i=0;i<blocos.size();i++){
    if(i>0)sb.append(" -> ");
    sb.append(blocos.get(i));}
   return sb.toString();}}

 /** Viterbi: sequencia de classes mais provavel pra frase toda. */
 public Etiquetas etiquetar(String frase){
  List<String>palavras=new ArrayList<String>();
  if(frase!=null)for(String bruta:frase.trim().split("\\s+")){
   String limpa=bruta.replaceAll("^[\"'“”]+|[\"'“”.,!?;:]+$","");
   if(limpa.length()>0)palavras.add(Normalizador.canonico(limpa));}
  Etiquetas out=new Etiquetas(0);
  int n=palavras.size(),m=ESTADOS.length;
  if(n==0)return out;
  double[][]delta=new double[n][m];
  int[][]psi=new int[n][m];
  for(int j=0;j<m;j++){
   delta[0][j]=logInicio(ESTADOS[j])
    +logEmissao(ESTADOS[j],palavras.get(0));
   psi[0][j]=-1;}
  for(int i=1;i<n;i++)for(int j=0;j<m;j++){
   double melhor=Double.NEGATIVE_INFINITY;int argmax=0;
   for(int k=0;k<m;k++){
    double v=delta[i-1][k]+logTransicao(ESTADOS[k],ESTADOS[j]);
    if(v>melhor){melhor=v;argmax=k;}}
   delta[i][j]=melhor+logEmissao(ESTADOS[j],palavras.get(i));
   psi[i][j]=argmax;}
  int ultimo=0;double melhorFinal=Double.NEGATIVE_INFINITY;
  for(int j=0;j<m;j++)
   if(delta[n-1][j]>melhorFinal){melhorFinal=delta[n-1][j];ultimo=j;}
  int[]caminho=new int[n];caminho[n-1]=ultimo;
  for(int i=n-1;i>0;i--)caminho[i-1]=psi[i][caminho[i]];
  Etiquetas resultado=new Etiquetas(melhorFinal);
  for(int i=0;i<n;i++)
   resultado.blocos.add(new Blocos.Bloco(palavras.get(i),
    ESTADOS[caminho[i]],"hmm"));
  return resultado;}

 /** Semente: frases etiquetadas do dia a dia dele. Depois disso o
  * Motor continua treinando com cada frase que ele aprende. */
 private void semear(){
  String[]frases={
   "eu/SUJEITO dormi/VERBO nada/OBJETO hoje/TEMPO",
   "eu/SUJEITO sou/VERBO kawaiizinho/QUALIDADE fofinho/QUALIDADE",
   "eu/SUJEITO nao/NEGACAO dormi/VERBO nada/OBJETO",
   "ela/SUJEITO canta/VERBO musica/OBJETO bonita/QUALIDADE",
   "quem/PERGUNTA foi/VERBO a/LIGACAO cantora/OBJETO",
   "quando/PERGUNTA ela/SUJEITO morreu/VERBO",
   "eu/SUJEITO gosto/VERBO de/LIGACAO musica/OBJETO nova/QUALIDADE",
   "voce/SUJEITO acha/VERBO hyperpop/OBJETO bom/QUALIDADE",
   "eu/SUJEITO to/VERBO cansado/QUALIDADE hoje/TEMPO",
   "ela/SUJEITO lancou/VERBO album/OBJETO novo/QUALIDADE ontem/TEMPO",
   "eu/SUJEITO quero/VERBO criar/VERBO uma/LIGACAO lore/OBJETO",
   "musica/OBJETO boa/QUALIDADE combina/VERBO com/LIGACAO neon/OBJETO",
   "eu/SUJEITO comi/VERBO pizza/OBJETO com/LIGACAO a/LIGACAO galera/OBJETO",
   "ele/SUJEITO chegou/VERBO em/LIGACAO casa/OBJETO cedo/TEMPO",
   "eu/SUJEITO nao/NEGACAO quero/VERBO dormir/VERBO agora/TEMPO",
   "a/LIGACAO noite/OBJETO tava/VERBO estranha/QUALIDADE",
   "eu/SUJEITO sonhei/VERBO com/LIGACAO a/LIGACAO escola/OBJETO ontem/TEMPO",
   "qual/PERGUNTA seu/LIGACAO nome/OBJETO",
   "eu/SUJEITO me/LIGACAO machuquei/VERBO no/LIGACAO joelho/OBJETO",
   "ela/SUJEITO e/VERBO diva/QUALIDADE demais/QUALIDADE",
   "eu/SUJEITO vou/VERBO dormir/VERBO depois/TEMPO",
   "o/LIGACAO album/OBJETO novo/QUALIDADE saiu/VERBO hoje/TEMPO",
   "eu/SUJEITO ouvi/VERBO a/LIGACAO musica/OBJETO inteira/QUALIDADE",
   "gente/SUJEITO eu/SUJEITO to/VERBO feliz/QUALIDADE hoje/TEMPO",
   "eu/SUJEITO quero/VERBO dormir/VERBO agora/TEMPO",
   "as/LIGACAO cantoras/OBJETO cantando/VERBO pop/OBJETO",
   "a/LIGACAO cantora/OBJETO canta/VERBO musica/OBJETO boa/QUALIDADE",
   "eu/SUJEITO vi/VERBO um/LIGACAO filme/OBJETO ontem/TEMPO"};
  for(String f:frases)aprenderEtiquetada(f);}}
