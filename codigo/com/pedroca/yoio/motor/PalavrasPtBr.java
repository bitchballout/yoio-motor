package com.pedroca.yoio.motor;
import java.io.*;
import java.util.*;
import java.util.zip.GZIPInputStream;
/**
 * 11.0: lista de palavras pt-BR no dicionario do yoio.
 * 11.5: a lista mora numa Trie (árvore de prefixos) em vez de
 * HashSet — busca por palavra/prefixo custa o tamanho da palavra,
 * completar prefixo é descer a árvore e a correção de digitação
 * (Levenshtein podado na árvore + Jaro-Winkler) não varre as
 * 261.956 palavras uma a uma.
 *
 * Fonte: pythonprobr/palavras (palavras.txt, derivada do dicionario
 * do corretor ortografico do LibreOffice), filtrada pra forma
 * canonica (minuscula, sem acento, so letras, 4-18 letras, sem
 * repetidas) e comprimida com front-coding + gzip no asset
 * separado assets/palavras-ptbr.txt.gz.
 *
 * Licenca: a LISTA continua MPL-2.0 (copyleft por arquivo), com o
 * texto em assets/palavras-LICENSE-MPL-2.0.txt e atribuicao em
 * assets/palavras-NOTICE.txt. O resto do yoio segue MIT.
 *
 * Ela so prova que a palavra EXISTE em portugues: nao traz classe,
 * sentido nem frequencia. Serve pro classificador nao mandar
 * palavra comum pro Wikcionario como se fosse desconhecida — e,
 * desde a 11.5, pra corrigir erro de digitacao antes disso.
 */
