package com.pedroca.yoio.motor;
import java.util.*;
/**
 * Markov n-gram de verdade, sem IA: contagens de 4-gram (3 palavras
 * de contexto), trigram, bigram e unigram, combinadas por
 * interpolação (backoff suave): P = .55·P4 + .25·P3 + .15·P2 +
 * .05·P1, renormalizado sobre as candidatas. Contexto longo manda
 * quando existe; sem ele, recua sem zerar a chance das outras
 * continuações. Contagens guardadas prontas: gerar não reconta.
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
 private final Random rnd;
 public Markov(){this(new Random());}
 public Markov(long semente){this(new Random(semente));}
 private Markov(Random rnd){this.rnd=rnd;}
 /** 12.4 limpar tudo: contagens aprendidas saem. */
 public void limpar(){
  quad.clear();tri.clear();bi.clear();uni.clear();
  quadTotal.clear();triTotal.clear();biTotal.clear();uniTotal=0;}
 private static void contar(Map<String,Map<String,Integer>>m,
   Map<String,Integer>tot,String k,String v){
  Map<String,Integer>c=m.get(k);
  if(c==null){c=new HashMap<String,Integer>();m.put(k,c);}
  Integer n=c.get(v);c.put(v,n==null?1:n+1);
  Integer t=tot.get(k);tot.put(k,t==null?1:t+1);}
 public void aprender(String frase){List<String>w=Normalizador.tokens(frase);
  for(int i=0;i<w.size();i++){
   Integer n=uni.get(w.get(i));uni.put(w.get(i),n==null?1:n+1);uniTotal++;
   if(i+1<w.size())contar(bi,biTotal,w.get(i),w.get(i+1));
   if(i+2<w.size())contar(tri,triTotal,w.get(i)+" "+w.get(i+1),w.get(i+2));
   if(i+3<w.size())contar(quad,quadTotal,
    w.get(i)+" "+w.get(i+1)+" "+w.get(i+2),w.get(i+3));}}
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
   out.add(prox);}
  StringBuilder sb=new StringBuilder();
  for(String x:out){if(sb.length()>0)sb.append(' ');sb.append(x);}
  return sb.toString();}}
