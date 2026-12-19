package com.pedroca.yoio.motor;
import java.util.*;
/** Gíria da rua/internet: mandrake, cria e tudo que rola. */
public final class Giria{
 private static final Map<String,String> M=new LinkedHashMap<String,String>();
 static{
  String[][] pares={
   {"mandrake","moleque estiloso da quebrada"},{"cria","quem é da quebrada, cria do lugar"},
   {"quebrada","bairro, comunidade"},{"favela","comunidade"},{"baile","festa funk"},
   {"fluxo","baile de rua"},{"rolê","saída com os amigos"},{"role","saída com os amigos"},
   {"parça","parceiro, amigo"},{"parca","parceiro, amigo"},{"mano","amigo, cara"},
   {"veio","cara, amigo (gíria)"},{"vei","cara, amigo (gíria)"},{"amg","amigo/amiga"},
   {"slk","se liga, presta atenção"},{"pprt","papo reto, verdade"},{"sla","sei lá"},
   {"mds","meu Deus"},{"vey","cara (espanto)"},{"gag","chocado, sem palavras"},
   {"flopou","fracassou"},{"hitou","fez sucesso"},{"viralizou","se espalhou muito"},
   {"deu ruim","algo deu errado"},{"deu bom","algo deu certo"},{"ta osso","está difícil"},
   {"ta suave","está tranquilo"},{"foi de base","se deu mal"},{"cabuloso","impressionante"},
   {"brabo","muito bom, forte"},{"zika","muito bom (gíria)"},{"top","muito bom"},
   {"da hora","legal"},{"dahora","legal"},{"maneiro","legal"},{"sinistro","impressionante"},
   {"bagulho","coisa, negócio"},{"treta","confusão, briga"},{"corre","trabalho, esforço"},
   {"grana","dinheiro"},{"mango","dinheiro"},{"pila","dinheiro"},{"conto","mil reais (gíria antiga)"},
   {"mina","garota"},{"mina de fé","garota confiável"},{"boy","garoto"},{"novinha","garota jovem"},
   {"lance","ficar com alguém"},{"ficante","quem fica sem namorar"},{"crush","paixãozinha"},
   {"ship","torcer por casal"},{"lore","história do universo"},{"canon","oficial na história"},
   {"fandom","comunidade de fãs"},{"stan","fã obcecado"},{"bias","favorito do grupo"},
   {"comeback","retorno com lançamento"},{"debut","estreia"},{"aesthetic","estética"},
   {"vibe","clima"},{"mood","estado de espírito"},{"cringe","vergonha alheia"},
   {"fomo","medo de perder algo"},{"ghosting","sumir da conversa"},{"hype","empolgação"},
   {"spoiler","revelação antecipada"},{"meme","imagem engraçada que se espalha"},
   {"trend","tendência"},{"edit","montagem de vídeo/foto"},{"fancam","vídeo focado em alguém"},
   {"67","número meme nosso"},{"euem","resposta seca de estranhamento"},
   {"concordo","palavra de concordar: acho que sim, tu tá certo"},
   {"concordar","dizer que sim, que a outra pessoa tá certa"},
   {"ta","tá: concordância curta, tipo ok/fechou"},
   {"ta bom","concordo, combinado, pode deixar"},
   {"ta certo","concordo, isso mesmo"},
   {"fechou","concordância: combinado, tá feito"},
   {"combinado","concordância: acertado entre a gente"},
   {"discordo","o contrário de concordo: não acho que sim"},
   {"tô cagando","não tô nem aí"},{"to cagando","não tô nem aí"},
   {"me machuquei","se feriu, precisa de cuidado"},{"socorro","pedido de ajuda urgente"},
   {"vc","você"},{"vcs","vocês"},{"tb","também"},{"tbm","também"},{"pq","porque"},
   {"hj","hoje"},{"agr","agora"},{"dps","depois"},{"blz","beleza, tudo certo"},
   {"vlw","valeu, obrigado"},{"obg","obrigado"},{"pfv","por favor"},{"sdds","saudades"},
   {"affs","que chato, que saco"},{"aff","que chato"},{"mdss","meu Deus"},
   {"kkkk","risada"},{"rsrs","risada"},{"divo","maravilhoso, estrela"},
   {"diva","maravilhosa, estrela"},{"fofo","bonitinho, carinhoso"},
   {"fofinho","muito bonitinho"},{"kawaiizinho","fofinho estilo kawaii"},
   {"queridinho","fofo, amado"},{"bixa","amiga, na intimidade"},
   {"amiga","amiga"},{"miga","amiga"},{"best","melhor amiga"},
   {"flop","fracasso"},{"hit","sucesso"},{"viral","que se espalha muito"},
   {"editado","montado em vídeo ou foto"},{"fancam","vídeo focado em alguém"},
   {"stanear","ser fã obcecado"},{"shippar","torcer por casal"},
   {"crushzinho","paixãozinha"},{"rolezinho","saída com amigos"},
   {"bailezao","festa grande"},{"quebradinha","bairro, comunidade"},
   {"cria da quebrada","quem é do lugar"},{"mandrakinho","moleque estiloso"},
   {"zueira","brincadeira, bagunça"},{"zoeira","brincadeira, bagunça"},
   {"baguncinha","bagunça leve"},{"treta boa","confusão divertida"},
   {"corre corre","trabalho, esforço"},{"grana curta","pouco dinheiro"},
   {"sem grana","sem dinheiro"},{"to duro","sem dinheiro"},
   {"ta ligado","entendeu, percebeu"},{"se liga","presta atenção"},
   {"papo reto","verdade, falando sério"},{"fala tu","conta aí"},
   {"conta ai","me conta"},{"me conta","me conta"},{"e ai","e aí, como vai"},
   {"suave","tranquilo"},{"tranquilo","calmo, tudo certo"},
   {"de boa","tranquilo, sem problema"},{"na moral","falando sério"},
   {"serio mesmo","de verdade"},{"de verdade","verdade mesmo"},
   {"euem mesmo","estranhamento seco"},{"sei la","não sei"},
   {"sla mesmo","sei lá mesmo"},{"tanto faz","indiferente"},
   {"to nem ai","não me importo"},{"nem ai","não me importo"},
   {"cagando","não ligando pra nada"},{"to cagando e andando","não ligando pra nada"}
  };
  for(String[] p:pares) M.put(p[0],p[1]);
 }
 public static String significado(String palavra){
  // cru primeiro: o canonico transforma "ta" em "esta" e o tá de
  // concordar sumia; "tá"/"tá bom" casam aqui antes da troca
  String cru=Leitura.desalongarFrase(Normalizador.semAcento(palavra)
   .toLowerCase(java.util.Locale.US).replaceAll("[^a-z0-9 ]"," ")
   .replaceAll("\\s+"," ").trim());
  if(M.containsKey(cru))return M.get(cru);
  return M.get(Normalizador.canonico(palavra));
 }
 public static int total(){ return M.size(); }
 /** 13.11: palavras de giria/abreviacao pro vocabulario do gerador. */
 public static java.util.List<String> palavras(){
  return new java.util.ArrayList<String>(M.keySet());}
 private Giria(){}
}
