package com.pedroca.yoio.motor;
import java.util.*;
/**
 * YIO-3 etapa 2 (Esqueleto): gramatica gerativa probabilistica
 * (PCFG) de verdade, pequena e legivel. Cada producao S -> ...
 * tem probabilidade; sortear estrutura e amostrar dessa
 * distribuicao. O esqueleto sorteado e preenchido depois pelo
 * realizador pt (etapa 3) com tema + relacao da ideia.
 *
 * 13.16 (solucao 2): gramatica APRENDIDA da conversa. Alem das
 * producoes escritas na mao, ele le o corpus de conversa do
 * yoio, etiqueta cada palavra por classe (pronome, verbo,
 * substantivo, qualidade, ligacao, tempo...), conta as
 * estruturas de frase que realmente aparecem e aprende a
 * probabilidade de cada uma. Sortear estrutura nova e amostrar
 * dessa distribuicao aprendida, nao so do esqueleto de fabrica.
 */
public final class GramaticaPCFG{
 public static final class Estrutura{
  public final String[]slots;public final double prob;
  Estrutura(double p,String...s){prob=p;slots=s;}
  public String descrever(){
   StringBuilder sb=new StringBuilder("S ->");
   for(String s:slots)sb.append(" [").append(s).append("]");
   return sb.toString();}}
 // Probabilidades somam 1.0
 public static final Estrutura[]PRODUCOES={
  new Estrutura(0.30,"PRON","VERB","NOUN","PREP","VERB_INF"),
  new Estrutura(0.20,"NOUN","PRON_OBJ","VERB","PREP","VERB_INF"),
  new Estrutura(0.15,"PREP","VERB_INF","NOUN","VERB"),
  new Estrutura(0.15,"PRON","VERB","NOUN","CONJ","VERB","VERB_INF"),
  new Estrutura(0.10,"SEM","NOUN","PRON","NEG","VERB_REL"),
  new Estrutura(0.10,"PRON","VERB","NOUN","ADV")};
 /** 13.2: esqueleto de opiniao (soma 1.0). */
 public static final Estrutura[]PRODUCOES_OPINIAO={
  new Estrutura(0.35,"PRON","VERB_OPINIAO","NOUN","ADJ","CONJ","VERB_REL"),
  new Estrutura(0.25,"NOUN","VERB_SER","ADJ","CONJ","VERB_REL"),
  new Estrutura(0.20,"PRON","VERB_OPINIAO","NOUN","ADJ"),
  new Estrutura(0.20,"NOUN","PRON_OBJ","VERB","PREP","VERB_INF","ADJ")};
 private final Random random;
 public GramaticaPCFG(){this(new Random());}
 public GramaticaPCFG(long semente){this(new Random(semente));}
 private GramaticaPCFG(Random r){random=r;}
 public Estrutura sortear(){
  double x=random.nextDouble(),acc=0;
  for(Estrutura e:PRODUCOES){acc+=e.prob;if(x<acc)return e;}
  return PRODUCOES[0];}
 public Estrutura sortearOpiniao(){
  double x=random.nextDouble(),acc=0;
  for(Estrutura e:PRODUCOES_OPINIAO){acc+=e.prob;if(x<acc)return e;}
  return PRODUCOES_OPINIAO[0];}
 public List<Estrutura>ordenadas(){
  List<Estrutura>out=new ArrayList<Estrutura>(Arrays.asList(PRODUCOES));
  Collections.sort(out,new Comparator<Estrutura>(){
   public int compare(Estrutura a,Estrutura b){
    return Double.compare(b.prob,a.prob);}});
  return out;}

