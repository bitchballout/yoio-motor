package com.pedroca.yoio.motor;
import java.util.*;
/**
 * 12.0: fila offline de verdade. Pergunta que precisa de pesquisa
 * sem internet entra na fila (persistida pelo app), aparece no
 * card offline, pode ser cancelada e, quando a conexao volta, e
 * pesquisada NA ORDEM em que foi mandada — sem duplicar e sem
 * perder ao fechar o app.
 *
 * Esta classe e so a logica da fila (testavel sem Android):
 * enfileirar com dedupe, cancelar, drenar em ordem e
 * serializar/desserializar pra guardar nas preferencias.
 * Formato guardado: uma linha por item, "chatId<TAB>pergunta"
 * com a pergunta escapada (\\, \t, \n).
 */
public final class FilaOffline{
 public static final int MAX_ITENS=20;
 public static final class Item{
  public final long chatId;public final String pergunta;
  Item(long c,String p){chatId=c;pergunta=p;}}
 private final List<Item>itens=new ArrayList<Item>();

 public List<Item>itens(){return Collections.unmodifiableList(itens);}
 public int tamanho(){return itens.size();}
 public boolean vazia(){return itens.isEmpty();}
 public Item primeiro(){return itens.isEmpty()?null:itens.get(0);}

 /** Enfileira; mesma pergunta no mesmo chat nao duplica. */
 public boolean enfileirar(long chatId,String pergunta){
  if(pergunta==null)return false;
  String p=pergunta.trim();
  if(p.length()==0)return false;
  if(contem(chatId,p))return false;
  if(itens.size()>=MAX_ITENS)itens.remove(0); // fila cheia: sai a mais velha
  itens.add(new Item(chatId,p));
  return true;}
 public boolean contem(long chatId,String pergunta){
  if(pergunta==null)return false;
  String alvo=Normalizador.canonico(pergunta);
  for(Item i:itens)
   if(i.chatId==chatId&&Normalizador.canonico(i.pergunta).equals(alvo))
    return true;
  return false;}
 /** Cancela um item (botao x do card). */
 public boolean cancelar(long chatId,String pergunta){
  if(pergunta==null)return false;
  String alvo=Normalizador.canonico(pergunta);
  for(int i=0;i<itens.size();i++){
   Item it=itens.get(i);
   if(it.chatId==chatId&&Normalizador.canonico(it.pergunta).equals(alvo)){
    itens.remove(i);return true;}}
  return false;}
 /** Tira o primeiro da fila (depois de pesquisado com sucesso). */
 public Item desenfileirar(){
  return itens.isEmpty()?null:itens.remove(0);}
 /** Perguntas de um chat, na ordem da fila (pro card offline). */
 public List<String>perguntasDoChat(long chatId){
  List<String>out=new ArrayList<String>();
  for(Item i:itens)if(i.chatId==chatId)out.add(i.pergunta);
  return out;}

 public String serializar(){
  StringBuilder sb=new StringBuilder();
  for(Item i:itens){
   if(sb.length()>0)sb.append('\n');
   sb.append(i.chatId).append('\t').append(escapar(i.pergunta));}
  return sb.toString();}
 public static FilaOffline desserializar(String dados){
  FilaOffline fila=new FilaOffline();
  if(dados==null||dados.length()==0)return fila;
  for(String linha:dados.split("\n")){
   int tab=linha.indexOf('\t');
   if(tab<=0)continue;
   long chatId;
   try{chatId=Long.parseLong(linha.substring(0,tab));}
   catch(NumberFormatException e){continue;}
   String pergunta=desescapar(linha.substring(tab+1)).trim();
   if(pergunta.length()>0&&!fila.contem(chatId,pergunta)
      &&fila.itens.size()<MAX_ITENS)
    fila.itens.add(new Item(chatId,pergunta));}
  return fila;}
 static String escapar(String s){
  return s.replace("\\","\\\\").replace("\t","\\t").replace("\n","\\n");}
 static String desescapar(String s){
  StringBuilder sb=new StringBuilder();
  for(int i=0;i<s.length();i++){
   char c=s.charAt(i);
   if(c=='\\'&&i+1<s.length()){
    char n=s.charAt(++i);
    sb.append(n=='t'?'\t':n=='n'?'\n':n);
   }else sb.append(c);}
  return sb.toString();}
}
