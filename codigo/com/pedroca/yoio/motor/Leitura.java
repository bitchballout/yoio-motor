package com.pedroca.yoio.motor;
import java.util.*;
/**
 * 11.2 Leitura: tecnologia de regra pra ler a frase do jeito que a
 * pessoa digita — letra alongada ("dormiiiii"), troca ortográfica
 * de flexão (machuquei -> machucar, cheguei -> chegar), entidade
 * nomeada, negação com escopo ("não dormi" nega o dormir, não a
 * frase inteira), tempo relativo (hoje/ontem/amanhã/agora) e número
 * por extenso. Sem IA: é regra explícita, testável no TesteMotor.
 * O classificador usa isto pra não mandar palavra conhecida pro
 * Wikcionário nem pergunta pessoal pra pesquisa web.
 */
public final class Leitura{
 public static final class Resultado{
  public final List<String>entidades=new ArrayList<String>();
  public final List<String>negadas=new ArrayList<String>();
  public final List<String>tempos=new ArrayList<String>();
  public final List<Double>numeros=new ArrayList<Double>();
  public final boolean pergunta,exclamacao,alongada;
  Resultado(boolean p,boolean e,boolean a){pergunta=p;exclamacao=e;alongada=a;}
  public String descrever(){
   StringBuilder sb=new StringBuilder("leitura 🔎");
   if(!entidades.isEmpty())sb.append("\nentidade: ").append(juntar(entidades));
   if(!negadas.isEmpty())sb.append("\nnegação: não ").append(juntar(negadas));
   if(!tempos.isEmpty())sb.append("\ntempo: ").append(juntar(tempos));
   if(!numeros.isEmpty()){sb.append("\nnúmero: ");
    for(int i=0;i<numeros.size();i++){if(i>0)sb.append(", ");
     double n=numeros.get(i);
     sb.append(n==Math.floor(n)?String.valueOf((long)n):String.valueOf(n));}}
   sb.append("\ntipo: ").append(pergunta?"pergunta":exclamacao?"exclamação":"afirmação");
   if(alongada)sb.append(" · letra alongada (ênfase)");
   return sb.toString();}}
 private static String juntar(List<String>l){
  StringBuilder sb=new StringBuilder();
  for(String x:l){if(sb.length()>0)sb.append(", ");sb.append(x);}
  return sb.toString();}

 /** dormiiiii -> dormi; muitooo -> muito. Dupla legitima fica:
  * disse continua disse, carro continua carro (so 3+ colapsa). */
 public static String desalongar(String w){
  if(w==null)return "";
  StringBuilder sb=new StringBuilder();
  char[]cs=w.toCharArray();
  for(int i=0;i<cs.length;){
   int j=i;while(j<cs.length&&cs[j]==cs[i])j++;
   int fica=(j-i)>=3?1:(j-i);
   for(int k=0;k<fica;k++)sb.append(cs[i]);
   i=j;}
  return sb.toString();}
 public static String desalongarFrase(String t){
  StringBuilder sb=new StringBuilder();
  for(String w:t.split(" ")){if(sb.length()>0)sb.append(' ');
   sb.append(desalongar(w));}
  return sb.toString();}
 public static boolean temAlongamento(String raw){
  return raw!=null&&raw.matches("(?s).*(.)\\1{2,}.*");}

 /** Variantes ortográficas da flexão: machuqu- -> machuc- (machucar),
  * chegu- -> cheg- (chegar), comec- -> começ- já vem sem acento. */
 public static List<String>variantes(String w){
  List<String>out=new ArrayList<String>();
  if(w==null)return out;
  out.add(w);
  String d=desalongar(w);
  if(!out.contains(d))out.add(d);
  for(String base:new ArrayList<String>(out)){
   if(base.endsWith("qu"))out.add(base.substring(0,base.length()-2)+"c");
   if(base.endsWith("gu"))out.add(base.substring(0,base.length()-2)+"g");
   if(base.contains("ss"))out.add(base.replace("ss","s"));
   if(base.contains("rr"))out.add(base.replace("rr","r"));}
  return out;}

