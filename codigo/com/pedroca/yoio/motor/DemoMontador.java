package com.pedroca.yoio.motor;
/**
 * Demo do montador YIO-2: ele monta palavra/frase/poema/historia
 * a partir do que aprendeu, sem resposta pronta e sem IA.
 * Rodar: java -cp <classes> com.pedroca.yoio.motor.DemoMontador
 */
public final class DemoMontador{
 public static void main(String[]args){
  Motor m=new Motor();
  String[]conversa={
   "o verde neon brilha na tela do celular a noite",
   "a tela guarda a lore secreta do pedroca divo",
   "o pedroca cria o yoio com memoria e regra",
   "a memoria do yoio guarda palavra frase e lore",
   "o neon da noite combina com musica e tela",
   "a musica hyperpop brilha com neon e memoria",
   "o yoio monta frase nova com palavra aprendida",
   "a lore nova nasce da conversa e da memoria",
   "o divo pedroca escreve lore na tela verde",
   "a noite verde guarda musica lore e neon"};
  for(String f:conversa)m.aprenderFrase(f);
  System.out.println("texto de 10 palavras sobre lore:");
  System.out.println(m.responderLocal("monta um texto de 10 palavras sobre lore"));
  System.out.println("\npoema sobre neon:");
  System.out.println(m.responderLocal("faz um poema sobre neon"));
  System.out.println("\nhistoria sobre lore:");
  System.out.println(m.responderLocal("monta uma historia sobre lore"));
  System.out.println("\nvariacoes do mesmo pedido:");
  for(String v:m.montarVariacoes("lore",10,3))System.out.println("- "+v);
  System.out.println("\navaliacao: "+m.montador.avaliar("lore",10,30,null));
  Motor fraco=new Motor();
  fraco.aprenderFrase("o mundo e o planeta terra onde a gente vive");
  System.out.println("corpus fraco (so daria copia): "+fraco.montarTexto("mundo",10));
  System.out.println("tema nunca aprendido: "+m.montarTexto("fisica quantica",10));}
 private DemoMontador(){}}
