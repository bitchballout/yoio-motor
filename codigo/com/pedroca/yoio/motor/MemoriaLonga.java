package com.pedroca.yoio.motor;
import java.util.*;
/**
 * Memória longa: muito mais espaço pra frases, gostos, fatos e pessoas.
 * 10.5: gostos e nao-gostos sao listas de verdade (um nao apaga o
 * outro), fato extraido vem limpo (sem o resto da frase grudado),
 * idade/favorito entram, correcao ("na verdade...") atualiza, da pra
 * esquecer um fato e tudo serializa pra persistir entre aberturas.
 */
public final class MemoriaLonga{
 public static final int MAX_FRASES=5000;
 public static final int MAX_GOSTOS=1000;
 public static final int MAX_FATOS=2000;
 private final List<String> frases=new ArrayList<String>();
 private final List<String> gostos=new ArrayList<String>();
 private final List<String> naoGostos=new ArrayList<String>();
 private final Map<String,String> fatos=new LinkedHashMap<String,String>();
 public void lembrarFrase(String f){
  if(f==null||f.trim().length()<3) return;
  String t=f.trim(); if(frases.contains(t)) return;
  frases.add(t); while(frases.size()>MAX_FRASES) frases.remove(0);
 }
 public void lembrarGosto(String g){
  if(g==null||g.trim().length()==0) return;
  String t=g.trim();
  removerCanonico(naoGostos,t);
  if(contemCanonico(gostos,t)) return;
  gostos.add(t); while(gostos.size()>MAX_GOSTOS) gostos.remove(0);
 }
 public void lembrarNaoGosto(String g){
  if(g==null||g.trim().length()==0) return;
  String t=g.trim();
  removerCanonico(gostos,t);
  if(contemCanonico(naoGostos,t)) return;
  naoGostos.add(t); while(naoGostos.size()>MAX_GOSTOS) naoGostos.remove(0);
 }
 public void lembrarFato(String chave,String valor){
  if(chave==null||valor==null) return;
  String k=chave.trim().toLowerCase(Locale.US);
  fatos.put(k,valor.trim());
  if(k.equals("gosta"))lembrarGosto(valor);
  if(k.equals("nao_gosta"))lembrarNaoGosto(valor);
  while(fatos.size()>MAX_FATOS){
   String primeira=fatos.keySet().iterator().next(); fatos.remove(primeira);
  }
 }
 /** Esquece um fato pela chave ("nome") ou um gosto pelo valor. */
 public boolean esquecer(String chaveOuValor){
  if(chaveOuValor==null)return false;
  String k=Normalizador.canonico(chaveOuValor).replace(' ','_');
  boolean tirou=fatos.remove(k)!=null;
  if(k.equals("gostos")||k.equals("gosta")){tirou=tirou||!gostos.isEmpty();gostos.clear();}
  if(k.equals("nao_gostos")||k.equals("nao_gosta")){tirou=tirou||!naoGostos.isEmpty();naoGostos.clear();}
  tirou=removerCanonico(gostos,chaveOuValor)||tirou;
  tirou=removerCanonico(naoGostos,chaveOuValor)||tirou;
  return tirou;}
 public void limpar(){frases.clear();gostos.clear();naoGostos.clear();fatos.clear();}
 /** 12.4 tela "o que eu lembro de tu": apagar item a item de verdade. */
 public boolean esquecerFato(String chave){
  return chave!=null&&fatos.remove(chave.trim().toLowerCase(Locale.US))!=null;}
 public boolean esquecerGosto(String valor,boolean naoGosto){
  boolean tirou=removerCanonico(naoGosto?naoGostos:gostos,valor);
  // fato espelho (gosta/nao_gosta) sai junto se era esse valor
  String k=naoGosto?"nao_gosta":"gosta";
  if(valor!=null&&Normalizador.canonico(valor)
      .equals(Normalizador.canonico(String.valueOf(fatos.get(k)))))
   tirou=fatos.remove(k)!=null||tirou;
  return tirou;}
 public boolean esquecerFrase(String frase){
  if(frase==null)return false;
  String c=Normalizador.canonico(frase);
  Iterator<String> it=frases.iterator();
  while(it.hasNext())if(Normalizador.canonico(it.next()).equals(c)){
   it.remove();return true;}
  return false;}

