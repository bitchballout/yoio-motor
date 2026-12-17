package com.pedroca.yoio.motor;
import java.util.*;
/**
 * YIO-3: o pipeline inteiro da ideia a frase.
 * 1 Ideia: Relacoes descobre o que o tema puxa (cafe -> acordar).
 * 2 Esqueleto: GramaticaPCFG sorteia/ordena estruturas.
 * 3 Escrita: RealizadorPt preenche/conjuga; MarkovBidirecional
 *   cresce uma variante livre ao redor do tema.
 * 4 Filtro: Tabu de Blocos valida concordancia/encaixe e o
 *   anti-repeticao descarta o que o yoio acabou de dizer.
 * Variantes: a mesma ideia em estruturas diferentes, reranqueadas
 * (relacao forte + encaixe completo primeiro), sem repetir recente.
 */
public final class Variantes{
 private final Relacoes relacoes;
 private final MarkovBidirecional bidirecional;
 public Variantes(Relacoes r,MarkovBidirecional b){
  relacoes=r;bidirecional=b;}
 /** Melhor frase da ideia (estrutura mais provavel que passa). */
 public String montar(String tema,List<String>recentes){
  List<String>v=gerar(tema,1,recentes);
  return v.isEmpty()?null:v.get(0);}
 /** Ate quantas variantes distintas da mesma ideia. */
 public List<String>gerar(String tema,int quantas,
   List<String>recentes){
  List<String>out=new ArrayList<String>();
  if(tema==null||tema.trim().isEmpty())return out;
  String t=Normalizador.canonico(tema).trim();
  // 1) ideia: relacao verbal mais forte do tema
  String relacao=null;
  for(String r:relacoes.descobrir(t))
   if(RealizadorPt.ehInfinitivo(r)){relacao=r;break;}
  if(relacao==null)return out; // sem ideia, nao inventa relacao
  // 2+3) esqueletos da PCFG realizados, em ordem de probabilidade
  List<String>candidatas=new ArrayList<String>();
  for(GramaticaPCFG.Estrutura e:new GramaticaPCFG().ordenadas())
   candidatas.add(RealizadorPt.realizar(e,t,relacao));
  // 3b) variante livre do Markov bidirecional ao redor do tema
  String livre=bidirecional==null?null
   :bidirecional.gerarAoRedor(t.split(" ")[0],3);
  // 13.2: variante livre so entra se falar da ideia (tema +
  // relacao/verbo conhecido), senao e frase solta do corpus
  if(livre!=null){
   String cl=Normalizador.canonico(livre);
   String primeira=cl.split(" ")[0];
   if(cl.contains(t.split(" ")[0])&&cl.split(" ").length<=8
     &&(primeira.equals("eu")||primeira.equals("sem")
       ||primeira.equals(t.split(" ")[0]))
     &&(cl.contains(relacao)||cl.contains("ajuda")
       ||cl.contains("preciso")||cl.contains("quero")))
    candidatas.add(livre);}
  // 4) filtro: concordancia do Tabu + nao repetir recente/nem si
  List<String>validas=new ArrayList<String>();
  for(String c:candidatas){
   if(c==null||validas.contains(c))continue;
   Blocos.Quadro tab=new Blocos().analisar(c,null,null,null,null,null);
   if(!tab.concordanciaOk())continue;
   if(recentes!=null&&Reranking.repete(c,recentes))continue;
   validas.add(c);}
  // reranking: encaixe completo primeiro, ordem da PCFG desempata
  Collections.sort(validas,new Comparator<String>(){
   public int compare(String a,String b){
    return Integer.compare(pontos(b),pontos(a));}});
  for(String v:validas){
   if(out.size()>=Math.max(1,quantas))break;
   out.add(v);}
  return out;}
 /** 13.2: opiniao pela PCFG — sorteia estruturas de opiniao
  * (semente = variacao da conversa, reproduzivel no teste),
  * realiza com tema+avaliacao+relacao e filtra concordancia/
  * repeticao igual as variantes. Sem relacao, motivo generico
  * ligado ao tema, sem inventar fato. */
 public List<String>opiniao(String tema,String avaliacao,int quantas,
   List<String>recentes,int semente){
  List<String>out=new ArrayList<String>();
  if(tema==null||tema.trim().isEmpty())return out;
  String t=Normalizador.canonico(tema).trim();
  String relacao=null;
  for(String r:relacoes.descobrir(t))
   if(RealizadorPt.ehInfinitivo(r)){relacao=r;break;}
  GramaticaPCFG pcfg=new GramaticaPCFG(1000L+semente);
  for(int i=0;i<Math.max(quantas,4)*2&&out.size()<quantas;i++){
   GramaticaPCFG.Estrutura e=i<GramaticaPCFG.PRODUCOES_OPINIAO.length
    ?GramaticaPCFG.PRODUCOES_OPINIAO[
      Math.floorMod(i+semente,GramaticaPCFG.PRODUCOES_OPINIAO.length)]
    :pcfg.sortearOpiniao();
   String c=RealizadorPt.realizarOpiniao(e,t,avaliacao,relacao);
   if(c==null||out.contains(c))continue;
   Blocos.Quadro tab=new Blocos().analisar(c,null,null,null,null,null);
   if(!tab.concordanciaOk())continue;
   if(recentes!=null&&Reranking.repete(c,recentes))continue;
   out.add(c);}
  return out;}
 private int pontos(String frase){
  Blocos.Quadro tab=new Blocos().analisar(frase,null,null,null,null,null);
  int p=tab.encaixesOk()*2;
  if(tab.encaixesOk()==tab.encaixesTotal())p+=3;
  return p;}}
