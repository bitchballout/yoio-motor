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
 // 13.12: morfologia virtual — paradigma verbal completo,
 // plural de objeto/qualidade e adverbio em -mente gerados
 // por regra na hora, sem guardar 1 milhao de strings nem
 // inchar o APK. Contagem distinta de verdade: cada forma
 // gerada que nao esta na Trie entra uma vez so no placar
 // (hash de 64 bits, conjunto descartado depois de contar).
 // Reconhecimento e reverso: conhece() desfaz a regra ate a
 // base ensinada. Sorteio gera a forma na hora pro gerador.
 private int formasVirtuais=0;
 private int conjugacoesVirtuais=0;
 private int pluraisVirtuais=0;
 private int adverbiosVirtuais=0;
 private final Map<String,Boolean>cacheVirtual=
  new LinkedHashMap<String,Boolean>();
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
  Collections.sort(ingles);Collections.sort(qualidades);
  Collections.sort(verbos);
  ensinarFormasVirtuais();
  // retorno = palavras do asset; giria/flexionada sao ensino
  // extra por cima, contados no vocabulario do gerador.
  return doAsset;}
 /** Palavra canonica existe na lista ou e forma virtual
  * gerada por regra de uma base ensinada (13.12)? */
 public boolean conhece(String palavraCanonica){
  if(palavraCanonica==null)return false;
  String w=Normalizador.canonico(palavraCanonica);
  return trie.contem(w)||conheceVirtual(w);}
 /** Reconhecimento reverso da morfologia virtual: desfaz
  * plural/-mente/conjugacao ate uma base ensinada e confere
  * se a regra gera exatamente esta forma. */
 public boolean conheceVirtual(String palavraCanonica){
  if(palavraCanonica==null)return false;
  String w=Normalizador.canonico(palavraCanonica);
  if(w.length()<4||formasVirtuais==0)return false;
  Boolean cache=cacheVirtual.get(w);
  if(cache!=null)return cache.booleanValue();
  boolean ok=conheceVirtualSemCache(w);
  if(cacheVirtual.size()>4096)cacheVirtual.clear();
  cacheVirtual.put(w,ok);
  return ok;}
 private boolean conheceVirtualSemCache(String w){
  // plural: objetos/qualidades -> pluralDe(base) == w
  for(String base:basesPlural(w))
   if((Collections.binarySearch(objetos,base)>=0
     ||Collections.binarySearch(qualidades,base)>=0)
    &&w.equals(pluralDe(base)))return true;
  // adverbio em -mente: qualidade -> adverbioMente(base) == w
  if(w.endsWith("mente")&&w.length()>7){
   String radical=w.substring(0,w.length()-5);
   for(String base:new String[]{radical,radical.substring(0,
     Math.max(0,radical.length()-1))+"o",
     radical.substring(0,Math.max(0,radical.length()-1))+"a"})
    if(Collections.binarySearch(qualidades,base)>=0
      &&w.equals(adverbioMente(base)))return true;}
  // conjugacao: candidatos a infinitivo pelos sufixos do
  // paradigma; so vale se o infinitivo foi ensinado e a
  // regra gera exatamente esta forma dele.
  for(String infinitivo:candidatosInfinitivo(w))
   if(Collections.binarySearch(verbos,infinitivo)>=0
     &&paradigmaVerbo(infinitivo).contains(w))return true;
  return false;}
 private List<String>basesPlural(String w){
  List<String>out=new ArrayList<String>();
  if(w.endsWith("oes")&&w.length()>5)out.add(w.substring(0,w.length()-3)+"ao");
  if(w.endsWith("eis")&&w.length()>5)out.add(w.substring(0,w.length()-3)+"il");
  if(w.endsWith("is")&&w.length()>4)out.add(w.substring(0,w.length()-2)+"l");
  if(w.endsWith("ns")&&w.length()>4)out.add(w.substring(0,w.length()-2)+"m");
  if(w.endsWith("es")&&w.length()>4){
   out.add(w.substring(0,w.length()-2));
   out.add(w.substring(0,w.length()-1));}
  if(w.endsWith("s")&&w.length()>3)out.add(w.substring(0,w.length()-1));
  return out;}
 private List<String>candidatosInfinitivo(String w){
  Set<String>out=new LinkedHashSet<String>();
  // futuro/condicional: sufixo colado no infinitivo inteiro
  for(String suf:new String[]{"ei","as","a","emos","eis","ao",
    "ia","ias","iamos","ieis","iam"})
   if(w.endsWith(suf)&&w.length()>suf.length()+3){
    String base=w.substring(0,w.length()-suf.length());
    if(base.endsWith("ar")||base.endsWith("er")
      ||base.endsWith("ir"))out.add(base);}
  // resto do paradigma: radical + sufixo -> radical+ar/er/ir
  for(String suf:SUFIXOS_PARADIGMA)
   if(w.endsWith(suf)&&w.length()>suf.length()+2){
    String radical=w.substring(0,w.length()-suf.length());
    out.add(radical+"ar");out.add(radical+"er");
    out.add(radical+"ir");
    // ajuste ortografico er/ir: protejo<-proteger, sigo<-seguir
    if(radical.endsWith("j"))
     out.add(radical.substring(0,radical.length()-1)+"ger");
    if(radical.endsWith("g")){
     String semG=radical.substring(0,radical.length()-1);
     out.add(semG+"guir");out.add(semG+"guer");}
    if(radical.endsWith("c")){
     out.add(radical.substring(0,radical.length()-1)+"quir");}
    // alternancia reversa -ir: sigo<-seguir (i veio de e),
    // durmo<-dormir (u veio de o)
    if(suf.equals("o")||suf.startsWith("a")){
     for(int i=radical.length()-1;i>=0;i--){
      char ch=radical.charAt(i);
      if("aeiou".indexOf(ch)>=0){
       String alt=null;
       if(ch=='i')alt=radical.substring(0,i)+"e"
        +radical.substring(i+1);
       if(ch=='u')alt=radical.substring(0,i)+"o"
        +radical.substring(i+1);
       if(alt!=null){out.add(alt+"ir");
        if(alt.endsWith("g"))out.add(alt+"uir");}
       break;}}}}
  return new ArrayList<String>(out);}
 private static final String[]SUFIXOS_PARADIGMA={
  "avamos","aveis","assemos","asseis","essemos","esseis",
  "issemos","isseis","iamos","ieis","astes","estes","istes",
  "ardes","erdes","irdes","armos","ermos","irmos","asses",
  "esses","isses","assem","essem","issem","aram","eram",
  "iram","avam","avas","ando","endo","indo","ados","adas",
  "idos","idas","amos","emos","imos","aste","este","iste",
  "ava","ais","eis","ado","ada","ido","ida","asse","esse",
  "isse","ares","eres","ires","arem","erem","irem","ias",
  "iam","ou","eu","iu","ei","ai","as","es","is","am","em",
  "ar","er","ir","ia","o","a","e","i"};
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
  if(p.length()==0||conhece(p))return p;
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
 /** 13.11: giria/abreviacao do criador entra no vocabulario do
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
 /**
  * 13.12: paradigma verbal completo por regra (presente,
  * preterito, imperfeito, futuro, condicional, subjuntivo
  * presente/imperfeito/futuro, imperativo, gerundio e
  * participio m/f/pl), forma canonica sem acento. Forma
  * ortograficamente incerta na forma canonica (verbo -ar com
  * radical em c/g diante de e: fiquei/paguei) nao entra —
  * plausivel vale mais que numero inflado.
  */
 private static final Set<String>IRREGULARES=new HashSet<String>(
  Arrays.asList("querer","poder","saber","dizer","fazer","trazer",
   "perder","valer","haver","ouvir","odiar","ansiar","mediar",
   "remediar","incendiar"));
 private static final String[]SUFIXOS_AR={
  "o","as","a","amos","ais","am","ei","aste","ou","astes","aram",
  "ava","avas","avamos","aveis","avam","e","es","emos","eis","em",
  "asse","asses","assemos","asseis","assem","ar","ares","armos",
  "ardes","arem","ai","ando","ado","ada","ados","adas"};
 private static final String[]SUFIXOS_ER={
  "o","es","e","emos","eis","em","i","este","eu","estes","eram",
  "ia","ias","iamos","ieis","iam","a","as","amos","ais","am",
  "esse","esses","essemos","esseis","essem","er","eres","ermos",
  "erdes","erem","ei","endo","ido","ida","idos","idas"};
 private static final String[]SUFIXOS_IR={
  "o","es","e","imos","is","em","i","iste","iu","istes","iram",
  "ia","ias","iamos","ieis","iam","a","as","amos","ais","am",
  "isse","isses","issemos","isseis","issem","ir","ires","irmos",
  "irdes","irem","indo","ido","ida","idos","idas"};
 public List<String>paradigmaVerbo(String infinitivo){
  List<String>out=new ArrayList<String>();
  if(infinitivo==null)return out;
  String v=Normalizador.canonico(infinitivo);
  if(v.length()<5||!(v.endsWith("ar")||v.endsWith("er")
    ||v.endsWith("ir")))return out;
  // irregular conhecido nao entra no paradigma regular:
  // forma errada nao vira palavra ensinada
  if(IRREGULARES.contains(v))return out;
  String radical=v.substring(0,v.length()-2);
  String term=v.substring(v.length()-2);
  String[]sufixos=term.equals("ar")?SUFIXOS_AR
   :term.equals("er")?SUFIXOS_ER:SUFIXOS_IR;
  boolean incertoAr=term.equals("ar")
   &&(radical.endsWith("c")||radical.endsWith("g"));
  for(String suf:sufixos){
   if(incertoAr&&(suf.equals("ei")||suf.startsWith("e")))
    continue;
   String base=radical;
   String sufUso=suf;
   // -ear: passear->passeio/passeia/passeie
   if(term.equals("ar")&&radical.endsWith("e")
     &&(suf.equals("o")||suf.equals("a")||suf.equals("am")
       ||suf.equals("e")||suf.equals("es")||suf.equals("em")))
    sufUso="i"+suf;
   // -ir com alternancia: seguir->sigo/siga (e->i),
   // dormir->durmo/durma (o->u) no eu e no subjuntivo
   if(term.equals("ir")&&(suf.equals("o")||suf.startsWith("a"))){
    int vogal=-1;
    // seguir: radical segu, a vogal que alterna e o e
    int limite=base.length()-1;
    if(base.endsWith("gu")||base.endsWith("qu"))limite--;
    for(int i=limite;i>=0;i--)
     if("aeiou".indexOf(base.charAt(i))>=0){vogal=i;break;}
    if(vogal>=0&&base.charAt(vogal)=='e')
     base=base.substring(0,vogal)+"i"+base.substring(vogal+1);
    else if(vogal>=0&&base.charAt(vogal)=='o'
      &&!base.endsWith("lor")&&!base.endsWith("plod"))
     base=base.substring(0,vogal)+"u"+base.substring(vogal+1);}
   // er/ir diante de o/a: proteger->protejo/proteja,
   // seguir->sigo/siga, delinquir->delinco/delinca
   if(!term.equals("ar")&&(suf.equals("o")||suf.startsWith("a"))){
    if(base.endsWith("g")&&!base.endsWith("gu"))
     base=base.substring(0,base.length()-1)+"j";
    else if(base.endsWith("gu"))
     base=base.substring(0,base.length()-1);
    else if(base.endsWith("qu"))
     base=base.substring(0,base.length()-2)+"c";}
   String forma=base+sufUso;
   if(forma.length()>=4)out.add(forma);}
  // futuro e condicional: sufixo no infinitivo inteiro
  for(String suf:new String[]{"ei","as","a","emos","eis","ao",
    "ia","ias","iamos","ieis","iam"}){
   out.add(v+suf);}
  return out;}
 /** 13.12: forma verbal por indice do paradigma (0 eu
  * presente, 2 ele presente, 6 eu preterito, 8 ele preterito,
  * 11 eu imperfeito, 41 eu futuro, 42 eu condicional), gerada
  * na hora com os mesmos ajustes do paradigma completo. */
 public String formaVerbo(String infinitivo,int indice){
  if(infinitivo==null)return null;
  String v=Normalizador.canonico(infinitivo);
  if(v.length()<5||!(v.endsWith("ar")||v.endsWith("er")
    ||v.endsWith("ir"))||IRREGULARES.contains(v))return null;
  if(indice==41)return v+"ei";
  if(indice==42)return v+"ia";
  String radical=v.substring(0,v.length()-2);
  String term=v.substring(v.length()-2);
  String[]sufixos=term.equals("ar")?SUFIXOS_AR
   :term.equals("er")?SUFIXOS_ER:SUFIXOS_IR;
  if(indice<0||indice>=sufixos.length)return null;
  String suf=sufixos[indice];
  boolean incertoAr=term.equals("ar")
   &&(radical.endsWith("c")||radical.endsWith("g"));
  if(incertoAr&&(suf.equals("ei")||suf.startsWith("e")))
   return null;
  String base=radical;String sufUso=suf;
  if(term.equals("ar")&&radical.endsWith("e")
    &&(suf.equals("o")||suf.equals("a")||suf.equals("am")
      ||suf.equals("e")||suf.equals("es")||suf.equals("em")))
   sufUso="i"+suf;
  if(term.equals("ir")&&(suf.equals("o")||suf.startsWith("a"))){
   int vogal=-1;int limite=base.length()-1;
   if(base.endsWith("gu")||base.endsWith("qu"))limite--;
   for(int i=limite;i>=0;i--)
    if("aeiou".indexOf(base.charAt(i))>=0){vogal=i;break;}
   if(vogal>=0&&base.charAt(vogal)=='e')
    base=base.substring(0,vogal)+"i"+base.substring(vogal+1);
   else if(vogal>=0&&base.charAt(vogal)=='o'
     &&!base.endsWith("lor")&&!base.endsWith("plod"))
    base=base.substring(0,vogal)+"u"+base.substring(vogal+1);}
  if(!term.equals("ar")&&(suf.equals("o")||suf.startsWith("a"))){
   if(base.endsWith("g")&&!base.endsWith("gu"))
    base=base.substring(0,base.length()-1)+"j";
   else if(base.endsWith("gu"))
    base=base.substring(0,base.length()-1);
   else if(base.endsWith("qu"))
    base=base.substring(0,base.length()-2)+"c";}
  String forma=base+sufUso;
  return forma.length()>=4?forma:null;}
 /** 13.12: plural regular de objeto/qualidade, ou null se a
  * forma e invariavel/incerta (terminada em s, -il ambiguo
  * fora da lista conhecida). */
 public String pluralDe(String base){
  if(base==null)return null;
  String w=Normalizador.canonico(base);
  if(w.length()<3||w.endsWith("s"))return null;
  if(w.endsWith("ao"))return w.substring(0,w.length()-2)+"oes";
  if(w.endsWith("il")){
   if(Arrays.asList("facil","dificil","util","fragil","docil",
     "fertil","esteril","volatil","versatil","movel","imovel")
     .contains(w))return w.substring(0,w.length()-2)+"eis";
   return w.substring(0,w.length()-1)+"is";}
  if(w.endsWith("l"))return w.substring(0,w.length()-1)+"is";
  if(w.endsWith("m"))return w.substring(0,w.length()-1)+"ns";
  if(w.endsWith("r")||w.endsWith("z"))return w+"es";
  return w+"s";}
 /** 13.12: adverbio em -mente de qualidade ensinada. */
 public String adverbioMente(String qualidade){
  if(qualidade==null)return null;
  String w=Normalizador.canonico(qualidade);
  if(w.length()<4)return null;
  if(w.endsWith("o"))return w.substring(0,w.length()-1)+"amente";
  if(w.endsWith("a")||w.endsWith("e")||w.endsWith("l"))
   return w+"mente";
  return null;}
 /**
  * 13.12: conta as formas virtuais distintas (paradigma
  * verbal completo + plural + -mente) que nao estao na Trie
  * — ou seja, alem das 422 mil ja ensinadas. Conjunto de
  * hashes de 64 bits so durante a contagem, descartado
  * depois: memoria de pico pequena, APK nao incha e a
  * forma continua disponivel por regra (sorteio/reconhece).
  */
 private void ensinarFormasVirtuais(){
  // tabela aberta de hashes: sem boxing de 1 milhao de Long
  long[]tabela=new long[1<<21];
  boolean[]ocupado=new boolean[1<<21];
  int[]total=new int[1];
  int conj=0,plur=0,adv=0;
  for(String v:verbos)
   for(String f:paradigmaVerbo(v))
    if(!trie.contem(f)&&registrarHash(tabela,ocupado,total,f))conj++;
  conjugacoesVirtuais=conj;
  for(String base:objetos){
   String f=pluralDe(base);
   if(f!=null&&!trie.contem(f)
     &&registrarHash(tabela,ocupado,total,f))plur++;}
  for(String base:qualidades){
   String f=pluralDe(base);
   if(f!=null&&!trie.contem(f)
     &&registrarHash(tabela,ocupado,total,f))plur++;}
  pluraisVirtuais=plur;
  for(String base:qualidades){
   String f=adverbioMente(base);
   if(f!=null&&!trie.contem(f)
     &&registrarHash(tabela,ocupado,total,f))adv++;}
  adverbiosVirtuais=adv;
  formasVirtuais=total[0];}
 private static boolean registrarHash(long[]tabela,
   boolean[]ocupado,int[]total,String forma){
  long h=hash64(forma);
  int mascara=tabela.length-1;
  int i=(int)(h&(long)mascara);
  while(ocupado[i]){
   if(tabela[i]==h)return false;
   i=(i+1)&mascara;}
  ocupado[i]=true;tabela[i]=h;total[0]++;
  return true;}
 private static long hash64(String s){
  long h=0xcbf29ce484222325L;
  for(int i=0;i<s.length();i++){
   h^=s.charAt(i);h*=0x100000001b3L;}
  h^=h>>>33;h*=0xff51afd7ed558ccdL;
  h^=h>>>33;h*=0xc4ceb9fe1a85ec53L;
  h^=h>>>33;return h;}
 public int formasVirtuais(){return formasVirtuais;}
 public int conjugacoesVirtuais(){return conjugacoesVirtuais;}
 public int pluraisVirtuais(){return pluraisVirtuais;}
 public int adverbiosVirtuais(){return adverbiosVirtuais;}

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
  * regra + ingles basico distinto + morfologia virtual
  * 13.12 (paradigma completo, plural, -mente, gerados na
  * hora). Giria ja esta em objetos. */
 public int vocabularioGerador(){
  return objetos.size()+qualidades.size()+verbos.size()
   +flexionadas.size()+ingles.size()+formasVirtuais;}
 public boolean ehObjetoGerador(String w){
  return w!=null&&Collections.binarySearch(objetos,
   Normalizador.canonico(w))>=0;}
 public boolean ehQualidadeGerador(String w){
  return w!=null&&Collections.binarySearch(qualidades,
   Normalizador.canonico(w))>=0;}
 public boolean ehVerboGerador(String w){
  return w!=null&&Collections.binarySearch(verbos,
   Normalizador.canonico(w))>=0;}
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
  // 13.12 classes virtuais: forma gerada na hora da base
  // ensinada — disponivel ao gerador/Markov sem guardar a
  // lista gigante. "conjugada" = paradigma verbal completo,
  // "plural" = plural regular, "mente" = adverbio.
  if("conjugada".equals(classe)||"plural".equals(classe)
    ||"mente".equals(classe))
   return sortearVirtual(classe,tema,semente);
  List<String>lista="verbo".equals(classe)?verbos
   :"qualidade".equals(classe)?qualidades
   :"flexionada".equals(classe)?flexionadas
   :"ingles".equals(classe)?ingles:objetos;
  if(lista.isEmpty())return null;
  Random rnd=new Random(semente*31L+classe.hashCode());
  List<String>pool=poolTema(lista,tema);
  // palavra comum pesa: curta, com vogal, sem encontro
  // consonantal estranho — rara nao domina a frase
  String melhor=null;
  for(int t=0;t<120;t++){
   // metade vies de tema, metade lista inteira: inicial do
   // tema nao pode forcar palavra rara na conversa
   List<String>fonte=(t%2==0)?pool:lista;
   String w=fonte.get(rnd.nextInt(fonte.size()));
   if(melhor==null||w.length()<melhor.length())melhor=w;
   if(comum(w))return w;}
  return melhor;}
 private List<String>poolTema(List<String>lista,String tema){
  if(tema==null||tema.length()==0)return lista;
  char ini=tema.charAt(0);
  int lo=0,hi=lista.size();
  while(lo<hi){int mid=(lo+hi)/2;
   if(lista.get(mid).charAt(0)<ini)lo=mid+1;else hi=mid;}
  int fim=lo;
  while(fim<lista.size()&&lista.get(fim).charAt(0)==ini)fim++;
  return fim-lo>=20?lista.subList(lo,fim):lista;}
 private static boolean comum(String w){
  if(w==null||w.length()<4||w.length()>7)return false;
  if(!w.matches(".*[aeiou].*"))return false;
  if(w.matches(".*[^aeiou]{3,}.*"))return false;
  if(w.endsWith("x")||w.endsWith("z"))return false;
  // sufixo de palavra rara/tecnica nao domina a conversa
  if(w.matches(".*(ico|ica|ismo|ista|agem|mento|ancia|encia|"
    +"orio|oria|avel|ivel|uoso|uosa|oso|osa|ivo|iva|ado|ada|"
    +"ido|ida|ino|ina|eiro|eira)$"))return false;
  if(w.matches(".*[xkwy].*"))return false;
  int vogais=0;
  for(int i=0;i<w.length();i++)
   if("aeiou".indexOf(w.charAt(i))>=0)vogais++;
  return vogais*2>=w.length()-1;}
 private String sortearVirtual(String classe,String tema,
   long semente){
  Random rnd=new Random(semente*31L+classe.hashCode());
  String melhor=null;
  for(int t=0;t<120;t++){
   String forma=null;String base=null;
   if("conjugada".equals(classe)){
    List<String>pool=poolTema(verbos,tema);
    if(pool.isEmpty())return null;
    base=(t%2==0?pool:verbos).get(rnd.nextInt((t%2==0?pool:verbos).size()));
    List<String>formas=paradigmaVerbo(base);
    if(formas.isEmpty())continue;
    forma=formas.get(rnd.nextInt(formas.size()));
    if(forma.equals(base))continue;
   }else if("plural".equals(classe)){
    List<String>pool=poolTema(objetos,tema);
    if(pool.isEmpty())return null;
    base=(t%2==0?pool:objetos).get(rnd.nextInt((t%2==0?pool:objetos).size()));
    forma=pluralDe(base);
   }else{
    List<String>pool=poolTema(qualidades,tema);
    if(pool.isEmpty())return null;
    base=(t%2==0?pool:qualidades).get(rnd.nextInt((t%2==0?pool:qualidades).size()));
    forma=adverbioMente(base);}
   if(forma==null)continue;
   if(melhor==null)melhor=forma;
   // forma nova (fora da Trie), base comum e curta ganha:
   // rara virtual fica disponivel, mas nao domina a frase
   if(!trie.contem(forma)&&comum(base)
     &&forma.length()>=4&&forma.length()<=11
     &&forma.matches(".*[aeiou].*")
     &&!forma.matches(".*[^aeiou]{3,}.*")
     &&!forma.matches(".*(ico|ica|ismo|ista)$"))return forma;}
  return melhor;}
 public int tamanho(){return trie.tamanho();}
 /** Nós da árvore: prova de que prefixo é compartilhado. */
 public int nos(){return trie.nos();}
}