 private static boolean contemCanonico(List<String> lista,String valor){
  String c=Normalizador.canonico(valor);
  for(String x:lista)if(Normalizador.canonico(x).equals(c))return true;
  return false;}
 private static boolean removerCanonico(List<String> lista,String valor){
  String c=Normalizador.canonico(valor);
  Iterator<String> it=lista.iterator();
  while(it.hasNext())if(Normalizador.canonico(it.next()).equals(c)){it.remove();return true;}
  return false;}

 /** Valor limpo: corta o resto da frase e limita as palavras. */
 private static String limparValor(String valor,int maxPalavras){
  String v=valor.trim();
  for(String corte:new String[]{" porque "," mas "," e tambem "," e de "," e do ",
       " e da "," e gosto"," e nao "," e eu "," que eu "," pra "," para "}){
   int i=v.indexOf(corte);
   if(i>0)v=v.substring(0,i);}
  String[] palavras=v.split(" ");
  if(palavras.length>maxPalavras){
   StringBuilder sb=new StringBuilder();
   for(int i=0;i<maxPalavras;i++){if(sb.length()>0)sb.append(' ');sb.append(palavras[i]);}
   v=sb.toString();}
  return v.trim();}

 /**
  * Extrai fato pessoal da conversa por regra ("meu nome e X",
  * "gosto de Y", "moro em Z", "nao gosto de W", "tenho N anos",
  * "minha comida favorita e F") e guarda pra lembrar depois, sem a
  * pessoa precisar ensinar com comando. Negacao vem antes do gosto
  * pra "nao gosto" nao virar gosto; correcao atualiza o fato.
  */
 public boolean extrairFato(String frase){
  if(frase==null)return false;
  String t=Normalizador.canonico(frase);
  if(t.matches("^(o que|qual|quais|quem|quando|onde|como|porque|por que|quantos|quantas)\\b.*"))
   return false; // pergunta sobre fato nao e fato novo
  if(t.startsWith("na verdade "))t=t.substring(10).trim();
  if(t.startsWith("corrigindo "))t=t.substring(11).trim();
  boolean achou=false;
  java.util.regex.Matcher mi=java.util.regex.Pattern
   .compile("\\btenho (\\d{1,3}) anos\\b").matcher(t);
  if(mi.find()){lembrarFato("idade",mi.group(1));achou=true;}
  java.util.regex.Matcher mf=java.util.regex.Pattern
   .compile("\\b(?:meu|minha) ([a-z ]{2,24}?) favorit[oa] e (.+)$").matcher(t);
  if(mf.find()){
   String valor=limparValor(mf.group(2),6);
   if(valor.length()>=2){
    lembrarFato("favorito_"+mf.group(1).trim().replace(' ','_'),valor);
    lembrarFato("favorito",valor);achou=true;}}
  // todos os fatos da frase, nao so o primeiro
  // ("meu nome e Pedro e gosto de hyperpop" guarda os dois)
  String[][] regras={
   {"nao gosto de ","nao_gosta"},{"odeio ","nao_gosta"},{"detesto ","nao_gosta"},
   {"meu nome e ","nome"},{"me chamo ","nome"},{"pode me chamar de ","nome"},
   {"moro em ","cidade"},{"sou de ","cidade"},
   {"meu aniversario e ","aniversario"},{"faco aniversario em ","aniversario"},
   {"gosto de ","gosta"},{"amo ","gosta"},{"adoro ","gosta"},{"curto ","gosta"}};
  for(String[] r:regras){
   int i=t.indexOf(r[0]);
   if(i<0)continue;
   String antes=t.substring(0,i);
   // "gosto de" dentro de "nao gosto de" ja virou nao-gosto
   if(r[0].equals("gosto de ")&&antes.endsWith("nao "))continue;
   // "amo" dentro de "chamo" e verbo solto nao sao gosto:
   // amo/adoro/curto/odeio/detesto so no comeco ou depois de "eu"
   if((r[0].equals("amo ")||r[0].equals("adoro ")||r[0].equals("curto ")
       ||r[0].equals("odeio ")||r[0].equals("detesto "))
      &&i>0&&!antes.endsWith("eu ")&&!antes.endsWith(" e "))continue;
   int max=r[1].equals("nome")?3:(r[1].equals("cidade")?4:6);
   String valor=limparValor(t.substring(i+r[0].length()),max);
   if(valor.length()>=2){lembrarFato(r[1],valor);achou=true;}}
  return achou;}

