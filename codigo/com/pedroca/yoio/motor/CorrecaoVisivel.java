package com.pedroca.yoio.motor;
import java.util.*;
/**
 * 12.0: corretor VISIVEL. O corretor fuzzy (Trie/Levenshtein/
 * Jaro-Winkler, 11.5) ja arrumava a palavra por dentro; agora a
 * correcao aparece na conversa como chip tocavel "vc quis dizer
 * joga?" — sem travar: a resposta segue normal e tocar no chip
 * reenvia a frase corrigida.
 *
 * Guardas: nome proprio/entidade exata (SOPHIE, Olivia no meio da
 * frase, caixa alta) nunca e "corrigido"; comando (!...), URL,
 * e-mail e token com numero tambem nao. Sem correcao, sem chip.
 */
public final class CorrecaoVisivel{
 /** Uma correcao aplicada: digitada -> corrigida (canonicas). */
 public static final class Item{
  public final String digitada,corrigida;
  Item(String d,String c){digitada=d;corrigida=c;}}
 public static final class Resultado{
  public final List<Item>itens;
  /** Frase original com as palavras trocadas pelas corrigidas. */
  public final String fraseCorrigida;
  Resultado(List<Item>i,String f){itens=i;fraseCorrigida=f;}
  public boolean tem(){return !itens.isEmpty();}
  /** Texto do chip: "vc quis dizer joga?" */
  public String chip(){
   if(itens.isEmpty())return "";
   StringBuilder sb=new StringBuilder("vc quis dizer ");
   for(int i=0;i<itens.size();i++){
    if(i>0)sb.append(i==itens.size()-1?" e ":", ");
    sb.append(itens.get(i).corrigida);}
   return sb.append("?").toString();}}

 /**
  * Monta o resultado a partir das correcoes do classificador
  * ("jgoa->joga"), filtrando o que nao deve virar chip.
  */
 public static Resultado montar(String raw,List<String>corrigidas){
  List<Item>itens=new ArrayList<Item>();
  if(raw==null||corrigidas==null||corrigidas.isEmpty())
   return new Resultado(itens,raw==null?"":raw);
  String texto=raw.trim();
  // comando nao ganha chip (!corrige kawaiiznho e pedido explicito)
  if(texto.startsWith("!")||texto.startsWith("/"))
   return new Resultado(itens,raw);
  Map<String,String>troca=new LinkedHashMap<String,String>();
  for(String registro:corrigidas){
   int seta=registro==null?-1:registro.indexOf("->");
   if(seta<=0)continue;
   String digitada=registro.substring(0,seta).trim();
   String corrigida=registro.substring(seta+2).trim();
   if(digitada.length()<4||corrigida.length()==0
      ||digitada.equals(corrigida))continue;
   if(!podeMostrar(raw,digitada))continue;
   if(!troca.containsKey(digitada)){
    troca.put(digitada,corrigida);
    itens.add(new Item(digitada,corrigida));}}
  if(itens.isEmpty())return new Resultado(itens,raw);
  return new Resultado(itens,aplicarNaFrase(raw,troca));}

 /** A palavra digitada pode virar chip nesta frase? */
 static boolean podeMostrar(String raw,String digitadaCanonica){
  String[]partes=raw.trim().split("\\s+");
  for(int i=0;i<partes.length;i++){
   String bruto=partes[i];
   String limpo=bruto.replaceAll("^[^\\p{L}]+|[^\\p{L}]+$","");
   if(!Normalizador.canonico(limpo).equals(digitadaCanonica))continue;
   // URL/e-mail/numero: token com @, ponto interno ou digito nao corrige
   if(bruto.indexOf('@')>=0||bruto.matches(".*[0-9].*"))return false;
   if(bruto.indexOf('.')>0&&bruto.indexOf('.')<bruto.length()-1)return false;
   // nome proprio: caixa alta (SOPHIE) ou maiuscula no meio da frase
   boolean caixaAlta=limpo.length()>=3
    &&limpo.equals(limpo.toUpperCase(Locale.US))
    &&!limpo.equals(limpo.toLowerCase(Locale.US));
   if(caixaAlta)return false;
   if(i>0&&limpo.length()>0&&Character.isUpperCase(limpo.charAt(0)))
    return false;
   return true;}
  return false;}

 /** Troca na frase original so os tokens corrigidos, mantendo o resto. */
 static String aplicarNaFrase(String raw,Map<String,String>troca){
  String[]partes=raw.trim().split("\\s+");
  StringBuilder sb=new StringBuilder();
  for(int i=0;i<partes.length;i++){
   String bruto=partes[i];
   String limpo=bruto.replaceAll("^[^\\p{L}]+|[^\\p{L}]+$","");
   String canonica=Normalizador.canonico(limpo);
   String nova=troca.get(canonica);
   if(sb.length()>0)sb.append(' ');
   if(nova==null){sb.append(bruto);continue;}
   // mantem pontuacao das bordas e maiuscula inicial se tinha
   int ini=bruto.indexOf(limpo.charAt(0));
   String prefixo=ini>0?bruto.substring(0,ini):"";
   String sufixo=bruto.substring(ini+limpo.length());
   String palavra=nova;
   if(limpo.length()>0&&Character.isUpperCase(limpo.charAt(0)))
    palavra=Character.toUpperCase(palavra.charAt(0))+palavra.substring(1);
   sb.append(prefixo).append(palavra).append(sufixo);}
  return sb.toString();}
 private CorrecaoVisivel(){}}
