package com.pedroca.yoio.motor;
import java.util.*;
/**
 * Naive Bayes multinomial de verdade, sem IA: classificador
 * probabilistico classico (o mesmo do filtro de spam). Cada classe
 * guarda quantas vezes cada termo apareceu nos exemplos dela;
 * classificar = prior da classe x produto das probabilidades dos
 * termos, tudo em log pra nao estourar, com suavizacao de Laplace
 * (alfa=1) pra palavra nunca vista nao zerar a conta. Termos sao
 * palavra + radical (stemming) + bigrama de radicais, igual ao
 * TF-IDF, entao "cantoras" e "cantando" votam parecido.
 *
 * No yoio ele e o segundo voto da rota: o ClassificadorFrase decide
 * por sinais com peso e, quando o placar fica apertado, o Bayes
 * (treinado em exemplos de frase de pesquisa x conversa) desempata.
 * Regra + contagem, nada de rede neural.
 */
public final class NaiveBayes{
 public static final double ALFA=1.0;
 private final Map<String,Integer>exemplosPorClasse=
  new LinkedHashMap<String,Integer>();
 private final Map<String,Map<String,Integer>>contagem=
  new LinkedHashMap<String,Map<String,Integer>>();
 private final Map<String,Integer>totalTermos=
  new LinkedHashMap<String,Integer>();
 private final Set<String>vocabulario=new HashSet<String>();
 private int totalExemplos=0;

 /** Treina um exemplo rotulado. Peso repete a contagem. */
 public void treinar(String classe,String texto){treinar(classe,texto,1);}
 public void treinar(String classe,String texto,int peso){
  if(classe==null||texto==null||peso<=0)return;
  Map<String,Integer>termos=Tfidf.termos(texto);
  if(termos.isEmpty())return;
  Integer ex=exemplosPorClasse.get(classe);
  exemplosPorClasse.put(classe,(ex==null?0:ex)+peso);
  totalExemplos+=peso;
  Map<String,Integer>c=contagem.get(classe);
  if(c==null){c=new HashMap<String,Integer>();contagem.put(classe,c);}
  int soma=0;
  for(Map.Entry<String,Integer>e:termos.entrySet()){
   int n=e.getValue()*peso;
   Integer atual=c.get(e.getKey());
   c.put(e.getKey(),(atual==null?0:atual)+n);
   vocabulario.add(e.getKey());soma+=n;}
  Integer tot=totalTermos.get(classe);
  totalTermos.put(classe,(tot==null?0:tot)+soma);}

 public Set<String> classes(){
  return new LinkedHashSet<String>(exemplosPorClasse.keySet());}
 public int exemplos(){return totalExemplos;}
 public int vocabulario(){return vocabulario.size();}

 /** log P(classe) + soma log P(termo|classe), Laplace alfa=1. */
 public double logProbabilidade(String classe,String texto){
  Integer ex=exemplosPorClasse.get(classe);
  if(ex==null||totalExemplos==0)return Double.NEGATIVE_INFINITY;
  double logP=Math.log((double)ex/totalExemplos);
  Map<String,Integer>c=contagem.get(classe);
  double denominador=totalTermos.get(classe)+ALFA*vocabulario.size();
  for(Map.Entry<String,Integer>e:Tfidf.termos(texto).entrySet()){
   Integer n=c.get(e.getKey());
   double p=((n==null?0:n)+ALFA)/denominador;
   logP+=e.getValue()*Math.log(p);}
  return logP;}

 /** Posterior normalizado (softmax dos logs), maior primeiro. */
 public Map<String,Double> probabilidades(String texto){
  Map<String,Double>logs=new LinkedHashMap<String,Double>();
  double max=Double.NEGATIVE_INFINITY;
  for(String classe:exemplosPorClasse.keySet()){
   double lp=logProbabilidade(classe,texto);
   logs.put(classe,lp);if(lp>max)max=lp;}
  Map<String,Double>post=new LinkedHashMap<String,Double>();
  double soma=0;
  for(Map.Entry<String,Double>e:logs.entrySet()){
   double v=Math.exp(e.getValue()-max);post.put(e.getKey(),v);soma+=v;}
  List<Map.Entry<String,Double>>ordenado=
   new ArrayList<Map.Entry<String,Double>>(post.entrySet());
  final double s=soma;
  Collections.sort(ordenado,new Comparator<Map.Entry<String,Double>>(){
   public int compare(Map.Entry<String,Double>a,
     Map.Entry<String,Double>b){
    return Double.compare(b.getValue(),a.getValue());}});
  Map<String,Double>out=new LinkedHashMap<String,Double>();
  for(Map.Entry<String,Double>e:ordenado)
   out.put(e.getKey(),s==0?0:e.getValue()/s);
  return out;}