 // ---------- 13.16 gramatica aprendida da conversa ----------
 private static final Set<String>PRON=new HashSet<String>(Arrays.asList(
  "eu","voce","vc","tu","ele","ela","a gente","nos","eles","elas","me","te","se"));
 private static final Set<String>PREP=new HashSet<String>(Arrays.asList(
  "de","do","da","dos","das","em","no","na","nos","nas","com","sem",
  "pra","para","por","pelo","pela","ao","aos","a","o","as","os",
  "um","uma","uns","umas","meu","minha","seu","sua","esse","essa"));
 private static final Set<String>CONJ=new HashSet<String>(Arrays.asList(
  "e","mas","ou","porque","que","quando","se","como","entao","pois"));
 private static final Set<String>ADV=new HashSet<String>(Arrays.asList(
  "hoje","ontem","amanha","sempre","nunca","depois","antes","cedo",
  "tarde","muito","mais","bem","mal","tambem","ja","ainda","so",
  "agora","aqui","ali","devagar","rapido","calma"));
 private static final Set<String>VERBOS=new HashSet<String>(Arrays.asList(
  "e","foi","era","esta","estou","ta","tava","tem","tinha","vai",
  "vou","fica","ficou","parece","ajuda","ajudou","combina","guarda",
  "guardou","rende","rendeu","pede","pediu","lembra","lembrou",
  "gosto","gosta","quero","quer","preciso","precisa","acho","acha",
  "sei","sabe","fala","falou","conta","contou","olha","olhou",
  "escuta","ouviu","viu","fez","disse","chega","chegou","volta",
  "voltou","passa","passou","comeca","termina","abre","fecha",
  "toca","tocou","canta","joga","jogou","estuda","estudou",
  "trabalha","descansa","descansou","dorme","dormiu","acorda",
  "come","comeu","bebe","sonha","pensa","pensou","sente","ama",
  "curte","gruda","prende","molha","esquenta","anima","acalma",
  "cansa","cansou","conversa","conversou","aprende","aprendeu",
  "conhece","entende","espera","tenta","usa","vive","mora",
  "cresce","cai","corre","sobe","desce","entra","sai","bate",
  "ganha","perde","compra","vende","paga","recebe","manda",
  "traz","leva","pega","resolve","melhora","piora","importa",
  "funciona","muda","segura","atravessa","aparece","some","deixa",
  "deixou","acordei","tomei","fui","voltei","fiz","ouvi","ri",
  "ajudei","passei","caminhei","arrumei","estudei","conversei"));
 /** Classe gramatical aproximada de uma palavra da conversa. */
 public static String classeDe(String w){
  if(w==null)return "NOUN";
  String x=Normalizador.canonico(w);
  if(PRON.contains(x))return "PRON";
  if(CONJ.contains(x))return "CONJ";
  if(PREP.contains(x))return "PREP";
  if(ADV.contains(x))return "ADV";
  if(VERBOS.contains(x))return "VERB";
  if(x.endsWith("mente")&&x.length()>6)return "ADV";
  if((x.endsWith("ar")||x.endsWith("er")||x.endsWith("ir"))
    &&x.length()>3)return "VERB_INF";
  if(x.endsWith("ando")||x.endsWith("endo")||x.endsWith("indo")
    ||x.endsWith("ado")||x.endsWith("ada")||x.endsWith("ido")
    ||x.endsWith("ida"))return "VERB";
  if(x.endsWith("oso")||x.endsWith("osa")||x.endsWith("ivo")
    ||x.endsWith("iva")||x.endsWith("ico")||x.endsWith("ica")
    ||x.endsWith("avel")||x.endsWith("ivel"))return "ADJ";
  return "NOUN";}
 private final Map<String,Integer>contagemAprendida=
  new HashMap<String,Integer>();
 private int frasesAprendidas=0;
 /** Aprende estruturas de frases de conversa (corpus do yoio).
  * Estrutura = sequencia de classes, comprimindo repeticao
  * seguida da mesma classe. So frase com verbo entra. */
 public void aprender(Collection<String>frases){
  if(frases==null)return;
  for(String f:frases){
   if(f==null)continue;
   List<String>w=Normalizador.tokens(f);
   if(w.size()<4||w.size()>11)continue;
   List<String>slots=new ArrayList<String>();
   boolean temVerbo=false;
   for(String palavra:w){
    String c=classeDe(palavra);
    if(c.equals("VERB")||c.equals("VERB_INF"))temVerbo=true;
    if(slots.isEmpty()||!slots.get(slots.size()-1).equals(c))
     slots.add(c);}
   if(!temVerbo||slots.size()<3||slots.size()>8)continue;
   // estrutura tem que ter substantivo pra prender o tema
   if(!slots.contains("NOUN"))continue;
   String chave=String.join(" ",slots);
   Integer n=contagemAprendida.get(chave);
   contagemAprendida.put(chave,n==null?1:n+1);
   frasesAprendidas++;}}
 public int estruturasAprendidas(){return contagemAprendida.size();}
 public int frasesAprendidas(){return frasesAprendidas;}
 /** Producoes aprendidas com probabilidade real (soma 1.0),
  * ordenadas da mais comum pra mais rara. */
 public List<Estrutura>producoesAprendidas(){
  List<Estrutura>out=new ArrayList<Estrutura>();
  if(frasesAprendidas==0)return out;
  List<Map.Entry<String,Integer>>es=
   new ArrayList<Map.Entry<String,Integer>>(contagemAprendida.entrySet());
  Collections.sort(es,new Comparator<Map.Entry<String,Integer>>(){
   public int compare(Map.Entry<String,Integer>a,
     Map.Entry<String,Integer>b){
    return Integer.compare(b.getValue(),a.getValue());}});
  for(Map.Entry<String,Integer>e:es)
   out.add(new Estrutura((double)e.getValue()/frasesAprendidas,
    e.getKey().split(" ")));
  return out;}
 /** Amostra estrutura aprendida pela distribuicao real. */
 public Estrutura sortearAprendida(){
  List<Estrutura>ps=producoesAprendidas();
  if(ps.isEmpty())return sortear();
  double x=random.nextDouble(),acc=0;
  for(Estrutura e:ps){acc+=e.prob;if(x<acc)return e;}
  return ps.get(0);}}
