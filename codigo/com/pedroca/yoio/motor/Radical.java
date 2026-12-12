package com.pedroca.yoio.motor;
/**
 * YIO-2: radical leve pt-BR inspirado no RSLP (Orengo & Huyck).
 * Nao e o RSLP completo (199 regras): e a versao curta e segura —
 * plural, diminutivo, adverbio, sufixo de nome/verbo comum e vogal
 * final, sempre com tamanho minimo de radical pra nao comer a
 * palavra (overstemming). Serve pra "cantoras" casar com "cantora"
 * e "produziu/produzindo" se aproximarem sem virar outra palavra.
 */
public final class Radical{
 private static final String[][] REGRAS={
  // {sufixo, substituicao, tamanho minimo do radical}
  {"oes","ao","3"},{"aes","ao","3"},{"ais","al","3"},{"eis","el","3"},
  {"inhos","","3"},{"inhas","","3"},{"inho","","3"},{"inha","","3"},
  {"mente","","4"},{"idade","","4"},{"idades","","4"},
  {"ando","","3"},{"endo","","3"},{"indo","","3"},
  {"aram","","3"},{"eram","","3"},{"iram","","3"},
  {"ava","","3"},{"eva","","3"},{"iva","","3"},
  {"ou","","3"},{"eu","","3"},{"iu","","3"},
  {"ar","","3"},{"er","","3"},{"ir","","3"},
  {"es","","3"},{"s","","3"}};
 public static String radical(String palavra){
  String w=Normalizador.canonico(palavra);
  if(w.length()<=3)return w;
  for(String[] r:REGRAS){
   String suf=r[0];
   if(w.endsWith(suf)&&w.length()-suf.length()>=Integer.parseInt(r[2])){
    w=w.substring(0,w.length()-suf.length())+r[1];break;}}
  // vogal final fraca: cantora/cantor aproximam, mas so com radical >=4
  if(w.length()>=5&&(w.endsWith("a")||w.endsWith("o")||w.endsWith("e")))
   w=w.substring(0,w.length()-1);
  return w;}
 private Radical(){}}