 /** Classe vencedora, ou null sem treino. */
 public String classificar(String texto){
  Map<String,Double>p=probabilidades(texto);
  return p.isEmpty()?null:p.keySet().iterator().next();}
 /** Posterior da vencedora, 0..1. */
 public double confianca(String texto){
  Map<String,Double>p=probabilidades(texto);
  return p.isEmpty()?0:p.values().iterator().next();}

 /** Termos que mais empurraram pra classe vencedora contra a
  * segunda colocada (log-odds por termo), pra explicar o voto. */
 public List<String> explicar(String texto,int max){
  Map<String,Double>p=probabilidades(texto);
  List<String>out=new ArrayList<String>();
  if(p.size()<2)return out;
  Iterator<String>it=p.keySet().iterator();
  String vencedora=it.next(),segunda=it.next();
  Map<String,Integer>cv=contagem.get(vencedora);
  Map<String,Integer>cs=contagem.get(segunda);
  double dv=totalTermos.get(vencedora)+ALFA*vocabulario.size();
  double ds=totalTermos.get(segunda)+ALFA*vocabulario.size();
  final Map<String,Double>odds=new HashMap<String,Double>();
  for(Map.Entry<String,Integer>e:Tfidf.termos(texto).entrySet()){
   if(e.getKey().contains(":"))continue; // so palavra legivel
   Integer nv=cv.get(e.getKey()),ns=cs.get(e.getKey());
   double pv=((nv==null?0:nv)+ALFA)/dv;
   double ps=((ns==null?0:ns)+ALFA)/ds;
   odds.put(e.getKey(),e.getValue()*Math.log(pv/ps));}
  List<String>termos=new ArrayList<String>(odds.keySet());
  Collections.sort(termos,new Comparator<String>(){
   public int compare(String a,String b){
    return Double.compare(odds.get(b),odds.get(a));}});
  for(String termo:termos){
   if(out.size()>=max||odds.get(termo)<=0)break;
   out.add(termo);}
  return out;}

 // ---------- segundo voto da rota (pesquisar x conversar) ----------
 private static NaiveBayes rotasCache=null;
 /** Bayes treinado em exemplos de frase: fato/pergunta que pede
  * pesquisa contra frase pessoal/opiniao que e conversa. */
 public static synchronized NaiveBayes rotas(){
  if(rotasCache!=null)return rotasCache;
  NaiveBayes nb=new NaiveBayes();
  String[]pesquisa={
   "quem foi a cantora de hyperpop","quando o album novo foi lancado",
   "onde fica a capital do pais","quantos anos tem o presidente",
   "qual o preco do dolar hoje","noticias do campeonato de hoje",
   "quem ganhou o jogo ontem","quando estreia o filme novo",
   "o que aconteceu na cidade hoje","qual a previsao do clima amanha",
   "quem escreveu esse livro famoso","quando nasceu o cantor",
   "onde foi o show da banda","quantas pessoas foram no evento",
   "resultado do jogo de futebol","cotacao da moeda estrangeira",
   "quem venceu a eleicao do governo","data de lancamento do jogo novo",
   "historia da cidade antiga","quem e o autor da musica famosa"};
  String[]conversa={
   "eu dormi nada hoje to cansado","to pensando em criar uma lore nova",
   "eu sou kawaiizinho fofinho","me machuquei no joelho ontem",
   "to cagando agora mano","eu gosto muito dessa musica nova",
   "voce acha que hyperpop e bom","oi tudo bem com voce",
   "meu nome e pedro e eu moro aqui","sonhei com a escola ontem",
   "to feliz hoje porque descansei","quero criar um texto sobre a noite",
   "nao dormi nada hj oq eu faco","eu comi pizza com a galera",
   "acho esse album muito legal","to com fome e sono agora",
   "eu fui na biblioteca ontem com meu amigo","valeu mano voce e divo",
   "eu nunca deveria ter te conhecido","minha favorita e aquela cantora"};
  for(String f:pesquisa)nb.treinar("pesquisar",f);
  for(String f:conversa)nb.treinar("conversar",f);
  rotasCache=nb;return nb;}}