 /** Pergunta sobre a propria pessoa responde da memoria, ou null. */
 public String responderFato(String pergunta){
  String t=Normalizador.canonico(pergunta);
  if(t.contains("o que voce lembra de mim")||t.contains("o que sabe sobre mim")
     ||t.contains("o que voce sabe de mim"))return resumoPessoa();
  if(t.contains("meu nome")||t.contains("como me chamo")){
   String v=fato("nome");return v==null?null:"seu nome e "+v+".";}
  if(t.contains("quantos anos eu tenho")||t.contains("minha idade")){
   String v=fato("idade");return v==null?null:"voce tem "+v+" anos.";}
  if(t.contains("onde moro")||t.contains("minha cidade")){
   String v=fato("cidade");return v==null?null:"voce mora em "+v+".";}
  if(t.contains("nao gosto")||t.contains("do que eu nao gosto")){
   if(naoGostos.isEmpty())return null;
   return "voce nao gosta de "+String.join(", ",naoGostos)+".";}
  if(t.contains("o que eu gosto")||t.contains("do que eu gosto")||t.contains("meus gostos")){
   if(gostos.isEmpty())return null;
   return "voce gosta de "+String.join(", ",gostos)+".";}
  if(t.contains("favorit")){
   String v=fato("favorito");
   return v==null?null:"seu favorito que eu guardei e "+v+".";}
  if(t.contains("meu aniversario")){
   String v=fato("aniversario");return v==null?null:"seu aniversario e "+v+".";}
  return null;}

 /** Tudo que guarda da pessoa, em texto curto; null se nao sabe nada. */
 public String resumoPessoa(){
  List<String> partes=new ArrayList<String>();
  if(fato("nome")!=null)partes.add("seu nome e "+fato("nome"));
  if(fato("idade")!=null)partes.add("voce tem "+fato("idade")+" anos");
  if(fato("cidade")!=null)partes.add("voce mora em "+fato("cidade"));
  if(fato("aniversario")!=null)partes.add("seu aniversario e "+fato("aniversario"));
  if(!gostos.isEmpty())partes.add("voce gosta de "+String.join(", ",gostos));
  if(!naoGostos.isEmpty())partes.add("voce nao gosta de "+String.join(", ",naoGostos));
  if(fato("favorito")!=null)partes.add("seu favorito e "+fato("favorito"));
  if(partes.isEmpty())return null;
  return "o que eu lembro de voce: "+String.join("; ",partes)+".";}

 public String fato(String chave){ return chave==null?null:fatos.get(chave.trim().toLowerCase(Locale.US)); }
 public int total(){ return frases.size()+gostos.size()+naoGostos.size()+fatos.size(); }
 public String resumo(){
  return "Memória longa: "+frases.size()+" frases, "+gostos.size()
   +" gostos, "+naoGostos.size()+" nao-gostos, "+fatos.size()+" fatos guardados.";
 }
 public List<String> frases(){ return frases; }
 public List<String> gostos(){ return gostos; }
 public List<String> naoGostos(){ return naoGostos; }
 public Map<String,String> fatos(){ return fatos; }

 /** Fatos/gostos viram texto pra persistir (frases ja vao no outro). */
 public String serializar(){
  StringBuilder sb=new StringBuilder();
  for(Map.Entry<String,String> e:fatos.entrySet())
   sb.append("L\tfato\t").append(limpar(e.getKey())).append("\t")
     .append(limpar(e.getValue())).append("\n");
  for(String g:gostos)sb.append("L\tgosto\t").append(limpar(g)).append("\n");
  for(String g:naoGostos)sb.append("L\tnao_gosto\t").append(limpar(g)).append("\n");
  return sb.toString();}
 public void desserializar(String dados){
  if(dados==null)return;
  for(String linha:dados.split("\n")){
   String[] p=linha.split("\t",4);
   if(p.length<3||!p[0].equals("L"))continue;
   if(p[1].equals("fato")&&p.length>=4)fatos.put(p[2],p[3]);
   else if(p[1].equals("gosto"))lembrarGosto(p[2]);
   else if(p[1].equals("nao_gosto"))lembrarNaoGosto(p[2]);}}
 private static String limpar(String s){
  return s.replace("\t"," ").replace("\n"," ");}
}
