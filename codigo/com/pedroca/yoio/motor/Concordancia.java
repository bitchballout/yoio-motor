package com.pedroca.yoio.motor;
import java.util.*;
/**
 * 11.7: palavra de concordar — "concordo" e "tá".
 *
 * O criador ensinou: concordar é dizer que a outra pessoa está
 * certa / que topa. "concordo", "eu concordo contigo",
 * "concordo demais" e o "tá" curto ("tá", "tá bom", "tá certo",
 * "tá combinado") são concordância e respondem local, sem
 * pesquisar. O yoio também usa a palavra de volta, variando a
 * montagem em vez de repetir uma frase pronta só.
 *
 * Cuidados de regra (sem IA):
 *  - "não concordo" / "discordo" é o contrário: nunca vira sim.
 *  - "tá chovendo" / "tá cansado" é o tá de "está", não acordo:
 *    só o tá sozinho ou com bom/certo/combinado/fechado conta.
 *  - "você concorda?" é pergunta pra ele: ele responde usando a
 *    palavra ("concordo. tá certo isso aí.").
 *  - "significado de concordo" é dicionário, não concordância.
 *  - letra alongada vale: "taaa", "concordooo", "tá bommm".
 *
 * O Normalizador transforma "ta" em "esta" (gíria de está), então
 * aqui a leitura é do texto cru sem acento, antes dessa troca —
 * senão o "tá" de concordar sumia no caminho.
 */
public final class Concordancia{
 public enum Tipo{CONCORDO,TA,PERGUNTA,DISCORDO,NEUTRO}
 private static int giro=0;

 /** Texto cru sem acento/pontuação, alongamento cortado, "ta" intacto. */
 static String limpar(String raw){
  if(raw==null)return "";
  String t=Normalizador.semAcento(raw).toLowerCase(Locale.US)
   .replaceAll("[^a-z0-9 ]"," ").replaceAll("\\s+"," ").trim();
  return Leitura.desalongarFrase(t);}

 private static boolean contem(String t,String palavra){
  return (" "+t+" ").contains(" "+palavra+" ");}

 public static Tipo classificar(String raw){
  String t=limpar(raw);
  if(t.length()==0)return Tipo.NEUTRO;
  // dicionário não é concordância: "significado de concordo"
  if(t.startsWith("significado de ")||t.startsWith("o que significa ")
   ||t.startsWith("o que e ")||t.startsWith("conhece a palavra ")
   ||t.contains("significa concordo")||t.contains("significa ta"))
   return Tipo.NEUTRO;
  boolean pergunta=raw!=null&&raw.contains("?");
  // contrário primeiro: negação nunca vira sim
  if(contem(t,"discordo")||contem(t,"discordamos")
   ||t.matches(".*\\b(nao|nunca|nem|jamais) (eu )?(concordo|concordamos|concorda)\\b.*")
   ||t.equals("nao ta bom")||t.equals("nao ta certo"))
   return Tipo.DISCORDO;
  // pergunta pra ele concordar (curta; longa é opinião e monta)
  int tokens=t.split(" ").length;
  if(pergunta&&tokens<=6&&(t.equals("concorda")||t.equals("ta")
   ||t.equals("ta bom")||t.matches(".*\\b(voce|vc|tu) concorda\\b.*")
   ||t.matches(".*\\bconcorda comigo\\b.*")))
   return Tipo.PERGUNTA;
  if(pergunta)return Tipo.NEUTRO;
  // concordo / concordamos / tô concordando, com ou sem reforço
  if(contem(t,"concordo")||contem(t,"concordamos")
   ||t.matches("^(eu )?(to|estou|tava|estava) concordando\\b.*")
   ||t.equals("concordando"))
   return Tipo.CONCORDO;
  // tá de concordar: sozinho ou com bom/certo/combinado/fechado.
  // "ta chovendo"/"ta cansado"/"ta bom esse filme" não entram.
  if(t.matches("ta|tah|ta bom|ta certo|ta bem|ta otimo|ta perfeito"
    +"|ta combinado|ta fechado|ta entao|entao ta|ta bom entao"
    +"|entao ta bom|beleza ta|ta beleza|ok ta|ta ok|fechou ta|ta fechou"))
   return Tipo.TA;
  if(t.matches("^ta (bom|certo|combinado|fechado) "
    +"(entao|amanha|hoje|depois|eu|a gente|vai|vou|pode|beleza|fechou|combinado|isso)\\b.*")
   &&tokens<=8)
   return Tipo.TA;
  return Tipo.NEUTRO;}

 public static boolean ehConcordancia(String raw){
  Tipo tipo=classificar(raw);
  return tipo==Tipo.CONCORDO||tipo==Tipo.TA;}

 private static boolean forte(String t){
  return contem(t,"super")||contem(t,"demais")||contem(t,"muito")
   ||contem(t,"totalmente")||contem(t,"plenamente")||contem(t,"100");}

 /** Resposta local variada, ou null quando não é concordância. */
 public static String responder(String raw){
  Tipo tipo=classificar(raw);
  if(tipo==Tipo.NEUTRO)return null;
  String t=limpar(raw);
  int i=Math.abs(giro++ + t.hashCode());
  if(tipo==Tipo.DISCORDO){
   String[]r={"beleza, tu não concorda então. me conta por quê?",
    "beleza, discorda aí. o que pegou?",
    "beleza, sem concordar então. o que pegou?",
    "beleza, discorda de mim então. me explica teu lado?"};
   return r[i%r.length];}
  if(tipo==Tipo.PERGUNTA){
   String[]r={"concordo. tá certo isso aí.",
    "tá, concordo contigo nisso.",
    "concordo sim, fechou.",
    "tá bom, concordo. pode deixar."};
   return r[i%r.length];}
  if(tipo==Tipo.CONCORDO){
   // "concordo que hyperpop é bom": devolve o assunto junto
   int q=t.indexOf("concordo que ");
   if(q>=0){
    String assunto=t.substring(q+13).trim();
    String[]palavras=assunto.split(" ");
    if(palavras.length>6)
     assunto=String.join(" ",Arrays.copyOf(palavras,6));
    if(assunto.length()>0){
     String[]r={"concordo: "+assunto+". tá certo isso aí.",
      "tá, concordo que "+assunto+". fechou.",
      "isso, concordo nisso — "+assunto+"."};
     return r[i%r.length];}}
   if(forte(t)){
    String[]r={"concordo demais também, tá fechado.",
     "super concordo contigo. tá.",
     "tá, concordo muito nisso. fechou demais.",
     "concordo totalmente, tá certo."};
    return r[i%r.length];}
   String[]r={"tá, concordo contigo.",
    "fechou, concordo nisso.",
    "isso, tá certo. concordo também.",
    "aham, concordo. tá bom assim.",
    "concordo, tá combinado então."};
   return r[i%r.length];}
  // Tipo.TA: ele devolve concordando, usando a palavra ensinada
  String[]r={"tá bom então, fechou.",
   "concordo, tá combinado.",
   "tá certo, pode deixar.",
   "fechou, tá bom assim.",
   "tá, concordo contigo."};
  return r[i%r.length];}
 private Concordancia(){}}