 private static final Map<String,Double>NUMEROS=new HashMap<String,Double>();
 static{Object[][]n={{"zero",0},{"um",1},{"uma",1},{"dois",2},{"duas",2},
  {"tres",3},{"quatro",4},{"cinco",5},{"seis",6},{"sete",7},{"oito",8},
  {"nove",9},{"dez",10},{"onze",11},{"doze",12},{"treze",13},{"catorze",14},
  {"quinze",15},{"dezesseis",16},{"dezessete",17},{"dezoito",18},
  {"dezenove",19},{"vinte",20},{"trinta",30},{"quarenta",40},
  {"cinquenta",50},{"sessenta",60},{"setenta",70},{"oitenta",80},
  {"noventa",90},{"cem",100},{"cento",100},{"mil",1000},{"milhao",1000000}};
  for(Object[]p:n)NUMEROS.put((String)p[0],((Number)p[1]).doubleValue());}
 /** "vinte e tres" -> 23; "3,5" -> 3.5; "67" -> 67. */
 public static List<Double>numeros(String raw){
  List<Double>out=new ArrayList<Double>();
  String t=Normalizador.canonico(raw);
  String[]w=t.split(" ");
  for(int i=0;i<w.length;i++){
   if(w[i].matches("[0-9]+")){out.add(Double.parseDouble(w[i]));continue;}
   Double base=NUMEROS.get(w[i]);
   if(base==null)continue;
   double valor=base;
   // composto: vinte e tres / cento e vinte e cinco
   int j=i;
   while(j+2<w.length&&w[j+1].equals("e")&&NUMEROS.containsKey(w[j+2])
      &&NUMEROS.get(w[j+2])<valor){valor+=NUMEROS.get(w[j+2]);j+=2;}
   out.add(valor);i=j;}
  // decimal com vírgula some no canônico; lê do cru
  if(raw!=null){
   java.util.regex.Matcher m=java.util.regex.Pattern
    .compile("([0-9]+),([0-9]+)").matcher(raw);
   while(m.find())out.add(Double.parseDouble(m.group(1)+"."+m.group(2)));}
  return out;}

 /** Entidade: sequência com maiúscula (SOPHIE, Olivia Rodrigo) ou
  * caixa alta, fora do começo de frase comum. */
 public static List<String>entidades(String raw){
  List<String>out=new ArrayList<String>();
  if(raw==null)return out;
  String[]partes=raw.trim().split("\\s+");
  String atual="";
  for(int i=0;i<partes.length;i++){
   String p=partes[i].replaceAll("^[^\\p{L}]+|[^\\p{L}]+$","");
   boolean caixaAlta=p.length()>=3&&p.equals(p.toUpperCase(Locale.US))
    &&!p.equals(p.toLowerCase(Locale.US));
   boolean nome=p.length()>=3&&(caixaAlta
    ||(i>0&&Character.isUpperCase(p.charAt(0))));
   if(nome){atual=atual.length()==0?p:atual+" "+p;}
   else{if(atual.length()>0&&!out.contains(atual))out.add(atual);atual="";}}
  if(atual.length()>0&&!out.contains(atual))out.add(atual);
  return out;}

 private static final Set<String>TEMPOS=new HashSet<String>(Arrays.asList(
  "hoje","ontem","amanha","agora","depois","antes","cedo","tarde","noite",
  "madrugada","semana","mes","ano","sempre","nunca","ja","ainda"));
 /** Negação com escopo: a palavra negada é a seguinte ao não/nunca/
  * nem/sem (pulando pronome curto: "não me machuquei" -> machuquei). */
 public static Resultado ler(String raw){
  String t=desalongarFrase(Normalizador.canonico(raw));
  Resultado r=new Resultado(raw!=null&&raw.contains("?"),
   raw!=null&&raw.contains("!"),temAlongamento(raw));
  r.entidades.addAll(entidades(raw));
  r.numeros.addAll(numeros(raw));
  String[]w=t.split(" ");
  Set<String>pula=new HashSet<String>(Arrays.asList(
   "me","te","se","lhe","muito","mais","bem","tao","nem"));
  for(int i=0;i<w.length;i++){
   if(TEMPOS.contains(w[i])&&!r.tempos.contains(w[i]))r.tempos.add(w[i]);
   if(w[i].equals("nao")||w[i].equals("nunca")||w[i].equals("jamais")
      ||w[i].equals("nem")){
    int j=i+1;
    while(j<w.length&&pula.contains(w[j]))j++;
    if(j<w.length&&w[j].length()>2&&!r.negadas.contains(w[j]))
     r.negadas.add(w[j]);}}
  return r;}
 private Leitura(){}}
