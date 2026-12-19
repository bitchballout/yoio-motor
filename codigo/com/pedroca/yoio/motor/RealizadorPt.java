package com.pedroca.yoio.motor;
import java.util.*;
/**
 * YIO-3 etapa 3 (Escrita): realizador de superficie em portugues,
 * proprio e inspirado no SimpleNLG (que e ingles — nao fingimos
 * usar ele). Preenche o esqueleto da PCFG conjugando o verbo no
 * presente (eu/ele/nos), escolhendo preposicao/artigo e cuidando
 * do genero do substantivo-tema.
 */
public final class RealizadorPt{
 // irregulares frequentes: infinitivo -> {eu, ele, nos}
 private static final Map<String,String[]>IRREGULARES=
  new HashMap<String,String[]>();
 static{String[][]v={
  {"querer","quero","quer","queremos"},
  {"dormir","durmo","dorme","dormimos"},
  {"ler","leio","le","lemos"},
  {"ser","sou","e","somos"},
  {"estar","estou","esta","estamos"},
  {"ter","tenho","tem","temos"},
  {"ir","vou","vai","vamos"},
  {"fazer","faco","faz","fazemos"},
  {"saber","sei","sabe","sabemos"},
  {"conseguir","consigo","consegue","conseguimos"},
  {"pedir","peco","pede","pedimos"},
  {"ouvir","ouco","ouve","ouvimos"},
  {"vir","venho","vem","vimos"},{"ver","vejo","ve","vemos"},
  {"dar","dou","da","damos"},{"dizer","digo","diz","dizemos"},
  {"sair","saio","sai","saimos"},{"cair","caio","cai","caimos"},
  {"trazer","trago","traz","trazemos"},{"por","ponho","poe","pomos"},
  {"conhecer","conheco","conhece","conhecemos"},
  {"seguir","sigo","segue","seguimos"},
  {"sentir","sinto","sente","sentimos"},
  {"rir","rio","ri","rimos"},{"ler","leio","le","lemos"}};
  for(String[]x:v)IRREGULARES.put(x[0],
   new String[]{x[1],x[2],x[3]});}
 /** Conjuga no presente: pessoa 0=eu, 1=ele/ela, 2=nos. */
 public static String conjugar(String infinitivo,int pessoa){
  if(infinitivo==null)return "";
  String v=Normalizador.canonico(infinitivo);
  String[]irr=IRREGULARES.get(v);
  if(irr!=null)return irr[Math.max(0,Math.min(2,pessoa))];
  if(v.endsWith("ar")){
   String r=v.substring(0,v.length()-2);
   return pessoa==0?r+"o":pessoa==1?r+"a":r+"amos";}
  if(v.endsWith("er")){
   String r=v.substring(0,v.length()-2);
   return pessoa==0?r+"o":pessoa==1?r+"e":r+"emos";}
  if(v.endsWith("ir")){
   String r=v.substring(0,v.length()-2);
   return pessoa==0?r+"o":pessoa==1?r+"e":r+"imos";}
  return v;}
 public static boolean ehInfinitivo(String w){
  return w!=null&&(w.endsWith("ar")||w.endsWith("er")||w.endsWith("ir"))
   &&w.length()>3;}
 /** Artigo definido pelo genero inferido do Tabu de Blocos. */
 public static String artigo(String substantivo){
  String g=Blocos.generoDe(
   Normalizador.canonico(substantivo).split(" ")[0],Blocos.Classe.OBJETO);
  return "F".equals(g)?"a":"o";}
 /**
  * Realiza um esqueleto da PCFG com tema + relacao (verbo no
  * infinitivo). Devolve a frase pronta, minuscula, sem ponto.
  */
 public static String realizar(GramaticaPCFG.Estrutura e,
   String tema,String relacao){
  String t=Normalizador.canonico(tema);
  String rel=relacao==null?"":Normalizador.canonico(relacao);
  String chave=String.join(" ",e.slots);
  if(chave.equals("PRON VERB NOUN PREP VERB_INF"))
   return "eu "+conjugar("precisar",0)+" de "+t+" pra "+rel;
  if(chave.equals("NOUN PRON_OBJ VERB PREP VERB_INF"))
   return t+" me "+conjugar("ajudar",1)+" a "+rel;
  if(chave.equals("PREP VERB_INF NOUN VERB"))
   return "pra "+rel+", "+t+" "+conjugar("resolver",1);
  if(chave.equals("PRON VERB NOUN CONJ VERB VERB_INF"))
   return "eu "+conjugar("querer",0)+" "+t+" porque "
    +conjugar("precisar",0)+" "+rel;
  if(chave.equals("SEM NOUN PRON NEG VERB_REL"))
   return "sem "+t+" eu nao "+conjugar(rel,0)+" direito";
  if(chave.equals("PRON VERB NOUN ADV"))
   return "eu "+conjugar("querer",0)+" "+t+" agora";
  return "eu "+conjugar("precisar",0)+" de "+t+" pra "+rel;}
 /** 13.2: realiza esqueleto de opiniao com tema+avaliacao+
  * relacao (infinitivo ou null). Genero do tema flexiona
  * bom/boa, chato/chata. Minuscula, sem ponto. */
 public static String realizarOpiniao(GramaticaPCFG.Estrutura e,
   String tema,String avaliacao,String relacao){
  String t=Normalizador.canonico(tema);
  String rel=relacao==null?"":Normalizador.canonico(relacao);
  boolean fem="F".equals(Blocos.generoDe(t.split(" ")[0],
   Blocos.Classe.OBJETO));
  String adj=avaliacao;
  if("bom".equals(adj)&&fem)adj="boa";
  if("ruim".equals(adj))adj="ruim";
  if("chato".equals(adj)&&fem)adj="chata";
  String chave=String.join(" ",e.slots);
  boolean temRel=ehInfinitivo(rel);
  if(chave.startsWith("PRON VERB_OPINIAO")&&chave.contains("CONJ"))
   return "acho "+t+" "+adj+(temRel
     ?" porque me ajuda a "+rel:" porque combina comigo");
  if(chave.startsWith("NOUN VERB_SER"))
   return t+" e "+adj+(temRel
     ?" porque ajuda a "+rel:" e combina com conversa boa");
  if(chave.startsWith("NOUN PRON_OBJ"))
   return temRel?t+" me ajuda a "+rel+" e isso e "+adj
     :"acho "+t+" "+adj+" no meu jeito";
  return "acho "+t+" "+adj+" no meu jeito";}

