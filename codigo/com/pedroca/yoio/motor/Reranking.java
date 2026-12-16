package com.pedroca.yoio.motor;
import java.util.*;
/**
 * 12.2: reranking de candidatas pos-geracao, sem IA.
 *
 * Em vez de devolver a primeira frase que o Markov/Montador/Blocos
 * montou, o Motor gera 5 candidatas em memoria e esta classe
 * pontua cada uma com score deterministico:
 *   +3  contem a entidade ou o tema quente atual da sessao
 *   +2  passa na validacao de encaixe completo do Tabu de Blocos
 *       (todos os encaixes ok, concordancia ok e nao termina em
 *       preposicao/artigo/conjuncao solta)
 *   -4  alta sobreposicao lexical com uma das ultimas 2 respostas
 *       do bot: Jaccard dos radicais de conteudo >= 0.5
 * Devolve so a maior pontuacao; empate fica com a primeira
 * candidata da lista (desempate deterministico, sem sorteio aqui).
 * A anti-copia/novidade do Montador continua valendo antes: o
 * reranking so escolhe entre candidatas que ja passaram nela.
 */
public final class Reranking{
 public static final int PONTOS_TEMA=3;
 public static final int PONTOS_ENCAIXE=2;
 public static final int PENALIDADE_REPETICAO=-4;
 /** Limiar de "alta sobreposicao": Jaccard de radicais >= 0.5. */
 public static final double LIMIAR_SOBREPOSICAO=0.5;
 /** Palavra que nao fecha frase: preposicao/artigo/conjuncao solta. */
 private static final Set<String>SOLTAS=new HashSet<String>(Arrays.asList(
  "a","o","as","os","um","uma","uns","umas","de","do","da","dos","das",
  "em","no","na","nos","nas","com","sem","pra","para","por","pelo","pela",
  "e","mas","ou","que","porque","pois","se","como","ao","aos","meu","minha",
  "seu","sua","esse","essa","este","esta","eu","ele","ela","voce","vc"));
 private Reranking(){}

 /** Score deterministico de uma candidata. */
 public static int pontuar(String candidata,
   Collection<String>temaEntidade,List<String>ultimasRespostas,
   Blocos blocos,Dicionario dic){
  if(candidata==null||candidata.trim().length()==0)return Integer.MIN_VALUE;
  int pontos=0;
  if(contemTema(candidata,temaEntidade))pontos+=PONTOS_TEMA;
  if(encaixeCompleto(candidata,blocos,dic))pontos+=PONTOS_ENCAIXE;
  if(repete(candidata,ultimasRespostas))pontos+=PENALIDADE_REPETICAO;
  return pontos;}

 /** Escolhe a candidata de maior score; empate = primeira. */
 public static String escolher(List<String>candidatas,
   Collection<String>temaEntidade,List<String>ultimasRespostas,
   Blocos blocos,Dicionario dic){
  if(candidatas==null||candidatas.isEmpty())return null;
  String melhor=null;int melhorPontos=Integer.MIN_VALUE;
  for(String c:candidatas){
   if(c==null||c.trim().length()==0)continue;
   int pontos=pontuar(c,temaEntidade,ultimasRespostas,blocos,dic);
   if(melhor==null||pontos>melhorPontos){melhor=c;melhorPontos=pontos;}}
  return melhor;}

 /** Tema/entidade aparece na frase (palavra ou mesmo radical)? */
 public static boolean contemTema(String frase,
   Collection<String>temaEntidade){
  if(frase==null||temaEntidade==null||temaEntidade.isEmpty())return false;
  Set<String>palavras=new HashSet<String>(Montador.palavras(frase));
  Set<String>radicais=new HashSet<String>();
  for(String w:palavras)radicais.add(Radical.radical(w));
  for(String tema:temaEntidade)if(tema!=null)
   for(String w:Montador.palavras(tema))
    if(w.length()>1&&(palavras.contains(w)
      ||radicais.contains(Radical.radical(w))))return true;
  return false;}

 /** Encaixe completo do Tabu: toda peca encaixa na seguinte,
  * concordancia basica ok e a frase nao termina pendurada. */
 public static boolean encaixeCompleto(String frase,Blocos blocos,
   Dicionario dic){
  List<String>w=Montador.palavras(frase==null?"":frase);
  if(w.size()<3)return false;
  if(SOLTAS.contains(w.get(w.size()-1)))return false;
  Blocos tabu=blocos!=null?blocos:new Blocos();
  Blocos.Quadro q=tabu.analisar(frase,"conversa",null,null,dic,null);
  if(q.palavras.size()<3)return false;
  Blocos.Classe ultima=q.palavras.get(q.palavras.size()-1).classe;
  if(ultima==Blocos.Classe.LIGACAO||ultima==Blocos.Classe.NEGACAO
   ||ultima==Blocos.Classe.PERGUNTA)return false;
  return q.encaixesOk()==q.encaixesTotal()&&q.concordanciaOk();}

 /** Jaccard dos radicais de conteudo com cada uma das ultimas 2. */
 public static boolean repete(String candidata,
   List<String>ultimasRespostas){
  if(candidata==null||ultimasRespostas==null)return false;
  Set<String>meus=radicaisConteudo(candidata);
  if(meus.isEmpty())return false;
  int olhadas=0;
  for(int i=ultimasRespostas.size()-1;i>=0&&olhadas<2;i--,olhadas++){
   Set<String>dela=radicaisConteudo(ultimasRespostas.get(i));
   if(dela.isEmpty())continue;
   int comum=0;for(String r:meus)if(dela.contains(r))comum++;
   int uniao=meus.size()+dela.size()-comum;
   if(uniao>0&&(double)comum/uniao>=LIMIAR_SOBREPOSICAO)return true;}
  return false;}

 static Set<String>radicaisConteudo(String frase){
  Set<String>out=new HashSet<String>();
  if(frase==null)return out;
  for(String w:Montador.palavras(frase))
   if(w.length()>2&&!SOLTAS.contains(w))out.add(Radical.radical(w));
  return out;}}
