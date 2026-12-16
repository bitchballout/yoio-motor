package com.pedroca.yoio.motor;
import java.util.*;
/**
 * 12.5: acolhimento local pra conversa comum de pessoa normal.
 *
 * O teste "pessoa normal" da 12.4 achou o buraco: "hoje estou
 * cansada" e "não dormi nada" devolviam null no motor (a regra do
 * app só cobria "estou cansado" masculino, frase exata). Aqui a
 * leitura é do motor: cansaço, sono e tristeza em qualquer gênero,
 * com prefixo ("hoje..."), gíria ("tô exausta") e negação lida com
 * escopo ("não estou cansada" NÃO acolhe). Rota é sempre conversa,
 * nunca pesquisa. Resposta varia de verdade: o Motor passa um
 * contador e a escolha roda entre as variantes do tipo, sem cair
 * na mesma frase pronta toda vez.
 *
 * "Cansado de X" figurado (cansada de trabalhar) não recebe conselho
 * de dormir: recebe acolhimento do peso daquilo. Dor/machucado não
 * é daqui: quem trata é Perigo/Solucoes, antes, sem regressão.
 */
public final class Acolhimento{
 public enum Tipo{CANSACO,SONO,TRISTEZA,ANSIEDADE,FIGURADO}

 /** Tipo de acolhimento da frase, ou null se não é pra acolher. */
 public static Tipo detectar(String raw){
  if(raw==null)return null;
  String t=Leitura.desalongarFrase(Normalizador.canonico(raw));
  if(t.length()==0)return null;
  // figurado primeiro: "cansada de trabalhar" nao e sono.
  // "cansada de nao dormir" continua sendo sono de verdade.
  if(t.matches(".*\\bcansad[oa]s? de (?!nao dormir\\b|dormir mal\\b).*")
     &&!negado(t,"cansado")&&!negado(t,"cansada"))
   return Tipo.FIGURADO;
  if(sono(t))return Tipo.SONO;
  if(cansaco(t))return Tipo.CANSACO;
  if(tristeza(t))return Tipo.TRISTEZA;
  if(ansiedade(t))return Tipo.ANSIEDADE;
  return null;}

 private static boolean negado(String t,String alvo){
  return Negacao.negada(t,alvo);}
 private static boolean tem(String t,String regex){
  return t.matches(".*\\b(?:"+regex+")\\b.*");}

 private static boolean sono(String t){
  if(tem(t,"nao dormi|sem dormir|dormi (mal|pouco|nada|quase nada)"
     +"|nao consegui dormir|insonia|noite em claro"))
   return true;
  if(tem(t,"com (muito |bastante )?sono|muito sono|sono demais"
     +"|sonolent[oa]s?|caindo de sono|morrendo de sono")
     &&!negado(t,"sono"))return true;
  return false;}

 private static boolean cansaco(String t){
  for(String w:new String[]{"cansado","cansada","cansados","cansadas",
      "exausto","exausta","esgotado","esgotada","quebrado","quebrada"})
   if(tem(t,w)&&!negado(t,w))return true;
  if(tem(t,"sem energia|sem forcas|corpo pesado|so o po")
     &&!t.contains("nao estou sem"))return true;
  return false;}

 private static boolean tristeza(String t){
  for(String w:new String[]{"triste","tristes","chorando","deprimido",
      "deprimida","pra baixo","para baixo"})
   if(tem(t,w)&&!negado(t,w))return true;
  if(tem(t,"estou mal|to mal|estava mal|tava mal|vontade de chorar"
     +"|querendo chorar|me sentindo mal|sentindo triste"))
   return true;
  return false;}

 private static boolean ansiedade(String t){
  for(String w:new String[]{"ansioso","ansiosa","nervoso","nervosa",
      "apreensivo","apreensiva"})
   if(tem(t,w)&&!negado(t,w))return true;
  return false;}

 private static final String[][]VARIANTES={
  // CANSACO
  {"poxa, esse cansaço pesa. consegue descansar um pouco agora?",
   "descansa um pouco, sem pressa. eu guardo o assunto pra depois.",
   "corpo cansado pede pausa mesmo. quer papo leve ou prefere descansar?",
   "aff, dia puxado então. deita um pouco se der, eu fico por aqui."},
  // SONO
  {"dormir nada desmonta o dia mesmo. quer papo leve ou prefere tentar descansar?",
   "poxa, noite mal dormida cobra caro. consegue tirar um cochilo hoje?",
   "sem dormir direito ninguém rende. quer que eu pegue leve na conversa?",
   "sono atrasado pesa na cabeça. descansa quando der, eu não sumo."},
  // TRISTEZA
  {"sinto muito que tu tá assim. quer me contar o que pegou? fico aqui.",
   "poxa. me conta o que aconteceu, sem pressa de resumir.",
   "tô aqui contigo. quer desabafar um pouco ou só distrair a cabeça?",
   "dia ruim acontece, mas não precisa passar por ele em silêncio. o que pegou?"},
  // ANSIEDADE
  {"respira comigo: inspira, segura, solta devagar. quer falar do que é?",
   "calma, um passo de cada vez. o que tá apertando mais agora?",
   "ansiedade aperta mesmo. quer contar ou prefere distrair um pouco?"},
  // FIGURADO (cansado de X)
  {"cansar disso também esgota, de outro jeito. o que mais tá pesando nisso?",
   "entendo, uma hora cansa mesmo. é o tanto que se repete ou o jeito que vem?",
   "poxa, isso drena. quer desabafar ou pensar junto num respiro?"}};

 /** Resposta acolhedora variada; variacao roda entre as frases. */
 public static String responder(String raw,int variacao){
  Tipo tipo=detectar(raw);
  if(tipo==null)return null;
  String[]opcoes=VARIANTES[tipo.ordinal()];
  int i=Math.floorMod(variacao+Math.abs(raw.hashCode()%opcoes.length),
   opcoes.length);
  return opcoes[i];}
 private Acolhimento(){}}