 // ---------- 13.16 realizador reforçado ----------
 /** Genero com excecoes comuns que a terminacao engana. */
 public static String genero(String substantivo){
  String w=Normalizador.canonico(substantivo).split(" ")[0];
  String[]fem={"noite","tarde","manha","cidade","saudade","verdade",
   "vontade","idade","chuva","musica","escola","casa","rua","praia",
   "aula","prova","historia","conversa","familia","amizade","fome",
   "sede","febre","dor","cor","flor","mao","mae","avo","irma",
   "amiga","cachorra","gata","bola","quadra","janela","porta",
   "mesa","cadeira","cama","cozinha","sala","semana","segunda"};
  String[]masc={"dia","mapa","problema","tema","cinema","clima",
   "cafe","pe","cha","sofa","onibus","lapis","pais","mes",
   "cachorro","gato","amigo","irmao","avo","pai","filme","livro",
   "jogo","quarto","bairro","parque","mercado","album","ritmo"};
  for(String f:fem)if(f.equals(w))return "F";
  for(String m:masc)if(m.equals(w))return "M";
  String g=Blocos.generoDe(w,Blocos.Classe.OBJETO);
  return "N".equals(g)?"M":g;}
 /** Artigo definido certo: a noite, o dia, a mao, o cafe. */
 public static String artigoCerto(String substantivo){
  return "F".equals(genero(substantivo))?"a":"o";}
 public static String artigoIndefinido(String substantivo){
  return "F".equals(genero(substantivo))?"uma":"um";}
 /** Contracao preposicao+artigo: de+o=do, em+a=na, a+o=ao... */
 public static String contrair(String prep,String substantivo){
  String art=artigoCerto(substantivo);
  if(prep.equals("de"))return art.equals("a")?"da":"do";
  if(prep.equals("em"))return art.equals("a")?"na":"no";
  if(prep.equals("a"))return art.equals("a")?"a":"ao";
  if(prep.equals("por"))return art.equals("a")?"pela":"pelo";
  return prep+" "+art;}
 /** Qualidade concordando em genero/numero com o substantivo. */
 public static String concordarAdj(String adj,String substantivo){
  if(adj==null)return "";
  String a=Normalizador.canonico(adj);
  boolean fem="F".equals(genero(substantivo));
  boolean plural=substantivo.trim().endsWith("s")
   &&substantivo.trim().length()>3;
  if(a.equals("bom"))a=fem?"boa":"bom";
  else if(a.equals("mau"))a=fem?"ma":"mau";
  else if(a.endsWith("o"))a=fem?a.substring(0,a.length()-1)+"a":a;
  else if(a.endsWith("a")&&!fem
    &&(a.endsWith("osa")||a.endsWith("iva")||a.endsWith("ica")
      ||a.endsWith("ada")||a.endsWith("ida")||a.endsWith("inha")))
   a=a.substring(0,a.length()-1)+"o";
  if(plural&&!a.endsWith("s"))
   a=a.endsWith("m")?a.substring(0,a.length()-1)+"ns":a+"s";
  return a;}
 /** Plural regular de substantivo comum. */
 public static String plural(String substantivo){
  String w=Normalizador.canonico(substantivo).split(" ")[0];
  if(w.endsWith("s"))return w;
  if(w.equals("cao"))return "caes";
  if(w.equals("pao"))return "paes";
  if(w.equals("mao"))return "maos";
  if(w.endsWith("ao"))return w.substring(0,w.length()-2)+"oes";
  if(w.endsWith("m"))return w.substring(0,w.length()-1)+"ns";
  if(w.endsWith("l"))return w.substring(0,w.length()-1)+"is";
  if(w.endsWith("r")||w.endsWith("z"))return w+"es";
  return w+"s";}
 /** Preenche estrutura APRENDIDA (classes) com tema/ancora/
  * relacao: substantivo vira tema, segundo substantivo vira
  * ancora, verbo conjuga na pessoa do pronome, qualidade
  * concorda, ligacao vira preposicao com contracao quando da. */
 public static String realizarAprendida(GramaticaPCFG.Estrutura e,
   String tema,String ancora,String relacao){
  String t=Normalizador.canonico(tema);
  String anc=ancora==null?"conversa":Normalizador.canonico(ancora);
  String rel=ehInfinitivo(relacao)?Normalizador.canonico(relacao):"lembrar";
  String[]adjs={"boa","leve","calma","nova","simples","certa"};
  String[]advs={"hoje","sempre","depois","cedo","bem","tambem"};
  String[]verbos={"ajudar","guardar","lembrar","combinar","contar",
   "mostrar","aprender","cuidar"};
  List<String>out=new ArrayList<String>();
  int nouns=0,verbs=0,pessoa=1;
  for(String slot:e.slots){
   if(slot.equals("PRON")){out.add("eu");pessoa=0;}
   else if(slot.equals("NOUN")){
    nouns++;
    out.add(nouns==1?t:anc);}
   else if(slot.equals("VERB")){
    verbs++;
    String v=verbs==1?rel:verbos[Math.abs((t+verbs).hashCode())%verbos.length];
    out.add(conjugar(v,pessoa));}
   else if(slot.equals("VERB_INF"))out.add(rel);
   else if(slot.equals("ADJ")){
    String base=nouns>=2?anc:t;
    out.add(concordarAdj(adjs[Math.abs((t+out.size()).hashCode())%adjs.length],base));}
   else if(slot.equals("PREP")){
    // contracao com o substantivo que vem depois, se houver
    out.add(nouns==0?"de":"com");}
   else if(slot.equals("CONJ"))out.add(out.size()>2?"porque":"e");
   else if(slot.equals("ADV"))
    out.add(advs[Math.abs((t+out.size()).hashCode())%advs.length]);
   else out.add(t);}
  // limpa ligacao solta no fim e duplicata seguida
  while(!out.isEmpty()){
   String u=out.get(out.size()-1);
   if(u.equals("de")||u.equals("com")||u.equals("e")
     ||u.equals("porque"))out.remove(out.size()-1);
   else break;}
  List<String>limpa=new ArrayList<String>();
  for(String w:out)if(limpa.isEmpty()
    ||!limpa.get(limpa.size()-1).equals(w))limpa.add(w);
  return String.join(" ",limpa);}
 private RealizadorPt(){}}
