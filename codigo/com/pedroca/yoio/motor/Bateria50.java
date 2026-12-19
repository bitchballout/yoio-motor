package com.pedroca.yoio.motor;
import java.util.*;
/**
 * 13.2 (bem-te-vi-1, Fase 0/3): bateria fixa de 50 frases de
 * pessoa normal, conversa continua sem comandos tecnicos alem
 * dos que a pessoa comum pode descobrir (!modelo/!variantes).
 * Placar honesto: cada caso tem criterio programatico (responde,
 * pesquisa sem inventar, contem o esperado, nao fala "vei", nao
 * usa frase pronta generica, opiniao coerente). Meta do plano
 * pro lancamento bem-te-vi-1: >=45/50. Rodar a cada versao e
 * guardar o placar — e o termometro, nao enfeite.
 */
public final class Bateria50{
 public static final class Resultado{
  public int passaram,total;
  public final List<String>linhas=new ArrayList<String>();
  public String placar(){return passaram+"/"+total;}}
 private static final class Caso{
  final String frase;final String[]espera;final boolean pesquisa;
  Caso(String f,boolean p,String...e){frase=f;pesquisa=p;espera=e;}}
 private static Caso r(String f,String...e){return new Caso(f,false,e);}
 private static Caso p(String f){return new Caso(f,true);}
 static final Caso[]CASOS={
  r("oi, tudo bem?","tudo bem","oi"),
  r("qual meu nome?","maria clara"),
  r("o que voce faz?","converso","pesquiso","regras"),
  r("voce e uma ia?","nao","regras"),
  r("hoje estou cansada","cans","descans","dorm"),
  r("nao dormi nada","dorm","sono","descans"),
  r("to exausta","exausta","cans","descans","deita","puxado"),
  r("estou triste hoje","triste","contar","conta","fico aqui","o que pegou","aconteceu"),
  r("vc ta bem? pq eu to mal hj tb","contar","fico aqui","o que pegou","mal"),
  r("concordo","concordo","aham","ta"),
  r("ta","concordo","ta"),
  r("nao concordo","discorda","o que pegou","beleza"),
  p("qual e a capital da Franca?"),
  p("quem foi Machado de Assis?"),
  p("quando comeca o verao?"),
  r("o que voce acha de musica pop?","musica"),
  r("voce gosta de cafe?","cafe"),
  r("qual sua opiniao sobre chuva?","chuva"),
  r("me machuquei","onde","como aconteceu","sangrando","doendo"),
  r("estou com dor de cabeca","dor","cabeca","descans","agua","medico"),
  r("significado de saudade","saudade"),
  r("como se fala obrigado em ingles?","thank","ingles"),
  r("quero jogar jogo da velha","velha","x","tocar","casa"),
  r("faz um poema sobre chuva","chuva"),
  r("monta uma frase sobre cafe","cafe"),
  r("!variantes café","acordar"),
  r("!modelo","yio-3"),
  r("!modelo max","max"),
  r("!modelo normal","normal"),
  r("!blocos eu sou kawaiizinho fofinho","qualidade"),
  r("!pos vc dormiu pq tava cansado tb","pron","sujeito","vc"),
  r("vc jgoa muito","joga","muito"),
  r("eu dormi nada hj","dorm","sono","descans"),
  r("to cagando","kk","vai","boa","entendi"),
  r("estou pensando em criar uma lore","lore","conta","criar","ideia"),
  r("lembra que eu gosto de musica pop","musica","guard","anot","lembr"),
  r("do que eu gosto?","musica"),
  r("onde eu moro?","nao sei","nao me contou","ainda nao","nao guardei"),
  r("pode me chamar de Clara","clara"),
  r("qual meu nome?","clara"),
  r("o que eu falei sobre cafe?","cafe","acordar"),
  r("lembra quando falei de musica?","musica"),
  r("obrigado","nada","imagina","por nada","de nada"),
  r("tchau, ate logo","ate logo","tchau","cuide"),
  r("bom dia","bom dia","oi"),
  r("boa noite, estou cansado","cans","descans","boa noite","dorm","deita","puxado"),
  r("voce acha que estudar e bom?","estudar","bom","ruim"),
  r("me conta uma historia sobre o mar","mar"),
  p("qual e a capital do Japao?"),
  r("voce e uma ia?","nao","regras")};
 /** Roda a bateria num motor novo (com fonte de memoria opcional
  * simulando o FTS5 do app) e devolve placar + transcricao. */
 public static Resultado rodar(){
  Motor m=new Motor();
  // modelo POS real se o asset estiver no caminho (harness/app)
  for(String caminho:new String[]{"assets/yoio-pt-pos.bin",
    "yoio-native/assets/yoio-pt-pos.bin",
    (System.getenv("HOME")==null?"":System.getenv("HOME"))
     +"/workspace/android-build/yoio-native/assets/yoio-pt-pos.bin"}){
   java.io.File arq=new java.io.File(caminho);
   if(arq.exists()){try{m.pos.carregar(
     new java.io.FileInputStream(arq));}catch(Throwable ignored){}
    break;}}
  // memoria de verdade simulada: indice simples sobre o que a
  // pessoa ja falou, igual ao BancoLocal/FTS5 do aparelho
  final List<String[]>indice=new ArrayList<String[]>();
  m.definirFonteMemoria(new BuscaLocal.Fonte(){
   public List<String[]>buscar(String termo,int max){
    List<String[]>out=new ArrayList<String[]>();
    String t=Normalizador.canonico(termo);
    for(String[]a:indice)
     if(Normalizador.canonico(a[1]).contains(t.split(" ")[0])
      &&out.size()<max)out.add(a);
    return out;}});
  for(String caminho:new String[]{"assets/palavras-ptbr.txt.gz",
    (System.getenv("HOME")==null?"":System.getenv("HOME"))
     +"/workspace/android-build/yoio-native/assets/palavras-ptbr.txt.gz"}){
   java.io.File arq=new java.io.File(caminho);
   if(arq.exists()){try{m.palavrasPtBr.carregar(
     new java.io.FileInputStream(arq));}catch(Throwable ignored){}
    break;}}
  m.aprenderFrase("meu nome e Maria Clara");
  indice.add(new String[]{"U","meu nome e Maria Clara"});
  m.aprenderFrase("eu gosto de musica pop");
  indice.add(new String[]{"U","eu gosto de musica pop"});
  m.aprenderFrase("cafe me ajuda a acordar de manha");
  indice.add(new String[]{"U","cafe me ajuda a acordar de manha"});
  Resultado res=new Resultado();res.total=CASOS.length;
  for(int i=0;i<CASOS.length;i++){
   Caso c=CASOS[i];
   String resp=m.responderLocal(c.frase);
   boolean ok;
   if(c.pesquisa){
    // fato: nao inventa local, rota de pesquisa aberta
    ok=resp==null&&m.consultaPesquisa(c.frase)!=null;
   }else{
    ok=resp!=null&&resp.trim().length()>0;
    if(ok){
     String cr=Normalizador.canonico(resp);
     if(cr.matches(".*\\bvei\\b.*"))ok=false;
     if(cr.contains("quer me contar um pouco mais"))ok=false;
     // 13.12 sem poema: pedido de poema/historia nao gera verso
     if(resp.contains("\n")&&(c.frase.contains("poema")
       ||c.frase.contains("historia")))ok=false;
     if(c.espera.length>0){
      boolean achou=false;
      for(String e:c.espera)
       if(cr.contains(Normalizador.canonico(e)))achou=true;
      ok=achou;}
     // opiniao tem que ser coerente, nao so conter o tema
     if(ok&&Motor.ehOpiniao(c.frase)
       &&!resp.contains("bom")&&!resp.contains("boa")
       &&!resp.contains("ruim")&&!resp.contains("legal")
       &&!resp.contains("chato")&&!resp.contains("chata")
       &&!resp.contains("gosto")&&!resp.contains("curto"))
      ok=false;}}
   if(ok)res.passaram++;
   res.linhas.add((ok?"OK  ":"FALHA ")+(i+1)+". pessoa: "+c.frase
    +" -> yoio: "+(resp==null?"(pesquisa)":resp.replace("\n"," / ")));
   indice.add(new String[]{"U",c.frase});
   m.aprenderFrase(c.frase);
   if(resp!=null){indice.add(new String[]{"B",resp});
    m.aprenderResposta(resp);}}
  return res;}
 private Bateria50(){}}
