package com.pedroca.yoio.motor;
import java.util.*;
/** 12.4 tela "o que eu lembro de tu": lista o que o motor guarda
 * de verdade (nome de exibicao, fatos, gostos, ensinados, frases
 * aprendidas) e apaga item a item da fonte. Conversa indexada no
 * FTS5 e tratada no app (BancoLocal + chats), que usa esta lista
 * junto. Conta, @username e senha NUNCA entram aqui: apagar nome
 * de exibicao nao apaga a conta. Sem IA, so regra. */
public final class MemoriaVisivel{
 public enum Tipo{NOME,FATO,GOSTO,NAO_GOSTO,ENSINADO,FRASE}
 public static final class Item{
  public final Tipo tipo;
  public final String rotulo; // "gosto", "fato: cidade"...
  public final String valor;  // o que ele lembra
  public final String chave;  // chave pra apagar na fonte
  public Item(Tipo tipo,String rotulo,String valor,String chave){
   this.tipo=tipo;this.rotulo=rotulo;
   this.valor=valor==null?"":valor;
   this.chave=chave==null?"":chave;}
  public String titulo(){
   switch(tipo){
    case NOME:return "Nome de exibição";
    case FATO:return "Fato lembrado";
    case GOSTO:return "Gosto";
    case NAO_GOSTO:return "Não gosto";
    case ENSINADO:return "Ensinado por tu";
    default:return "Frase aprendida";}}
  public String descricao(){
   return rotulo.length()>0&&!rotulo.equals(valor)
    ?rotulo+": "+valor:valor;}}
 /** Itens reais do motor, na ordem da tela. Frases: as mais
  * recentes primeiro, ate o teto de exibicao (contagem real vai
  * no cabecalho da tela). */
 public static List<Item> listar(Motor motor,String nomeExibicao,
   int maxFrases){
  List<Item> out=new ArrayList<Item>();
  if(nomeExibicao!=null&&nomeExibicao.trim().length()>0)
   out.add(new Item(Tipo.NOME,"nome sem ser o user",
    nomeExibicao.trim(),"conta:nome"));
  if(motor==null)return out;
  for(Map.Entry<String,String> e:motor.memoriaLonga.fatos().entrySet()){
   String k=e.getKey();
   if(k.equals("gosta")||k.equals("nao_gosta"))continue; // vai na lista
   out.add(new Item(Tipo.FATO,k,e.getValue(),k));}
  for(String g:motor.memoriaLonga.gostos())
   out.add(new Item(Tipo.GOSTO,"gosta de",g,g));
  for(String g:motor.memoriaLonga.naoGostos())
   out.add(new Item(Tipo.NAO_GOSTO,"não gosta de",g,g));
  for(Map.Entry<String,String> e:motor.memoria.ensinados().entrySet())
   out.add(new Item(Tipo.ENSINADO,e.getKey(),e.getValue(),e.getKey()));
  List<String> frases=motor.memoria.frases();
  int teto=maxFrases<=0?50:maxFrases;
  for(int i=frases.size()-1;i>=0&&out.size()<10000
      &&(frases.size()-i)<=teto;i--)
   out.add(new Item(Tipo.FRASE,"frase tua guardada",
    frases.get(i),frases.get(i)));
  return out;}
 /** Apaga o item da fonte no motor. NOME e tratado no app
  * (local + servidor), aqui retorna false de proposito. */
 public static boolean apagar(Motor motor,Item item){
  if(motor==null||item==null)return false;
  switch(item.tipo){
   case FATO:
    return motor.memoriaLonga.esquecerFato(item.chave);
   case GOSTO:{
    boolean a=motor.memoriaLonga.esquecerGosto(item.valor,false);
    boolean b=motor.memoria.esquecerGosto(item.valor);
    boolean c=motor.esquecerGostoSessao(item.valor);
    return a||b||c;}
   case NAO_GOSTO:
    return motor.memoriaLonga.esquecerGosto(item.valor,true);
   case ENSINADO:
    return motor.memoria.esquecerEnsinado(item.chave);
   case FRASE:{
    boolean a=motor.memoria.esquecerFrase(item.valor);
    boolean b=motor.memoriaLonga.esquecerFrase(item.valor);
    return a||b;}
   default:return false;}}
 /** Limpar tudo do motor: fatos, gostos, frases, ensinados,
  * QnA, contexto, corpus do montador e contagens do Markov.
  * Dicionario de fabrica e conta ficam. */
 public static void limparTudo(Motor motor){
  if(motor==null)return;
  motor.esquecerContextoMemoria();
  motor.memoria.limpar();
  motor.montador.limpar();
  motor.markov.limpar();
  motor.limparUltimasRespostas();}
 private MemoriaVisivel(){}}
