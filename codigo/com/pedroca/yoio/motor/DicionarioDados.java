package com.pedroca.yoio.motor;
/** Carrega o dicionário do yoio (pasta dicionario/) para o motor. */
public final class DicionarioDados{
 public static void carregar(Dicionario d){
  String[][] palavras={
   {"lore","história e contexto de um universo","internet"},
   {"ghosting","sumir sem responder","internet"},
   {"fomo","medo de ficar de fora","internet"},
   {"cringe","vergonha alheia","internet"},
   {"aesthetic","estética visual","internet"},
   {"glitch","falha visual digital","internet"},
   {"spoiler","revelação que estraga a surpresa","internet"},
   {"vibe","clima, sensação","internet"},
   {"mood","humor do momento","internet"},
   {"trend","tendência","internet"},
   {"comeback","retorno de artista","musica"},
   {"debut","estreia","musica"},
   {"b-side","faixa secundária","musica"},
   {"title track","faixa principal","musica"},
   {"bridge","ponte da música","musica"},
   {"hook","parte que gruda","musica"},
   {"gag","chocado, sem palavras","girias"},
   {"divo","pessoa estilosa e confiante","girias"},
   {"euem","resposta seca de estranhamento","girias"},
   {"nostálgico","com saudade do passado","emocoes"},
   {"melancólico","triste e reflexivo","emocoes"},
   {"eufórico","muito animado","emocoes"},
   {"username","nome de usuário","tecnologia"},
   {"hero image","imagem principal grande","tecnologia"},
   {"link mágico","login por link no e-mail","tecnologia"},
   {"gradiente","transição de cor","tecnologia"},
   {"bug","erro no programa","tecnologia"},
   {"lag","atraso, travamento","tecnologia"},
   {"crash","fechamento por erro","tecnologia"},
   {"update","atualização","tecnologia"}};
  for(String[]p:palavras)d.ensinar(p[0],p[1],p[2],"");}
 private DicionarioDados(){}}
