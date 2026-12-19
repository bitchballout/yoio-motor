package com.pedroca.yoio.motor;
import java.util.*;
/**
 * 13.20 arena de treino com 900 personas simuladas.
 * Nao sao 900 IAs: cada persona e um gerador de regras local
 * (nome, idade aproximada, cidade/regiao, jeito de falar,
 * girias, assuntos, humor e objetivo), deterministico por
 * semente. Elas conversam em turnos, o yoio responde com o
 * motor real, aprende palavras/relacoes/estruturas das frases
 * boas e nao aprende as respostas tortas (filtro de prosa,
 * tema e tamanho). Sem IA, sem LLM, sem rede.
 */
public final class Arena{
 public static final int TOTAL=900;
 private Arena(){}
 public static final class Persona{
  public final int id,idade; public final String nome,cidade,jeito,giria,assunto,humor,objetivo;
  Persona(int id,String nome,int idade,String cidade,String jeito,String giria,String assunto,String humor,String objetivo){
   this.id=id;this.nome=nome;this.idade=idade;this.cidade=cidade;this.jeito=jeito;
   this.giria=giria;this.assunto=assunto;this.humor=humor;this.objetivo=objetivo;}
  public String resumo(){return nome+", "+idade+" anos, "+cidade+", fala "+jeito
   +(giria.length()>0?", usa \""+giria+"\"":"")+", assunto "+assunto
   +", humor "+humor+", quer "+objetivo;}
  /** Frase do turno: regra local, varia por turno e semente. */
  public String frase(int turno){
   Random r=new Random(9000L+id*131L+turno*17L);
   String[] molde=MOLDES[Math.floorMod(id+turno,MOLDES.length)];
   String f=molde[r.nextInt(molde.length)];
   f=f.replace("{a}",assunto).replace("{c}",cidade).replace("{g}",giria);
   return f;}
 }
 private static final String[] NOMES={
  "Ana","Bia","Caio","Duda","Enzo","Fabi","Gael","Helo","Igor","Julia",
  "Kaique","Lara","Miguel","Nina","Otavio","Pietra","Rafa","Sofia","Theo","Valentina",
  "Arthur","Beatriz","Caua","Daniela","Eduardo","Fernanda","Gabriel","Helena","Ivan","Jade",
  "Kaua","Laura","Lucas","Maria","Nicolas","Olivia","Pedro","Raquel","Samuel","Tais",
  "Uelton","Vitoria","Wesley","Ximena","Yasmin","Zeca","Alice","Bruno","Clara","Diego",
  "Elisa","Felipe","Giovana","Heitor","Isabela","Joao","Karina","Leonardo","Manuela","Nathan"};
 private static final String[] SOBRENOMES={
  "Silva","Santos","Oliveira","Souza","Costa","Pereira","Almeida","Ferreira",
  "Rodrigues","Gomes","Martins","Araujo","Ribeiro","Carvalho","Teixeira"};
 private static final String[] CIDADES={
  "Sao Paulo","Rio de Janeiro","Belo Horizonte","Salvador","Fortaleza","Curitiba",
  "Recife","Porto Alegre","Manaus","Belem","Goiania","Florianopolis","Vitoria",
  "Natal","Joao Pessoa","Maceio","Teresina","Sao Luis","Campo Grande","Cuiaba",
  "Aracaju","Palmas","Porto Velho","Rio Branco","Macapa","Boa Vista","Brasilia",
  "Campinas","Santos","Uberlandia"};
 private static final String[] JEITOS={
  "curto e direto","animado","calmo","engracado","timido","falante",
  "ironico leve","carinhoso","objetivo","sonhador","pratico","curioso"};
 private static final String[] GIRIAS={
  "veio","tipo assim","ta ligado","se pa","tmj","real","muito bom","aff",
  "mds","kkk","fala ai","bora","suave","top","massa","show","beleza","entao","cara","mano"};
 private static final String[] ASSUNTOS={
  "musica pop","cafe","escola","futebol","praia","chuva","gato","cachorro",
  "pizza","celular","bicicleta","livro","filme","jogo","trabalho","familia",
  "onibus","cidade","noite","sonho"};
 private static final String[] HUMORES={
  "alegre","cansado","animado","calmo","saudoso","engracado","preocupado leve","orgulhoso"};
 private static final String[] OBJETIVOS={
  "conversar um pouco","contar do dia","pedir opiniao","desabafar leve",
  "lembrar de uma coisa boa","fazer planos","rir um pouco","aprender palavra nova"};
 private static final String[][] MOLDES={
  {"hoje {a} me deixou pensando {g}","falei de {a} com um amigo aqui em {c}","{a} combina com meu dia de um jeito bom"},
  {"acordei pensando em {a} {g}","aqui em {c} o papo hoje foi {a}","quero mais {a} na minha semana"},
  {"ontem {a} apareceu e mudou meu humor","meu dia fica melhor quando tem {a}","contei pra minha mae sobre {a} {g}"},
  {"to cansado mas {a} me anima","{a} me ajuda a relaxar depois do dia","se pa amanha eu volto pra {a}"},
  {"aqui em {c} todo mundo fala de {a}","lembrei de {a} do nada agora","{a} e meu assunto favorito {g}"},
  {"hoje foi corrido, mas {a} salvou","quero aprender mais sobre {a}","{a} me lembra casa e familia"},
 };
 public static Persona persona(int id){
  int i=Math.floorMod(id,TOTAL);
  String nome=NOMES[i%NOMES.length]+" "+SOBRENOMES[(i/NOMES.length)%SOBRENOMES.length];
  int idade=12+Math.floorMod(i*37,59);
  return new Persona(i,nome,idade,CIDADES[i%CIDADES.length],
   JEITOS[(i/3)%JEITOS.length],GIRIAS[(i/5)%GIRIAS.length],
   ASSUNTOS[(i/7)%ASSUNTOS.length],HUMORES[(i/11)%HUMORES.length],
   OBJETIVOS[(i/13)%OBJETIVOS.length]);}
 public static List<Persona> todas(){
  List<Persona> out=new ArrayList<Persona>();
  for(int i=0;i<TOTAL;i++)out.add(persona(i));
  return out;}
 public static final class Resultado{
  public int personas,turnos,respostas,boas,tortasEvitadas,frasesAprendidas;
  public final List<String> exemplos=new ArrayList<String>();
  public String resumo(){return personas+" personas, "+turnos+" turnos, "
   +respostas+" respostas do motor, "+boas+" boas aprendidas, "
   +tortasEvitadas+" tortas evitadas, "+frasesAprendidas+" frases ensinadas";}}
 /** Resposta boa: prosa curta, no tema, sem molde vazio. */
 static boolean respostaBoa(String resp,String assunto){
  if(resp==null)return false;
  String r=resp.trim();
  if(r.length()<12||r.length()>220)return false;
  if(r.contains("\n\n"))return false;
  String c=Normalizador.canonico(r);
  String tema=Normalizador.canonico(assunto).split(" ")[0];
  return c.contains(tema);}
 /**
  * Treina de verdade: cada persona conversa em turnos, o motor
  * responde, frase da persona ensina palavra/relacao/estrutura
  * e resposta boa volta como material; torta nao entra.
  * limiteRespostas protege o aparelho: todas ensinam, uma
  * amostra conversa com resposta completa.
  */
 public static Resultado treinar(Motor motor,int turnosPorPersona,int limiteRespostas){
  Resultado res=new Resultado();
  int respostas=0;
  for(int i=0;i<TOTAL;i++){
   Persona p=persona(i); res.personas++;
   for(int t=0;t<turnosPorPersona;t++){
    String frase=p.frase(t);
    motor.aprenderArena(frase);
    res.frasesAprendidas++; res.turnos++;
    if(respostas<limiteRespostas){
     String resp=motor.responderLocal(frase);
     respostas++; res.respostas++;
     if(respostaBoa(resp,p.assunto)){
      res.boas++; motor.aprenderResposta(resp);
      if(res.exemplos.size()<6)res.exemplos.add(p.nome+" ("+p.cidade+"): \""
       +frase+"\" -> yoio: \""+resp.trim()+"\"");
     }else res.tortasEvitadas++;
    }
   }
  }
  return res;}
 /** Prova curta pro comando !arena / !personas. */
 public static String prova(Motor motor){
  Persona ex=persona(67);
  Resultado r=treinar(motor,1,6);
  StringBuilder sb=new StringBuilder();
  sb.append("arena de treino: ").append(TOTAL)
    .append(" personas simuladas de regras locais, sem IA. ")
    .append("Exemplo: ").append(ex.resumo()).append(". ");
  sb.append("Treino agora: ").append(r.resumo()).append(".");
  if(!r.exemplos.isEmpty())sb.append("\n").append(r.exemplos.get(0));
  return sb.toString();}
 /** Harness: treino completo 900 personas x 4 turnos. */
 public static void main(String[]args){
  Motor m=new Motor();
  String[] temas={"musica pop","cafe","praia","gato"};
  System.out.println("ANTES:");
  for(String t:temas)System.out.println(t+" -> "+m.responderLocal("hoje "+t+" me deixou pensando"));
  long ini=System.currentTimeMillis();
  Resultado r=treinar(m,4,120);
  System.out.println("ARENA: "+r.resumo()+" em "+(System.currentTimeMillis()-ini)+"ms");
  for(String e:r.exemplos)System.out.println("exemplo: "+e);
  System.out.println("DEPOIS:");
  for(String t:temas)System.out.println(t+" -> "+m.responderLocal("hoje "+t+" me deixou pensando"));
  System.out.println("relacoes="+m.relacoes.tamanho()+" corpus="+m.montador.tamanhoCorpus());
 }
}
