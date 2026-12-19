package com.pedroca.yoio.motor;
import java.text.Normalizer;import java.util.*;
/** Normalização pt-BR: acento, gíria, abreviação e repetição de letra. */
public final class Normalizador{
 private static final Map<String,String> GIRIA=new HashMap<String,String>();
 static{String[][]g={{"vc","voce"},{"pq","porque"},{"tbm","tambem"},{"hj","hoje"},{"msg","mensagem"},{"amg","amigo"},{"cmg","comigo"},{"glr","galera"},{"ss","sim"},{"nn","nao"},{"clr","claro"},{"aq","aqui"},{"pft","perfeito"},{"pls","por favor"},{"pprt","papo reto"},{"sla","sei la"},{"dnv","de novo"},{"qria","queria"},{"vms","vamos"},{"mds","meu deus"},{"affs","aff"},{"to","estou"},{"ta","esta"},{"pra","para"},{"pro","para o"},{"oq","o que"},{"oque","o que"},{"agr","agora"},{"dps","depois"},{"obg","obrigado"},{"vlw","valeu"},{"flw","falou"},{"tmj","tamo junto"},{"sdd","saudade"},{"pfv","por favor"},{"dms","demais"},{"mt","muito"},{"mto","muito"},{"td","tudo"},{"ngm","ninguem"},{"algm","alguem"},{"qnd","quando"},{"ond","onde"},{"msm","mesmo"},{"tb","tambem"},{"neh","ne"},{"tah","esta"},{"toh","estou"},{"vo","vou"},{"qro","quero"},{"intao","entao"},{"amnh","amanha"},{"hj","hoje"},{"cmg","comigo"},{"cntg","contigo"},{"tava","estava"},{"tavam","estavam"},{"tamo","estamos"},{"vcs","voces"},{"blz","beleza"},{"sdds","saudades"},{"bora","vamos"},{"partiu","vamos"},{"vlws","valeu"},{"obgd","obrigado"},{"pfvr","por favor"},{"dnd","de nada"},{"flws","falou"},{"slk","se liga"},{"pdc","pode crer"},{"fds","fim de semana"},{"qd","quando"},{"ctz","certeza"},{"vdd","verdade"},{"mentiraa","mentira"},{"serioo","serio"},{"gnt","gente"},{"ppl","pessoal"},{"bjs","beijos"},{"abs","abracos"},{"att","atenciosamente"},{"resp","responde"},{"perg","pergunta"},{"ex","exemplo"},{"etc","e tal"},{"obs","observacao"},{"info","informacao"},{"fotoo","foto"},{"videoo","video"}};
  for(String[]p:g)GIRIA.put(p[0],p[1]);}
 private static final java.util.regex.Pattern P_MARCA=java.util.regex.Pattern.compile("\\p{M}");
 private static final java.util.regex.Pattern P_FORA=java.util.regex.Pattern.compile("[^a-z0-9 ]");
 private static final java.util.regex.Pattern P_ESPACO=java.util.regex.Pattern.compile("\\s+");
 private static final java.util.regex.Pattern P_REPETE=java.util.regex.Pattern.compile("(.)\\1{2,}");
 // 12.4: acento que o modelo POS formal (UD Portuguese-GSD) espera.
 // So restaura acento de expansao que ja existe no GIRIA acima;
 // nao e uma segunda lista de abreviacoes.
 private static final Map<String,String> ACENTO_POS=new HashMap<String,String>();
 static{String[][]a={{"vc","voc\u00ea"},{"tb","tamb\u00e9m"},{"tbm","tamb\u00e9m"},
  {"nn","n\u00e3o"},{"ta","est\u00e1"},{"tah","est\u00e1"},{"to","estou"},
  {"neh","n\u00e9"},{"sla","sei l\u00e1"},{"amnh","amanh\u00e3"},
  {"intao","ent\u00e3o"},{"obg","obrigado"},{"ja","j\u00e1"}};
  for(String[]p:a)ACENTO_POS.put(p[0],p[1]);}
 /** 12.4 normalizacao pre-POS: expande abreviacao/giria do jeito do
  * Pedro (vc/pq/tb/agr/hj/tava...) reaproveitando o GIRIA, SO pra
  * analise gramatical (OpenNLP/Blocos). Nunca altera a entrada
  * original que vai pra memoria, historico, corpus ou FTS5.
  * Letra alongada colapsa (cansadooo->cansado); palavra comum e
  * nome proprio voltam intactos. */
 public static String expandirParaPos(String token){
  if(token==null||token.length()==0)return token==null?"":token;
  String chave=semAcento(token).toLowerCase(Locale.US);
  String exp=ACENTO_POS.get(chave);
  if(exp==null)exp=GIRIA.get(chave);
  if(exp==null){
   if(token.length()>2){
    String colapsado=P_REPETE.matcher(token).replaceAll("$1");
    if(!colapsado.equals(token))return colapsado;}
   return token;}
  if(Character.isUpperCase(token.charAt(0))&&exp.length()>0)
   exp=Character.toUpperCase(exp.charAt(0))+exp.substring(1);
  return exp;}
 /** True se o token muda na normalizacao pre-POS. */
 public static boolean mudaParaPos(String token){
  return token!=null&&!expandirParaPos(token).equals(token);}
 /** Frase inteira normalizada so pra analise; a original fica. */
 public static String fraseParaPos(String frase){
  if(frase==null)return "";
  StringBuilder out=new StringBuilder();
  for(String parte:frase.trim().split("\\s+")){
   if(parte.length()==0)continue;
   String nucleo=parte.replaceAll("^[\\\"'(]+|[\\\"').,!?;:]+$","");
   String antes=parte.substring(0,parte.indexOf(nucleo.length()==0?parte:nucleo));
   String depois=nucleo.length()==0?"":parte.substring(antes.length()+nucleo.length());
   if(out.length()>0)out.append(' ');
   out.append(antes).append(expandirParaPos(nucleo)).append(depois);}
  return out.toString();}
 public static String semAcento(String s){return P_MARCA.matcher(Normalizer.normalize(s==null?"":s,Normalizer.Form.NFD)).replaceAll("");}
 public static String canonico(String s){
  String t=P_ESPACO.matcher(P_FORA.matcher(semAcento(s).toLowerCase(Locale.US)).replaceAll(" ")).replaceAll(" ").trim();
  StringBuilder out=new StringBuilder();
  for(String w:t.split(" ")){if(w.length()==0)continue;
   if(w.length()>2)w=P_REPETE.matcher(w).replaceAll("$1"); // dormiiiii->dormi, disse fica
   if(GIRIA.containsKey(w))w=GIRIA.get(w);
   if(out.length()>0)out.append(' ');out.append(w);}
  return out.toString();}
 public static List<String> tokens(String s){List<String>o=new ArrayList<String>();
  for(String w:canonico(s).split(" "))if(w.length()>1)o.add(w);return o;}
 private Normalizador(){}}
