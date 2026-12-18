package com.pedroca.yoio.motor;
import java.util.*;
/**
 * Markov n-gram de verdade, sem IA: contagens de ordem 3, 2 e 1
 * (4-gram, trigram, bigram) + unigram, combinadas por
 * interpolação (backoff suave): P = .55·P4 + .25·P3 + .15·P2 +
 * .05·P1, renormalizado sobre as candidatas. Contexto longo manda
 * quando existe; sem ele, recua sem zerar a chance das outras
 * continuações. Contagens guardadas prontas: gerar não reconta.
 * 13.8 treino forte: aprenderPeso (corpus de fabrica pesa mais
 * que frase gerada, conversa pesa no meio) e vies de tema/
 * relacao — transicao pra palavra ligada ao tema pesa 3x, igual
 * ao Montador. E assim que o Markov gera NO tema, nao solto.
 */
public final class Markov{
 private final Map<String,Map<String,Integer>>quad=new HashMap<String,Map<String,Integer>>();
 private final Map<String,Map<String,Integer>>tri=new HashMap<String,Map<String,Integer>>();
 private final Map<String,Map<String,Integer>>bi=new HashMap<String,Map<String,Integer>>();
 private final Map<String,Integer>uni=new HashMap<String,Integer>();
 private final Map<String,Integer>quadTotal=new HashMap<String,Integer>();
 private final Map<String,Integer>triTotal=new HashMap<String,Integer>();
 private final Map<String,Integer>biTotal=new HashMap<String,Integer>();
 private int uniTotal=0;
 // 13.8: vies de tema/relacao da sessao ou do pedido (!gera)
 private final Set<String>viesTema=new HashSet<String>();
 private final Set<String>viesRadicais=new HashSet<String>();
 private final Random rnd;
 public Markov(){this(new Random());}
 public Markov(long semente){this(new Random(semente));}
 private Markov(Random rnd){this.rnd=rnd;}
 /** 12.4 limpar tudo: contagens aprendidas saem. */
 public void limpar(){
  quad.clear();tri.clear();bi.clear();uni.clear();
  quadTotal.clear();triTotal.clear();biTotal.clear();uniTotal=0;
  viesTema.clear();viesRadicais.clear();}
 /** 13.8: tema/relações que pesam 3x na próxima palavra. */
 public void definirViesTema(Collection<String>temaRelacoes){
  viesTema.clear();viesRadicais.clear();
  if(temaRelacoes==null)return;
  for(String t:temaRelacoes)if(t!=null)
   for(String w:Normalizador.tokens(t))if(w.length()>1){
    viesTema.add(w);viesRadicais.add(Radical.radical(w));}}
 public boolean temVies(String palavra){
  return palavra!=null&&(viesTema.contains(palavra)
   ||viesRadicais.contains(Radical.radical(palavra)));}
 /** Transições aprendidas (ordem 3+2+1) e vocabulário: placar. */
 public int transicoes(){
  int n=0;
  for(Map<String,Integer>m:quad.values())n+=m.size();
  for(Map<String,Integer>m:tri.values())n+=m.size();
  for(Map<String,Integer>m:bi.values())n+=m.size();
  return n;}
 public int vocabulario(){return uni.size();}
 private static void contar(Map<String,Map<String,Integer>>m,
   Map<String,Integer>tot,String k,String v,int peso){
  Map<String,Integer>c=m.get(k);
  if(c==null){c=new HashMap<String,Integer>();m.put(k,c);}
  Integer n=c.get(v);c.put(v,(n==null?0:n)+peso);
  Integer t=tot.get(k);tot.put(k,(t==null?0:t)+peso);}
 public void aprender(String frase){aprenderPeso(frase,1);}
 /** 13.8: peso do treino — fabrica 3, conversa 2, gerada 1. */
 public void aprenderPeso(String frase,int peso){
  if(peso<1)peso=1;
  List<String>w=Normalizador.tokens(frase);
  for(int i=0;i<w.size();i++){
   Integer n=uni.get(w.get(i));
   uni.put(w.get(i),(n==null?0:n)+peso);uniTotal+=peso;
   if(i+1<w.size())contar(bi,biTotal,w.get(i),w.get(i+1),peso);
   if(i+2<w.size())contar(tri,triTotal,w.get(i)+" "+w.get(i+1),w.get(i+2),peso);
   if(i+3<w.size())contar(quad,quadTotal,
    w.get(i)+" "+w.get(i+1)+" "+w.get(i+2),w.get(i+3),peso);}}
 public void aprenderTexto(String texto,int peso){
  if(texto==null)return;
  for(String f:texto.split("[.!?\\n]"))aprenderPeso(f,peso);}
 private static double prob(Map<String,Map<String,Integer>>m,
   Map<String,Integer>tot,String ctx,String cand){
  if(ctx==null)return 0;
  Map<String,Integer>c=m.get(ctx);if(c==null)return 0;
  Integer n=c.get(cand);Integer t=tot.get(ctx);
  return (n==null||t==null||t==0)?0:(double)n/t;}
 /** P(candidata | contexto) interpolada 4/3/2/1-gram, sem renormalizar. */
 public double probabilidade(List<String>contexto,String candidata){
  int n=contexto.size();
  String c3=n>=3?contexto.get(n-3)+" "+contexto.get(n-2)+" "+contexto.get(n-1):null;
  String c2=n>=2?contexto.get(n-2)+" "+contexto.get(n-1):null;
  String c1=n>=1?contexto.get(n-1):null;
  Integer u=uni.get(candidata);
  double p1=(u==null||uniTotal==0)?0:(double)u/uniTotal;
  return 0.55*prob(quad,quadTotal,c3,candidata)
   +0.25*prob(tri,triTotal,c2,candidata)
   +0.15*prob(bi,biTotal,c1,candidata)+0.05*p1;}
 /** Distribuição interpolada das próximas palavras, renormalizada. */
 public Map<String,Double> distribuicao(List<String>contexto){
  int n=contexto.size();Set<String>cands=new HashSet<String>();
  if(n>=3)coletar(quad,contexto.get(n-3)+" "+contexto.get(n-2)+" "+contexto.get(n-1),cands);
  if(n>=2)coletar(tri,contexto.get(n-2)+" "+contexto.get(n-1),cands);
  if(n>=1)coletar(bi,contexto.get(n-1),cands);
  Map<String,Double>out=new HashMap<String,Double>();
  double soma=0;
  for(String cand:cands){
   double p=probabilidade(contexto,cand);
   if(temVies(cand))p*=3.0; // 13.8: tema/relação pesa 3x
   if(p>0){out.put(cand,p);soma+=p;}}
  if(soma>0)for(Map.Entry<String,Double>e:out.entrySet())
   e.setValue(e.getValue()/soma);
  return out;}
 private static void coletar(Map<String,Map<String,Integer>>m,String ctx,
   Set<String>cands){
  Map<String,Integer>c=m.get(ctx);if(c!=null)cands.addAll(c.keySet());}
 /** Próxima palavra mais provável (interpolação, não só trigram). */
 public String provavel(String anterior,String atual){
  List<String>ctx=new ArrayList<String>();
  if(anterior!=null)ctx.add(anterior);
  if(atual!=null)ctx.add(atual);
  String melhor=null;double maior=0;
  for(Map.Entry<String,Double>e:distribuicao(ctx).entrySet())
   if(e.getValue()>maior){maior=e.getValue();melhor=e.getKey();}
  return melhor;}
 public String gerar(String semente,int maxPalavras){
  List<String>w=Normalizador.tokens(semente);if(w.isEmpty())return null;
  List<String>out=new ArrayList<String>(w);
  while(out.size()<maxPalavras){
   Map<String,Double>dist=distribuicao(out);
   if(dist.isEmpty())break;
   double r=rnd.nextDouble(),acc=0;String prox=null;
   for(Map.Entry<String,Double>e:dist.entrySet()){
    acc+=e.getValue();if(r<acc){prox=e.getKey();break;}}
   if(prox==null)break;
   if(out.size()>=2&&prox.equals(out.get(out.size()-1))
     &&prox.equals(out.get(out.size()-2)))break;
   // 13.8: palavra de conteudo nao repete em loop na geracao
   int vezes=0;for(String x:out)if(x.equals(prox))vezes++;
   if(vezes>=2&&prox.length()>3)break;
   out.add(prox);}
  // nao termina pendurado em artigo/preposicao
  while(out.size()>3&&Montador.pendurada(out.get(out.size()-1)))
   out.remove(out.size()-1);
  StringBuilder sb=new StringBuilder();
  for(String x:out){if(sb.length()>0)sb.append(' ');sb.append(x);}
  return sb.toString();}}
