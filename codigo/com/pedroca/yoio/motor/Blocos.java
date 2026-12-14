package com.pedroca.yoio.motor;
import java.util.*;
/** 10.8 Tabu de blocos na cabeca, tipo Scratch: cada palavra e um
 * bloco com classe (sujeito, verbo, objeto, qualidade, ligacao,
 * tempo, lugar, negacao, pergunta, entidade). Bloco so encaixa em
 * bloco compativel — e assim que ele entende a frase e monta frase
 * nova: nao e frase pronta, e peca encaixando em peca, com bloco de
 * intencao (o que a frase quer) e bloco de memoria (tema quente,
 * gostos, entidade) segurando o tabuleiro. Sem IA: regra + contagem
 * do que ele ja viu encaixar na conversa/pesquisa. */
public final class Blocos{
 public enum Classe{SUJEITO,VERBO,OBJETO,QUALIDADE,LIGACAO,TEMPO,
  LUGAR,NEGACAO,PERGUNTA,ENTIDADE,DESCONHECIDA}
 public static final class Bloco{
  public final String palavra;public final Classe classe;
  public final String origem;
  Bloco(String p,Classe c,String o){palavra=p;classe=c;origem=o;}
  public String toString(){
   return "["+classe.name().toLowerCase(Locale.US)+" "+palavra+"]";}}
 /** Tabuleiro montado de uma frase: intencao + memoria + palavras. */
 public static final class Quadro{
  public final String intencao,rota,frase;
  public final List<Bloco>palavras=new ArrayList<Bloco>();
  public final List<String>memoria=new ArrayList<String>();
  Quadro(String i,String r,String f){intencao=i;rota=r;frase=f;}
  public int encaixesOk(){
   int ok=0;for(int i=1;i<palavras.size();i++)
    if(encaixa(palavras.get(i-1).classe,palavras.get(i).classe))ok++;
   return ok;}
  public int encaixesTotal(){return Math.max(0,palavras.size()-1);}
  /** Pilha tipo Scratch, pra pessoa ver como ele entendeu. */
  public String descrever(){
   StringBuilder sb=new StringBuilder("tabu na minha cabeca 🧩\n");
   sb.append("[intencao ").append(intencao).append("]");
   if(rota!=null&&rota.length()>0)
    sb.append(" [rota ").append(rota).append("]");
   sb.append('\n');
   for(String m:memoria)sb.append("[memoria ").append(m).append("] ");
   if(!memoria.isEmpty())sb.append('\n');
   for(int i=0;i<palavras.size();i++){
    if(i>0)sb.append(encaixa(palavras.get(i-1).classe,
     palavras.get(i).classe)?" -> ":" -x- ");
    sb.append(palavras.get(i));}
   sb.append("\nencaixes: ").append(encaixesOk()).append('/')
    .append(encaixesTotal());
   if(encaixesTotal()>0&&encaixesOk()<encaixesTotal())
    sb.append(" (peca que nao encaixa eu estudo depois)");
   return sb.toString();}}
 // ---------- lexicos base (forma canonica, sem acento) ----------
 private static Set<String>conj(String...ws){
  return new HashSet<String>(Arrays.asList(ws));}
 private static final Set<String>SUJEITOS=conj("eu","voce","vc","ele",
  "ela","nos","voces","eles","elas","isso","aquilo","gente","tu");
 private static final Set<String>NEGACOES=conj("nao","nunca","jamais",
  "nem","tampouco");
 private static final Set<String>PERGUNTAS=conj("quem","quando","onde",
  "qual","quais","quantos","quantas","cade");
 private static final Set<String>TEMPOS=conj("hoje","ontem","amanha",
  "agora","sempre","depois","antes","cedo","tarde","madrugada","ja",
  "ainda","logo","nunca");
 private static final Set<String>LUGARES=conj("aqui","ali","la","fora",
  "dentro","perto","longe");
 private static final Set<String>LIGACOES=conj("e","mas","ou","porque",
  "pois","que","de","do","da","dos","das","em","no","na","nos","nas",
  "com","sem","pra","para","por","pelo","pela","um","uma","uns","umas",
  "o","a","os","as","meu","minha","seu","sua","esse","essa","este",
  "esta","ao","aos","se","como","quando","muito","mais","bem","so",
  "tambem","ai","ne","ta");
 private static final Set<String>QUALIDADES=conj("bom","boa","ruim",
  "legal","chato","chata","cansado","cansada","feliz","triste","novo",
  "nova","velho","velha","estranho","estranha","enorme","bonito",
  "bonita","divo","diva","dificil","facil","certo","errado","melhor",
  "pior","grande","pequeno","pequena","forte","fraco","louco","louca",
  "disposto","disposta","acordado","acordada","sozinho","sozinha",
  "fofo","fofa","fofinho","fofinha","kawaii","kawaiizinho","kawaiizinha",
  "lindo","linda","gracinha","cuti","cute","querido","querida");
 private static final Set<String>VERBOS=conj("dormi","dormiu","durmo",
  "dorme","dormir","comi","comeu","como","come","comer","quero","quer",
  "queria","vou","vai","fui","foi","era","sou","estou","estava","to",
  "ta","tem","tinha","disse","veio","gosto","gosta","amo","odeio",
  "penso","pensa","pensando","criar","criei","criou","monta","montar",
  "gera","gerar","fala","falar","pesquisa","pesquisar","aprende",
  "aprender","lembra","lembrar","combina","tocou","acordei","acordou",
  "trabalhei","trabalhou","guarda","guardar","fica","ficou","voltou",
  "passou","chegou","saiu","entrou","viu","fez","deu","sei","sabe",
  "acho","acha","curto","curte","adoro","adora","preciso","precisa",
  "consigo","consegue","faco","faz","digo","diz","venho","vem",
  "acordar","dormindo","comendo","falando","pesquisando","aprendendo",
  "montando","gerando","pensar","olhar","olha","ouvir","ouve","cantar",
  "canta","dancar","danca","jogar","joga","estudar","estuda");
 /** Pares de verbo (eu, ele/ela): concordancia do bloco sujeito. */
 private static final String[][]VERBO_PARES={
  {"durmo","dorme"},{"penso","pensa"},{"gosto","gosta"},
  {"lembro","lembra"},{"guardo","guarda"},{"monto","monta"},
  {"gero","gera"},{"falo","fala"},{"pesquiso","pesquisa"},
  {"aprendo","aprende"},{"quero","quer"},{"vou","vai"},
  {"acordei","acordou"},{"dormi","dormiu"},{"comi","comeu"},
  {"trabalhei","trabalhou"},{"criei","criou"},{"acho","acha"},
  {"curto","curte"},{"adoro","adora"},{"preciso","precisa"},
  {"consigo","consegue"},{"faco","faz"},{"digo","diz"}};
 private static final String[]OBJETOS_BASE={"musica","lore","sonho",
  "noite","memoria","conversa","ideia","palavra","frase","cidade",
  "escola","futuro","amizade","tempo","neon","album","historia",
  "nada","tudo","sono","cansaco","vibe","internet","jogo"};
 private static final String[]QUALIDADES_BASE={"bom","legal","novo",
  "estranho","enorme","bonito","divo","forte"};
 // ---------- o que ele ja viu encaixar (aprende) ----------
 private final Map<String,Map<Classe,Integer>>classeDaPalavra=
  new HashMap<String,Map<Classe,Integer>>();
 private final Map<Classe,Map<String,Integer>>pool=
  new EnumMap<Classe,Map<String,Integer>>(Classe.class);
 private final Map<String,Map<String,Integer>>junto=
  new HashMap<String,Map<String,Integer>>();
 private final Random random;
 public Blocos(){this(new Random());}
 public Blocos(long semente){this(new Random(semente));}
 private Blocos(Random r){random=r;
  for(Classe c:Classe.values())pool.put(c,new HashMap<String,Integer>());
  for(String w:SUJEITOS)registrar(w,Classe.SUJEITO,2);
  for(String[]par:VERBO_PARES){
   registrar(par[0],Classe.VERBO,2);registrar(par[1],Classe.VERBO,2);}
  for(String w:OBJETOS_BASE)registrar(w,Classe.OBJETO,2);
  for(String w:QUALIDADES_BASE)registrar(w,Classe.QUALIDADE,2);
  for(String w:TEMPOS)registrar(w,Classe.TEMPO,1);
  for(String w:LUGARES)registrar(w,Classe.LUGAR,1);}
 private void registrar(String palavra,Classe classe,int peso){
  Map<String,Integer>p=pool.get(classe);
  Integer v=p.get(palavra);p.put(palavra,(v==null?0:v)+peso);
  Map<Classe,Integer>m=classeDaPalavra.get(palavra);
  if(m==null){m=new EnumMap<Classe,Integer>(Classe.class);
   classeDaPalavra.put(palavra,m);}
  Integer c=m.get(classe);m.put(classe,(c==null?0:c)+peso);}
 public int tamanhoTabu(){
  int n=0;for(Map<String,Integer>p:pool.values())n+=p.size();return n;}
 // ---------- classe de cada bloco ----------
 /** Diminutivo de qualidade conhecida: fofinho<-fofo,
  * bonitinha<-bonita, kawaiizinho<-kawaii. So vira qualidade se a
  * base for qualidade conhecida (carrinho continua objeto). */
 static boolean ehDiminutivoDeQualidade(String w){
  if(w==null)return false;
  for(String sufixo:new String[]{"zinho","zinha","inho","inha"}){
   if(w.endsWith(sufixo)&&w.length()>sufixo.length()+2){
    String base=w.substring(0,w.length()-sufixo.length());
    if(QUALIDADES.contains(base)||QUALIDADES.contains(base+"o")
     ||QUALIDADES.contains(base+"a")||QUALIDADES.contains(base+"e"))
     return true;}}
  return false;}
 static boolean ehQualidade(String w){
  return w!=null&&(QUALIDADES.contains(w)
   ||ehDiminutivoDeQualidade(w));}
 /** Classe da palavra: dicionario manda, depois lexicos, depois
  * forma da palavra (sufixo), depois o que ele ja viu encaixar. */
 public Classe classificar(String original,Dicionario dic,
   boolean conhecida){
  if(original==null)return Classe.DESCONHECIDA;
  String w=Normalizador.canonico(original).trim();
  if(w.length()==0)return Classe.DESCONHECIDA;
  if(dic!=null){
   Dicionario.Verbete v=dic.buscar(w);
   if(v!=null&&v.categoria!=null){
    String cat=Normalizador.canonico(v.categoria);
    if(cat.contains("verbo"))return Classe.VERBO;
    if(cat.contains("adjetivo")||cat.contains("qualidade"))
     return Classe.QUALIDADE;
    if(cat.contains("pessoa")||cat.contains("artista")
     ||cat.contains("nome"))return Classe.ENTIDADE;}}
  if(PERGUNTAS.contains(w))return Classe.PERGUNTA;
  if(SUJEITOS.contains(w))return Classe.SUJEITO;
  if(NEGACOES.contains(w))return Classe.NEGACAO;
  if(VERBOS.contains(w))return Classe.VERBO;
  if(QUALIDADES.contains(w)||ehDiminutivoDeQualidade(w))
   return Classe.QUALIDADE;
  if(TEMPOS.contains(w))return Classe.TEMPO;
  if(LUGARES.contains(w))return Classe.LUGAR;
  if(LIGACOES.contains(w))return Classe.LIGACAO;
  // nome proprio: maiuscula no meio / caixa alta = entidade
  String orig=original.trim();
  if(orig.length()>1&&(orig.equals(orig.toUpperCase(Locale.US))
   &&orig.matches(".*[A-Z].*")))return Classe.ENTIDADE;
  // forma da palavra: sufixo denuncia a classe
  if(w.matches(".*(ando|endo|indo|aria|eria|iria|asse|esse|isse|"
   +"amos|aram|eram|iram)$")&&w.length()>4)return Classe.VERBO;
  if(w.matches(".*(oso|osa|vel|ico|ica|ivo|iva)$")&&w.length()>4)
   return Classe.QUALIDADE;
  if(w.matches(".*(ar|er|ir)$")&&w.length()>4
   &&!w.equals("lugar"))return Classe.VERBO;
  // o que ele ja viu encaixar antes ganha da duvida
  Map<Classe,Integer>vistas=classeDaPalavra.get(w);
  if(vistas!=null&&!vistas.isEmpty()){
   Classe melhor=null;int maior=-1;
   for(Map.Entry<Classe,Integer>e:vistas.entrySet())
    if(e.getValue()>maior){maior=e.getValue();melhor=e.getKey();}
   if(melhor!=null)return melhor;}
  return conhecida?Classe.OBJETO:Classe.DESCONHECIDA;}
 /** Encaixe: bloco de uma classe so gruda em classe compativel. */
 public static boolean encaixa(Classe a,Classe b){
  if(a==null||b==null)return false;
  if(a==Classe.DESCONHECIDA||b==Classe.DESCONHECIDA)return true;
  switch(a){
   case PERGUNTA:return b==Classe.SUJEITO||b==Classe.ENTIDADE
    ||b==Classe.VERBO||b==Classe.LIGACAO||b==Classe.OBJETO;
   case SUJEITO:return b==Classe.VERBO||b==Classe.NEGACAO
    ||b==Classe.LIGACAO||b==Classe.QUALIDADE||b==Classe.TEMPO;
   case ENTIDADE:return b==Classe.VERBO||b==Classe.LIGACAO
    ||b==Classe.QUALIDADE||b==Classe.TEMPO;
   case NEGACAO:return b==Classe.VERBO||b==Classe.OBJETO
    ||b==Classe.QUALIDADE;
   case VERBO:return b==Classe.OBJETO||b==Classe.ENTIDADE
    ||b==Classe.QUALIDADE||b==Classe.TEMPO||b==Classe.LUGAR
    ||b==Classe.LIGACAO||b==Classe.SUJEITO||b==Classe.NEGACAO
    ||b==Classe.VERBO; // quero dormir, vou criar: verbo + infinitivo
   case OBJETO:return b==Classe.QUALIDADE||b==Classe.LIGACAO
    ||b==Classe.TEMPO||b==Classe.LUGAR||b==Classe.VERBO;
   case QUALIDADE:return b==Classe.LIGACAO||b==Classe.TEMPO
    ||b==Classe.OBJETO||b==Classe.LUGAR||b==Classe.QUALIDADE
    ||b==Classe.VERBO;
   case LIGACAO:return b==Classe.SUJEITO||b==Classe.ENTIDADE
    ||b==Classe.OBJETO||b==Classe.VERBO||b==Classe.QUALIDADE
    ||b==Classe.LUGAR||b==Classe.TEMPO||b==Classe.PERGUNTA;
   case TEMPO:return b==Classe.SUJEITO||b==Classe.ENTIDADE
    ||b==Classe.VERBO||b==Classe.OBJETO||b==Classe.LIGACAO;
   case LUGAR:return b==Classe.SUJEITO||b==Classe.VERBO
    ||b==Classe.LIGACAO||b==Classe.OBJETO;
   default:return true;}}
 // ---------- montar o tabuleiro de uma frase (entender) ----------
 public Quadro analisar(String frase,String intencao,String rota,
   List<String>memoria,Dicionario dic,Set<String>conhecidas){
  Quadro q=new Quadro(intencao==null?"conversa":intencao,rota,frase);
  if(memoria!=null)q.memoria.addAll(memoria);
  if(frase==null)return q;
  String[]brutas=frase.trim().split("\\s+");
  for(int i=0;i<brutas.length;i++){
   String limpa=brutas[i].replaceAll("^[\"'“”]+|[\"'“”.,!?;:]+$","");
   if(limpa.length()==0)continue;
   String canon=Normalizador.canonico(limpa);
   boolean conhecida=conhecidas!=null&&conhecidas.contains(canon)
    ||(dic!=null&&dic.buscar(canon)!=null)
    ||classeDaPalavra.containsKey(canon);
   Classe c=classificar(limpa,dic,conhecida);
   // maiuscula no comeco da frase nao e entidade sozinha
   if(i==0&&c==Classe.ENTIDADE
    &&!limpa.equals(limpa.toUpperCase(Locale.US)))
    c=classificar(canon,dic,conhecida);
   q.palavras.add(new Bloco(canon,c,
    dic!=null&&dic.buscar(canon)!=null?"dicionario":
    classeDaPalavra.containsKey(canon)?"tabu":"forma"));}
  return q;}
 /** Frase vira aprendizado: classe de cada palavra + quem anda
  * junto de quem, pra montar depois com peca conhecida. */
 public void aprender(String frase,Dicionario dic){
  if(frase==null)return;
  Quadro q=analisar(frase,"conversa",null,null,dic,null);
  List<String>conteudo=new ArrayList<String>();
  for(Bloco b:q.palavras){
   if(b.classe==Classe.DESCONHECIDA)continue;
   registrar(b.palavra,b.classe,1);
   if(b.classe==Classe.OBJETO||b.classe==Classe.ENTIDADE
    ||b.classe==Classe.QUALIDADE)conteudo.add(b.palavra);}
  for(String a:conteudo)for(String b:conteudo){
   if(a.equals(b))continue;
   Map<String,Integer>m=junto.get(a);
   if(m==null){m=new HashMap<String,Integer>();junto.put(a,m);}
   Integer v=m.get(b);m.put(b,(v==null?0:v)+1);}}
 public void aprenderTexto(String texto,Dicionario dic){
  if(texto==null)return;
  for(String frase:texto.split("[.!?\\n]+"))aprender(frase,dic);}
 // ---------- gerar encaixando blocos (entendendo) ----------
 private String escolher(Classe classe,String tema,
   Set<String>evitar){
  Map<String,Integer>p=pool.get(classe);
  if(p==null||p.isEmpty())return null;
  Map<String,Integer>perto=tema==null?null:junto.get(
   Normalizador.canonico(tema).split(" ")[0]);
  List<String>candidatas=new ArrayList<String>();
  List<Integer>pesos=new ArrayList<Integer>();
  int total=0;
  for(Map.Entry<String,Integer>e:p.entrySet()){
   if(evitar!=null&&evitar.contains(e.getKey()))continue;
   int peso=1+Math.min(6,e.getValue());
   if(perto!=null&&perto.containsKey(e.getKey()))
    peso+=3*Math.min(4,perto.get(e.getKey()));
   candidatas.add(e.getKey());pesos.add(peso);total+=peso;}
  if(candidatas.isEmpty())return null;
  int sorteio=random.nextInt(total);
  for(int i=0;i<candidatas.size();i++){
   sorteio-=pesos.get(i);if(sorteio<0)return candidatas.get(i);}
  return candidatas.get(candidatas.size()-1);}
 private String[]parVerbo(String tema,Set<String>evitar){
  // verbo que ja andou junto do tema ganha peso
  Map<String,Integer>perto=tema==null?null:junto.get(
   Normalizador.canonico(tema).split(" ")[0]);
  List<String[]>candidatos=new ArrayList<String[]>();
  List<Integer>pesos=new ArrayList<Integer>();int total=0;
  for(String[]par:VERBO_PARES){
   if(evitar!=null&&(evitar.contains(par[0])
    ||evitar.contains(par[1])))continue;
   int peso=2;
   if(perto!=null&&(perto.containsKey(par[0])
    ||perto.containsKey(par[1])))peso+=6;
   Map<String,Integer>pv=pool.get(Classe.VERBO);
   Integer v=pv.get(par[1]);if(v!=null)peso+=Math.min(4,v);
   candidatos.add(par);pesos.add(peso);total+=peso;}
  if(candidatos.isEmpty())return VERBO_PARES[0];
  int sorteio=random.nextInt(total);
  for(int i=0;i<candidatos.size();i++){
   sorteio-=pesos.get(i);if(sorteio<0)return candidatos.get(i);}
  return candidatos.get(candidatos.size()-1);}
 /** Monta frase nova encaixando blocos: padrao de encaixe escolhido
  * pela intencao, pecas puxadas do tabu/memoria/tema. Opiniao leva
  * qualidade bom/ruim conforme a nota. Null so se nao encaixar. */
 public String gerar(String tema,String intencao,
   List<String>gostos,double notaOpiniao){
  String temaLimpo=tema==null?"":Normalizador.canonico(tema).trim();
  String objetoTema=temaLimpo.length()>0
   ?temaLimpo.split(" ")[0]:null;
  boolean opiniao="opiniao".equals(intencao);
  for(int tentativa=0;tentativa<12;tentativa++){
   Set<String>usadas=new HashSet<String>();
   List<Bloco>pecas=new ArrayList<Bloco>();
   String qualidadeTema=ehQualidade(objetoTema)?objetoTema:null;
   String objeto=qualidadeTema==null?objetoTema:null;
   if(objeto==null&&gostos!=null&&!gostos.isEmpty()
    &&random.nextBoolean())
    objeto=Normalizador.canonico(
     gostos.get(random.nextInt(gostos.size()))).split(" ")[0];
   if(objeto==null)objeto=escolher(Classe.OBJETO,null,usadas);
   if(objeto==null)continue;
   usadas.add(objeto);
   String objeto2=escolher(Classe.OBJETO,objeto,usadas);
   if(objeto2!=null)usadas.add(objeto2);
   String[]par=parVerbo(objeto,usadas);
   usadas.add(par[0]);usadas.add(par[1]);
   int padrao=qualidadeTema!=null?5:(opiniao?4:random.nextInt(4));
   if(padrao==0){ // [sujeito][verbo][objeto][tempo]
    boolean eu=random.nextBoolean();
    pecas.add(new Bloco(eu?"eu":"ela",Classe.SUJEITO,"tabu"));
    pecas.add(new Bloco(par[eu?0:1],Classe.VERBO,"tabu"));
    pecas.add(new Bloco(objeto,Classe.OBJETO,"memoria"));
    String tempo=escolher(Classe.TEMPO,objeto,usadas);
    if(tempo!=null)pecas.add(new Bloco(tempo,Classe.TEMPO,"tabu"));
   }else if(padrao==1){ // [tempo][sujeito][verbo][objeto][qualidade]
    String tempo=escolher(Classe.TEMPO,objeto,usadas);
    if(tempo!=null)pecas.add(new Bloco(tempo,Classe.TEMPO,"tabu"));
    boolean eu=random.nextBoolean();
    pecas.add(new Bloco(eu?"eu":"ele",Classe.SUJEITO,"tabu"));
    pecas.add(new Bloco(par[eu?0:1],Classe.VERBO,"tabu"));
    pecas.add(new Bloco(objeto,Classe.OBJETO,"memoria"));
    String q=escolher(Classe.QUALIDADE,objeto,usadas);
    if(q!=null)pecas.add(new Bloco(q,Classe.QUALIDADE,"tabu"));
   }else if(padrao==2){ // [objeto][verbo][ligacao com][objeto2]
    pecas.add(new Bloco(objeto,Classe.OBJETO,"memoria"));
    pecas.add(new Bloco(par[1],Classe.VERBO,"tabu"));
    if(objeto2!=null){
     pecas.add(new Bloco("com",Classe.LIGACAO,"tabu"));
     pecas.add(new Bloco(objeto2,Classe.OBJETO,"tabu"));}
   }else if(padrao==3){ // [sujeito][nao][verbo][objeto] mas [verbo2][objeto2]
    pecas.add(new Bloco("eu",Classe.SUJEITO,"tabu"));
    pecas.add(new Bloco("nao",Classe.NEGACAO,"tabu"));
    pecas.add(new Bloco(par[0],Classe.VERBO,"tabu"));
    pecas.add(new Bloco(objeto,Classe.OBJETO,"memoria"));
    if(objeto2!=null){
     String[]par2=parVerbo(objeto2,usadas);
     pecas.add(new Bloco("mas",Classe.LIGACAO,"tabu"));
     pecas.add(new Bloco(par2[0],Classe.VERBO,"tabu"));
     pecas.add(new Bloco(objeto2,Classe.OBJETO,"tabu"));}
   }else if(padrao==5){ // tema qualidade: [objeto][qualidade][combina][com][objeto2]
    pecas.add(new Bloco(objeto,Classe.OBJETO,"tabu"));
    pecas.add(new Bloco(qualidadeTema,Classe.QUALIDADE,"memoria"));
    pecas.add(new Bloco("combina",Classe.VERBO,"tabu"));
    if(objeto2!=null){
     pecas.add(new Bloco("com",Classe.LIGACAO,"tabu"));
     pecas.add(new Bloco(objeto2,Classe.OBJETO,"tabu"));}
   }else{ // opiniao: [tema][e][bom/ruim] porque [verbo][objeto2]
    pecas.add(new Bloco(objeto,Classe.OBJETO,"memoria"));
    pecas.add(new Bloco("e",Classe.LIGACAO,"tabu"));
    pecas.add(new Bloco(notaOpiniao>=0?"bom":"ruim",
     Classe.QUALIDADE,"memoria"));
    if(objeto2!=null){
     pecas.add(new Bloco("porque",Classe.LIGACAO,"tabu"));
     pecas.add(new Bloco(par[1],Classe.VERBO,"tabu"));
     pecas.add(new Bloco(objeto2,Classe.OBJETO,"tabu"));}}
   boolean encaixou=true;
   for(int i=1;i<pecas.size();i++)
    if(!encaixa(pecas.get(i-1).classe,pecas.get(i).classe))
     encaixou=false;
   if(!encaixou||pecas.size()<3)continue;
   StringBuilder sb=new StringBuilder();
   for(Bloco b:pecas){
    if(sb.length()>0)sb.append(' ');sb.append(b.palavra);}
   String frase=sb.toString();
   return Character.toUpperCase(frase.charAt(0))
    +frase.substring(1)+".";}
  return null;}
 // ---------- persistencia do tabu ----------
 public String serializar(){
  List<Map.Entry<String,Map<Classe,Integer>>>todas=
   new ArrayList<Map.Entry<String,Map<Classe,Integer>>>(
    classeDaPalavra.entrySet());
  Collections.sort(todas,
   new Comparator<Map.Entry<String,Map<Classe,Integer>>>(){
    public int compare(Map.Entry<String,Map<Classe,Integer>>a,
      Map.Entry<String,Map<Classe,Integer>>b){
     return soma(b.getValue())-soma(a.getValue());}});
  StringBuilder sb=new StringBuilder();int linhas=0;
  for(Map.Entry<String,Map<Classe,Integer>>e:todas){
   if(linhas>=400)break;
   for(Map.Entry<Classe,Integer>c:e.getValue().entrySet()){
    if(linhas>=400)break;
    sb.append("B\t").append(e.getKey().replaceAll("[\\t\\n]"," "))
     .append('\t').append(c.getKey().name()).append('\t')
     .append(c.getValue()).append('\n');linhas++;}}
  return sb.toString();}
 private static int soma(Map<Classe,Integer>m){
  int s=0;for(int v:m.values())s+=v;return s;}
 public void desserializar(String dados){
  if(dados==null)return;
  for(String linha:dados.split("\n")){
   String[]p=linha.split("\t",4);
   if(p.length<4||!p[0].equals("B"))continue;
   try{registrar(p[1],Classe.valueOf(p[2]),
    Math.max(1,Math.min(50,Integer.parseInt(p[3]))));}
   catch(Exception ignorado){}}}
 /** Esquece o tabu aprendido; pecas base ficam. */
 public void limparAprendido(){
  classeDaPalavra.clear();junto.clear();
  for(Map<String,Integer>p:pool.values())p.clear();
  for(String w:SUJEITOS)registrar(w,Classe.SUJEITO,2);
  for(String[]par:VERBO_PARES){
   registrar(par[0],Classe.VERBO,2);registrar(par[1],Classe.VERBO,2);}
  for(String w:OBJETOS_BASE)registrar(w,Classe.OBJETO,2);
  for(String w:QUALIDADES_BASE)registrar(w,Classe.QUALIDADE,2);
  for(String w:TEMPOS)registrar(w,Classe.TEMPO,1);
  for(String w:LUGARES)registrar(w,Classe.LUGAR,1);}}
