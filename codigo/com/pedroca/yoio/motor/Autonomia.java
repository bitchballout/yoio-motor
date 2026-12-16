package com.pedroca.yoio.motor;
/**
 * 10.7: falar sozinho sem spam.
 *
 * Depois que o yoio responde, se a conversa ficar em silêncio por
 * SILENCIO_MS, ele pode mandar UMA continuação montada pelo Markov
 * (assunto da conversa/memória). Regras anti-spam:
 *  - no máximo 1 mensagem autônoma por período de silêncio;
 *  - pelo menos COOLDOWN_MS entre duas mensagens autônomas;
 *  - se a pessoa mandar outra mensagem antes, cancela;
 *  - não fala sozinho depois de comando (!senha, !chance...),
 *    dor/emergência, despedida ou agradecimento curto;
 *  - desligável nas Configurações (autonomia).
 * Sem IA: só relógio + regra + Markov.
 */
public final class Autonomia{
 public static final long SILENCIO_MS=40000L;        // 40s de silêncio
 public static final long COOLDOWN_MS=10L*60*1000;   // 10 min entre autônomas
 public static final int MAX_CARACTERES=240;
 // Monólogo (!sozinho): gera contínuo, pesquisando tema de tempos
 // em tempos, aprendendo e montando com Markov. Teto por sessão
 // pra não virar spam infinito se esquecer ligado.
 public static final long MONOLOGO_INTERVALO_MS=12000L;
 public static final int MONOLOGO_MAX_SESSAO=200;
 public static final int MONOLOGO_PESQUISA_A_CADA=3;

 /** !sozinho liga/desliga: null = não é comando; senão, novo estado. */
 public static Boolean interpretarSozinho(String canonico,boolean atual){
  String t=canonico==null?"":canonico.trim();
  if(t.equals("!sozinho")||t.equals("fala sozinho")||t.equals("monologo"))
   return Boolean.valueOf(!atual);
  if(t.matches("(!sozinho|monologo) (liga|ligar|on|ativa|ativar|comeca|comecar|inicia|iniciar)")
     ||t.equals("liga o monologo")||t.equals("comeca a falar sozinho"))
   return Boolean.TRUE;
  if(t.matches("(!sozinho|monologo) (desliga|desligar|off|para|parar|encerra|encerrar)")
     ||t.equals("desliga o monologo")||t.equals("para de falar sozinho")
     ||t.equals("para o monologo"))
   return Boolean.FALSE;
  return null;}
 public static boolean ehStatusSozinho(String canonico){
  String t=canonico==null?"":canonico.trim();
  return t.equals("!sozinho status")||t.equals("monologo status");}
 /** Neste ciclo do monólogo ele pesquisa tema antes de gerar? */
 public static boolean cicloDePesquisa(int ciclo){
  return ciclo%MONOLOGO_PESQUISA_A_CADA==1;}
 public static boolean podeMonologar(boolean ligado,boolean telaPrincipal,
     boolean mesmaConversa,boolean ocupado,int enviadasNaSessao){
  return ligado&&telaPrincipal&&mesmaConversa&&!ocupado
   &&enviadasNaSessao<MONOLOGO_MAX_SESSAO;}

 /** Pode agendar o follow-up depois desta resposta? */
 public static boolean podeAgendar(boolean ligado,long agora,long ultimoEnvio,
     String textoUsuarioCanonico,boolean ocupado){
  return podeAgendar(ligado,agora,ultimoEnvio,textoUsuarioCanonico,
   ocupado,COOLDOWN_MS);}
 /** 13.1: cooldown da variante (Leve quieto, Max mais presente). */
 public static boolean podeAgendar(boolean ligado,long agora,long ultimoEnvio,
     String textoUsuarioCanonico,boolean ocupado,long cooldownMs){
  if(!ligado||ocupado)return false;
  if(agora-ultimoEnvio<cooldownMs)return false;
  String t=textoUsuarioCanonico==null?"":textoUsuarioCanonico.trim();
  if(t.length()<3)return false;
  if(t.startsWith("!"))return false; // comando local nao vira conversa sozinha
  if(t.matches("^(ajuda|apis|tchau|obrigado|obrigada|valeu|sim|nao|ok|beleza|blz|ata|aham)$"))
   return false;
  // dor/emergencia/senha: nao puxa assunto sozinho em cima disso
  if(t.matches(".*\\b(dor|doendo|machuquei|socorro|acidente|senha|emergencia)\\b.*"))
   return false;
  return true;}

 /** Na hora de enviar: ainda é silêncio de verdade? */
 public static boolean podeEnviar(boolean ligado,long agora,long ultimoEnvio,
     int msgsAoAgendar,int msgsAgora,boolean mesmaConversa,boolean telaPrincipal,
     boolean ocupado,boolean digitando){
  return podeEnviar(ligado,agora,ultimoEnvio,msgsAoAgendar,msgsAgora,
   mesmaConversa,telaPrincipal,ocupado,digitando,COOLDOWN_MS);}
 public static boolean podeEnviar(boolean ligado,long agora,long ultimoEnvio,
     int msgsAoAgendar,int msgsAgora,boolean mesmaConversa,boolean telaPrincipal,
     boolean ocupado,boolean digitando,long cooldownMs){
  if(!ligado||ocupado||digitando)return false;
  if(!mesmaConversa||!telaPrincipal)return false;
  if(msgsAgora!=msgsAoAgendar)return false; // pessoa falou: cancela
  if(agora-ultimoEnvio<cooldownMs)return false;
  return true;}

 /** Frase montada natural, sem verbete cru de dicionário vazando:
  * "dormi flexao de dormir que adormeceu" e "nada | ..." não passam. */
 public static boolean natural(String msg){
  if(msg==null)return false;
  String m=msg.trim();
  if(m.length()<8)return false;
  if(m.contains(" | ")||m.contains(" :: "))return false;
  String t=Normalizador.canonico(m);
  if(t.matches(".*\\b(flexao de|significa|significado de|quer dizer|sentidos atribuidos|verbete|wikcionario|dicionario privado)\\b.*"))
   return false;
  if(m.matches("^[\u201c\"'][^\u201d\"']+[\u201d\"']\\s*:.*"))return false;
  if(t.startsWith("fonte ")||t.contains(" fonte wikcionario"))return false;
  return true;}

 /** Texto autônomo válido: curto, não vazio, não repete a última fala. */
 public static String limpar(String msg,String ultimaFalaBot){
  if(msg==null)return null;
  String m=msg.replaceAll("\\s+"," ").trim();
  if(m.length()<8||!natural(m))return null;
  if(m.length()>MAX_CARACTERES){
   m=m.substring(0,MAX_CARACTERES).trim();
   int corte=Math.max(m.lastIndexOf('.'),m.lastIndexOf(' '));
   if(corte>80)m=m.substring(0,corte+ (m.charAt(corte)=='.'?1:0)).trim();}
  if(ultimaFalaBot!=null
     &&Normalizador.canonico(m).equals(Normalizador.canonico(ultimaFalaBot)))
   return null;
  return m;}
 private Autonomia(){}}
