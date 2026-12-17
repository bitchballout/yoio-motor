package com.pedroca.yoio.motor;
/**
 * 13.1: variantes DE MODELO do YIO-3 (nao confundir com as
 * variantes de frase do !variantes, que continuam existindo).
 *
 * A pessoa escolhe nas Configuracoes ou com !modelo, a escolha
 * fica salva no aparelho e muda o comportamento de verdade:
 *  - Leve:   poucas candidatas no reranking, frase mais curta,
 *            autonomia quieta — celular fraco / bateria.
 *  - Normal: o equilibrio de sempre (padrao de quem ja usa).
 *  - Max:    muitas candidatas, PCFG/variantes mais exploradas,
 *            contexto mais fundo, frase mais elaborada, mais lento.
 * 13.3: rodadas de opiniao reduzidas (corpus treinado maior
 * deixava opiniao em ~9s no harness; meta e responder rapido).
 * Trocar de variante nao apaga memoria nem conta: so muda os
 * parametros de montagem. Sem IA nas tres: regra + Markov.
 */
public final class VarianteModelo{
 public final String id;            // leve | normal | max
 public final String nome;          // YIO-3 Leve ...
 public final String curto;         // Leve | Normal | Max
 public final String descricao;     // 1 linha pra pessoa normal
 public final int candidatas;       // candidatas no reranking
 public final int rodadasOpiniao;   // tentativas montando opiniao
 public final int[] tamanhosOpiniao;// palavras-alvo da opiniao
 public final int temasContexto;    // temas quentes no vies
 public final int variantesFrase;   // quantas o !variantes mostra
 public final int frasesHistoria;   // frases da historia montada
 public final int tetoPalavras;     // teto de palavras da montagem
 public final long autonomiaSilencioMs;
 public final long autonomiaCooldownMs;
 public final long monologoIntervaloMs;

 private VarianteModelo(String id,String curto,String descricao,
   int candidatas,int rodadasOpiniao,int[] tamanhosOpiniao,
   int temasContexto,int variantesFrase,int frasesHistoria,
   int tetoPalavras,long silencio,long cooldown,long monologo){
  this.id=id;this.curto=curto;this.nome="YIO-3 "+curto;
  this.descricao=descricao;this.candidatas=candidatas;
  this.rodadasOpiniao=rodadasOpiniao;
  this.tamanhosOpiniao=tamanhosOpiniao;
  this.temasContexto=temasContexto;
  this.variantesFrase=variantesFrase;
  this.frasesHistoria=frasesHistoria;
  this.tetoPalavras=tetoPalavras;
  this.autonomiaSilencioMs=silencio;
  this.autonomiaCooldownMs=cooldown;
  this.monologoIntervaloMs=monologo;}

 public static final VarianteModelo LEVE=new VarianteModelo(
  "leve","Leve","rápido e quietinho, pra celular fraco e bateria",
  2,2,new int[]{8,9,7},1,3,2,9,
  120000L,30L*60*1000,30000L);
 public static final VarianteModelo NORMAL=new VarianteModelo(
  "normal","Normal","o equilíbrio de sempre",
  5,3,new int[]{10,9,11},3,5,3,16,
  Autonomia.SILENCIO_MS,Autonomia.COOLDOWN_MS,
  Autonomia.MONOLOGO_INTERVALO_MS);
 public static final VarianteModelo MAX=new VarianteModelo(
  "max","Max","pensa mais antes de falar, frase mais elaborada",
  12,8,new int[]{12,11,13,10},8,8,5,20,
  25000L,5L*60*1000,8000L);
 public static final VarianteModelo[] TODAS={LEVE,NORMAL,MAX};

 /** Id salvo / texto da pessoa -> variante. Desconhecido = Normal. */
 public static VarianteModelo de(String texto){
  if(texto==null)return NORMAL;
  String t=Normalizador.canonico(texto).trim();
  t=t.replace("yio-3","").replace("yio 3","").trim();
  if(t.equals("leve")||t.equals("lite")||t.equals("rapido")
    ||t.equals("economico")||t.equals("bateria"))return LEVE;
  if(t.equals("max")||t.equals("maximo")||t.equals("maxima")
    ||t.equals("turbo")||t.equals("forte"))return MAX;
  return NORMAL;}
 public boolean ehLeve(){return this==LEVE;}
 public boolean ehMax(){return this==MAX;}
 /** Palavras da montagem respeitando o teto da variante. */
 public int palavrasMontagem(int pedidas){
  return Math.max(4,Math.min(pedidas,tetoPalavras));}
 /** Lista simples pra pessoa normal, marcando a atual. */
 public String listaComAtual(){
  StringBuilder sb=new StringBuilder();
  for(VarianteModelo v:TODAS){
   if(sb.length()>0)sb.append("\n");
   sb.append(v==this?"● ":"○ ").append(v.nome)
     .append(" — ").append(v.descricao);}
  return sb.toString();}
 public String toString(){return nome;}}