public final class PalavrasPtBr{
 private final Trie trie=new Trie();
 // 13.10: vocabulario do gerador — as mesmas palavras da Trie,
 // classificadas por forma (sufixo) em objeto/qualidade/verbo,
 // pra ele montar frase com palavra que nunca viu no corpus.
 private final List<String>objetos=new ArrayList<String>();
 private final List<String>qualidades=new ArrayList<String>();
 private final List<String>verbos=new ArrayList<String>();
 // 13.11: formas flexionadas geradas por regra a partir dos
 // verbos (conjugacao regular), so as que NAO ja estao no
 // dicionario — contagem distinta, sem inflar com duplicata.
 private final List<String>flexionadas=new ArrayList<String>();
 // 13.11: ingles basico pro modo internacional, distinto do pt.
 private final List<String>ingles=new ArrayList<String>();
 private int giriasEnsinadas=0;
 /** Carrega o asset front-coded+gzip. Retorna quantas palavras. */
 public synchronized int carregar(InputStream entrada)throws IOException{
  BufferedReader leitor=new BufferedReader(new InputStreamReader(
   new GZIPInputStream(entrada),"UTF-8"));
  String linha,anterior="";int doAsset=0;
  while((linha=leitor.readLine())!=null){
   if(linha.length()==0||linha.charAt(0)=='#')continue;
   int i=0;while(i<linha.length()&&Character.isDigit(linha.charAt(i)))i++;
   if(i==0)continue;
   int comum=Integer.parseInt(linha.substring(0,i));
   if(comum>anterior.length())comum=anterior.length();
   String palavra=anterior.substring(0,comum)+linha.substring(i);
   trie.inserir(palavra);classificar(palavra);anterior=palavra;
   doAsset++;}
  leitor.close();
  ensinarGirias();
  ensinarFlexionadas();
  ensinarIngles();
  Collections.sort(objetos);Collections.sort(flexionadas);
  Collections.sort(ingles);
  // retorno = palavras do asset; giria/flexionada sao ensino
  // extra por cima, contados no vocabulario do gerador.
  return doAsset;}
 /** Palavra canonica existe na lista? */
 public boolean conhece(String palavraCanonica){
  return palavraCanonica!=null&&trie.contem(palavraCanonica);}
 /** Completar prefixo na árvore, em ordem alfabética. */
 public List<String> prefixo(String inicio,int limite){
  return trie.prefixo(Normalizador.canonico(inicio),limite);}
 /**
  * Correção de digitação contra o dicionário inteiro: candidatas
  * por Levenshtein podado na Trie, escolha com margem por
  * Jaro-Winkler. Devolve a própria palavra quando não há correção
  * segura (palavra nova de verdade continua nova).
  */
 public String corrigir(String digitada){
  String p=Normalizador.canonico(digitada);
  if(p.length()==0||trie.contem(p))return p;
  int max=Corretor.limiar(p.length());
  if(max==0||trie.tamanho()==0)return p;
  return Corretor.escolher(p,trie.candidatas(p,max));}
 /** 13.10/13.11: classe pela forma da palavra (sufixo denuncia).
  * 13.11 classifica TODAS: curta e longa tambem entram (a longa
  * pesa pouco no sorteio, que prefere palavra curta/comum). */
 private void classificar(String w){
  int n=w.length();
  if(n>=5&&(w.endsWith("ar")||w.endsWith("er")||w.endsWith("ir"))
    &&!w.equals("lugar")&&!w.equals("particular"))
   verbos.add(w);
  else if(w.matches(".*(oso|osa|ivo|iva|ante|ente|avel|ivel|"
    +"ico|ica|ado|ada|ido|ida)$"))qualidades.add(w);
  else objetos.add(w);}
 /** 13.11: giria/abreviacao do Pedro entra no vocabulario do
  * gerador (e na Trie: palavra conhecida, nao vai pro
  * Wikcionario). So palavra unica fora do dicionario conta. */
 private void ensinarGirias(){
  for(String g:Giria.palavras()){
   String c=Normalizador.canonico(g);
   if(c.length()<2||c.contains(" ")||trie.contem(c))continue;
   trie.inserir(c);objetos.add(c);giriasEnsinadas++;}}
 /**
  * 13.11: conjugacao regular por regra dos verbos ensinados:
  * presente (eu/ele/nos), passado (ele), gerundio e participio
  * (m/f). So forma que nao existe no dicionario entra na lista
  * sorteavel — numero distinto de verdade, sem duplicata.
  */
 private void ensinarFlexionadas(){
  Set<String>vistas=new HashSet<String>();
  for(String v:verbos){
   if(v.length()<5)continue;
   String radical=v.substring(0,v.length()-2);
   String term=v.substring(v.length()-2);
   String[]formas;
   if(term.equals("ar"))formas=new String[]{radical+"o",
    radical+"a",radical+"amos",radical+"ou",radical+"ando",
    radical+"ado",radical+"ada",radical+"aram",radical+"ava"};
   else if(term.equals("er"))formas=new String[]{radical+"o",
    radical+"e",radical+"emos",radical+"eu",radical+"endo",
    radical+"ido",radical+"ida",radical+"eram",radical+"ia"};
   else formas=new String[]{radical+"o",radical+"e",
    radical+"imos",radical+"iu",radical+"indo",radical+"ido",
    radical+"ida",radical+"iram",radical+"ia"};
   for(String f:formas){
    if(f.length()<4||trie.contem(f)||!vistas.add(f))continue;
    flexionadas.add(f);
    // forma flexionada tambem e palavra conhecida: corretor
    // nao rouba "aprendeu/comprei" como erro de digitacao.
    trie.inserir(f);}}}
 /** 13.11: ingles basico (modo internacional), lista propria
  * de palavras comuns; so conta a que nao ja e palavra pt. */
 private void ensinarIngles(){
  for(String w:INGLES.split(" ")){
   if(w.length()<2||trie.contem(w)||ingles.contains(w))continue;
   ingles.add(w);}}
 private static final String INGLES=
  "time year people way day man thing woman life child world school state family student group country problem"
  +"hand part place case week company system program question work government number night point home water room mother"
  +"area money story fact month lot right study book eye job word business issue side kind head house"
  +"service friend father power hour game line end member law car city community name team minute idea body"
  +"information back parent face others level office door health person art war history party result change morning reason"
  +"research girl boy moment air teacher force education love human music food dog cat sun moon star rain"
  +"snow wind fire earth sea river mountain tree flower bird fish horse song movie phone computer happy sad"
  +"good bad big small new old young hot cold fast slow easy hard true free open close start"
  +"stop play learn speak listen read write walk run jump sing dance cook eat drink sleep wake dream"
  +"smile laugh cry think feel know want need like hate hope wish help thank please hello goodbye yes"
  +"no maybe today tomorrow yesterday window table chair bed kitchen garden street park store market hospital station airport"
  +"beach island forest lake bridge road train bus bike boat plane price cheap expensive busy tired hungry thirsty"
  +"sick healthy strong weak beautiful ugly funny serious quiet loud bright dark clean dirty safe dangerous ready early"
  +"late always never sometimes often together alone again still already really very much many few more less first"
  +"last next same different other another every each all some any none who what when where why how"
  +"which whose whom this that these those here there near far inside outside above below between behind front"
  +"left up down in out on off over under with without for from about into through after before"
  +"during because but and or if then so as than too also just only even well now actually"
  +"probably perhaps almost quite rather pretty fairly enough indeed instead however therefore otherwise meanwhile finally recently currently generally"
  +"usually normally especially simply literally seriously honestly basically exactly totally completely definitely certainly surely clearly obviously naturally fortunately"
  +"unfortunately surprisingly interestingly importantly hopefully thankfully luckily sadly happily angrily quietly quickly slowly carefully easily hardly barely nearly"
  +"mostly mainly partly largely fully entirely perfectly strongly deeply highly widely closely directly apple banana orange grape lemon"
  +"strawberry bread cheese butter egg milk coffee tea juice cake pizza rice bean meat chicken salad soup fruit"
  +"vegetable potato tomato onion garlic salt sugar honey breakfast lunch dinner delicious plate cup fork knife spoon bottle"
  +"glass ear nose mouth tooth tongue neck shoulder arm finger leg foot knee chest heart brain blood bone"
  +"skin hair voice cow pig sheep goat duck bear wolf fox rabbit mouse snake frog butterfly bee ant"
  +"spider elephant lion tiger monkey penguin shark whale turtle cloud storm thunder lightning rainbow sky ocean grass leaf"
  +"waterfall desert valley cave rock sand ice smoke lesson homework exam answer notebook pencil pen paper desk classroom"
  +"library science math geography language sport ball player winner prize angry afraid excited bored surprised proud shy brave"
  +"friendly careful polite honest patient generous curious creative sleepy awake soft warm cool sweet sour bitter salty fresh"
  +"dry wet heavy light full empty closed broken ancient modern simple difficult important useful useless possible impossible false"
  +"wrong similar special normal strange common rare public personal local national international swim fly climb watch look hear"
  +"smell taste touch teach rest shout whisper ask call talk tell show give take bring carry finish wait"
  +"try use make build break fix wash buy sell pay travel visit meet invite welcome sorry afternoon evening"
  +"weekend holiday birthday gift photo picture sister brother baby doctor nurse driver farmer artist singer writer leader worker"
  +"red blue green yellow purple pink brown black white gray gold silver color pale vivid accept achieve admire"
  +"admit advise afford agree allow announce apologize appear apply argue arrive attack avoid bake balance ban base battle"
  +"beat become beg behave believe belong bend benefit bet bite blame bless blind block blow boil borrow bounce"
  +"bow breathe brush burn bury calculate calm camp cancel catch cause celebrate challenge charge chase check cheer choose"
  +"chop circle claim clap clear collect comb come comfort command compare compete complain complete compose concentrate concern confess"
  +"confuse connect consider consist contain continue copy correct cough count cover crack crash create cross cure curve cut"
  +"cycle damage dare deal decide decorate decrease deliver depend describe design destroy develop die dig disappear discover discuss"
  +"divide doubt download draw dress drift drive drop earn edit educate elect embarrass employ encourage enjoy enter entertain"
  +"escape examine exchange excite excuse exercise exist expect explain explode export express extend fail faint fall fear feed"
  +"fetch fight fill film find fit flash float flood flow fold follow fool forget forgive freeze frighten fry"
  +"gather gaze generate gesture glance glow glue grab grade graduate greet grin grip guard guess guide happen harm"
  +"harvest heal heat hide hire hit hold hunt hurry hurt imagine improve include increase indicate influence inform injure"
  +"intend interest interrupt introduce invent involve join joke judge keep kick kill kiss knock label land launch leave"
  +"lend lie lift limit live load lock log lose lower manage march mark marry match matter measure melt"
  +"memorize mend mention move multiply murder nail neglect negotiate nod note notice obey observe obtain occur offend offer"
  +"operate order organize owe own pack paint pass paste pat pause peel perform permit pick pile pinch pity"
  +"plan plant plot plug polish poll ponder pop possess post pour practice praise pray predict prefer prepare present"
  +"preserve press pretend prevent print promise protect protest prove provide pull pump punish push put queue quit race"
  +"raise reach react realize receive recognize recommend record reduce reflect refuse regret relax release rely remain remember remind"
  +"remove rent repair repeat replace reply report rescue resemble resist resolve respect respond retire return reveal review reward"
  +"rhyme ride ring rinse risk roast roll rub ruin rule rush sack sail satisfy save say scare scatter"
  +"schedule scold scratch scream search seat secure see seek seem select send sense separate serve settle sew shake"
  +"share shave shelter shift shine shiver shock shoot shop shrink shut sigh sign signal sink sip sit skate"
  +"sketch ski slice slide slip smash snap sneeze sniff snore soak soap sob solve sort sound spare spark"
  +"spell spend spill spin split spoil spot spray spread spring squeeze stab stain stamp stand stare stay steal"
  +"steer step stick stir stitch straighten stream stretch strike string strip stroke struggle stuff subtract succeed suck suffer"
  +"suggest suit supply support suppose surprise surround survey survive suspect swallow swear sweep swing switch tame tap tear"
  +"tease telephone tempt test thaw throw tick tie tighten tip tire tour tow trace trade transfer translate treat"
  +"tremble trick trim trip trot trouble trust tug tumble turn twist type underline understand undo unite unlock unpack"
  +"untie update upgrade urge vanish vote wander warn waste wave wear weave weigh whistle widen win wink wipe"
  +"withdraw witness wonder worry wrap wreck wrestle yawn yell yield zoom";
 public int flexionadasGerador(){return flexionadas.size();}
 public int inglesGerador(){return ingles.size();}
 public int giriasGerador(){return giriasEnsinadas;}
 public boolean conheceIngles(String w){
  return w!=null&&ingles.contains(Normalizador.canonico(w));}
 /** Palavras distintas disponiveis pro gerador montar frase:
  * dicionario inteiro classificado + flexionadas novas por
  * regra + ingles basico distinto. Giria ja esta em objetos. */
 public int vocabularioGerador(){
  return objetos.size()+qualidades.size()+verbos.size()
   +flexionadas.size()+ingles.size();}
 public int objetosGerador(){return objetos.size();}
 public int qualidadesGerador(){return qualidades.size();}
 public int verbosGerador(){return verbos.size();}
 /**
  * Sorteia palavra da classe, vies de tema: mesma inicial do
  * tema quando existe (aliteracao ajuda a soar junto), palavra
  * curta pesa mais (rara/longa nao domina). Deterministico
  * pela semente: mesma conversa, mesma escolha.
  */
 public String sortear(String classe,String tema,long semente){
  List<String>lista="verbo".equals(classe)?verbos
   :"qualidade".equals(classe)?qualidades
   :"flexionada".equals(classe)?flexionadas
   :"ingles".equals(classe)?ingles:objetos;
  if(lista.isEmpty())return null;
  Random rnd=new Random(semente*31L+classe.hashCode());
  List<String>pool=lista;
  if(tema!=null&&tema.length()>0){
   char ini=tema.charAt(0);
   int lo=0,hi=lista.size();
   while(lo<hi){int mid=(lo+hi)/2;
    if(lista.get(mid).charAt(0)<ini)lo=mid+1;else hi=mid;}
   int fim=lo;
   while(fim<lista.size()&&lista.get(fim).charAt(0)==ini)fim++;
   if(fim-lo>=20)pool=lista.subList(lo,fim);}
  // palavra comum pesa: curta, com vogal, sem encontro
  // consonantal estranho — rara nao domina a frase
  String melhor=null;
  for(int t=0;t<40;t++){
   String w=pool.get(rnd.nextInt(pool.size()));
   if(melhor==null)melhor=w;
   if(w.length()>=4&&w.length()<=8
     &&w.matches(".*[aeiou].*")
     &&!w.matches(".*[^aeiou]{3,}.*")
     &&!w.endsWith("x")&&!w.endsWith("z"))return w;}
  return melhor;}
 public int tamanho(){return trie.tamanho();}
 /** Nós da árvore: prova de que prefixo é compartilhado. */
 public int nos(){return trie.nos();}
}
