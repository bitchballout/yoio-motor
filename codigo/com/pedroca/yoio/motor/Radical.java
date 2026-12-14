package com.pedroca.yoio.motor;
import java.util.*;
/**
 * Stemming pt-BR por regras, inspirado no RSLP (Orengo &amp; Huyck):
 * passos em ordem (advérbio, diminutivo/aumentativo, sufixo nominal,
 * sufixo verbal, plural, vogal final), cada passo no máximo uma vez e
 * sempre com tamanho mínimo de radical pra não comer a palavra
 * (overstemming). É regra pura, sem IA: "cantoras/cantora/cantar/
 * cantando/cantou" caem no mesmo radical "cant", "criação/criar" em
 * "cri", "rapidamente/rápido" em "rapid" — e palavra curta ou exceção
 * ("mais", "português") fica intacta.
 * 11.5: superlativo (lindíssimo->lind), -ança/-ante/-ente
 * (esperança/esperar, importante/importância), futuro
 * (cantarão/cantará/cantar) e plural -ões->-ão (botões/botão,
 * corações/coração) sem comer exceção (lápis, ônibus).
 */
public final class Radical{
 private static final Set<String> EXCECOES=new HashSet<String>(Arrays.asList(
  "mais","pais","depois","atraves","tres","mes","portugues","ingles",
  "frances","japones","chines","lapis","onibus","atlas","virus","deus","gas"));
 // Cada grupo: {sufixo, substituicao, tamanho minimo do radical}.
 // Dentro do grupo vale a primeira regra que casar (maior sufixo antes).
 private static final String[][][] PASSOS={
  // 1) advérbio
  {{"mente","","4"}},
  // 2) diminutivo / aumentativo
  {{"issimos","","3"},{"issimas","","3"},{"issimo","","3"},{"issima","","3"},
   {"zinhos","","3"},{"zinhas","","3"},{"zinho","","3"},{"zinha","","3"},
   {"inhos","","3"},{"inhas","","3"},{"inho","","3"},{"inha","","3"},
   {"zoes","","3"},{"zao","","3"},{"onas","","4"},{"ona","","4"}},
  // 3) sufixo nominal
  {{"acoes","","3"},{"acao","","3"},{"encias","","4"},{"encia","","4"},
   {"ancias","","4"},{"ancia","","4"},{"idades","","4"},{"idade","","4"},
   {"ismos","","4"},{"ismo","","4"},{"istas","","4"},{"ista","","4"},
   {"mentos","","4"},{"mento","","4"},{"agens","","4"},{"agem","","4"},
   {"ezas","","4"},{"eza","","4"},{"uras","","4"},{"ura","","4"},
   {"aveis","","4"},{"avel","","4"},{"iveis","","4"},{"ivel","","4"},
   {"oras","","4"},{"ores","","4"},{"ora","","4"},{"or","","4"},
   {"osas","","4"},{"osos","","4"},{"osa","","4"},{"oso","","4"},
   {"ancas","","4"},{"anca","","4"},{"antes","","4"},{"ante","","4"},
   {"entes","","4"},{"ente","","4"}},
  // 4) sufixo verbal
  {{"ariamos","","3"},{"eriamos","","3"},{"iriamos","","3"},
   {"ariam","","3"},{"eriam","","3"},{"iriam","","3"},
   {"aria","","3"},{"eria","","3"},{"iria","","3"},
   {"asses","","3"},{"esses","","3"},{"isses","","3"},
   {"asse","","3"},{"esse","","3"},{"isse","","3"},
   {"astes","","3"},{"estes","","3"},{"istes","","3"},
   {"aste","","3"},{"este","","3"},{"iste","","3"},
   {"aram","","3"},{"eram","","3"},{"iram","","3"},
   {"ando","","3"},{"endo","","3"},{"indo","","3"},
   {"adas","","3"},{"ados","","3"},{"idas","","3"},{"idos","","3"},
   {"ada","","3"},{"ado","","3"},{"ida","","3"},{"ido","","3"},
   {"ava","","3"},{"eva","","3"},{"iva","","3"},
   {"amos","","3"},{"emos","","3"},{"imos","","3"},
   {"armos","","3"},{"ermos","","3"},{"irmos","","3"},
   {"arem","","3"},{"erem","","3"},{"irem","","3"},
   {"ares","","3"},{"eres","","3"},{"ires","","3"},
   {"arao","","3"},{"erao","","3"},{"irao","","3"},
   {"arei","","3"},{"erei","","3"},{"irei","","3"},
   {"ara","","4"},{"era","","4"},{"ira","","4"},
   {"ou","","3"},{"eu","","3"},{"iu","","3"},{"ei","","3"},
   {"ar","","3"},{"er","","3"},{"ir","","3"}},
  // 5) plural
  {{"oes","ao","3"},{"aes","ao","3"},{"ais","al","3"},{"eis","el","3"},
   {"es","","3"},{"s","","3"}}};
 public static String radical(String palavra){
  String w=Normalizador.canonico(palavra);
  if(w.length()<=3||EXCECOES.contains(w))return w;
  boolean nominalRemoveu=false;
  for(int p=0;p<PASSOS.length;p++){
   // RSLP: se o passo nominal ja cortou, o verbal nao corta de
   // novo (esperanca->esper, nao esp; esperar->esper)
   if(p==3&&nominalRemoveu)continue;
   for(String[] r:PASSOS[p]){
    String suf=r[0];
    if(w.endsWith(suf)&&w.length()-suf.length()>=Integer.parseInt(r[2])){
     w=w.substring(0,w.length()-suf.length())+r[1];
     if(p==2)nominalRemoveu=true;
     break;}}}
  // 6) vogal final fraca: cantora/cantor, musica/musico aproximam
  if(w.length()>=5&&(w.endsWith("a")||w.endsWith("o")||w.endsWith("e")))
   w=w.substring(0,w.length()-1);
  return w;}
 /** Dois termos são "a mesma palavra" pro motor se o radical bate. */
 public static boolean mesmoRadical(String a,String b){
  return radical(a).equals(radical(b));}
 private Radical(){}}
