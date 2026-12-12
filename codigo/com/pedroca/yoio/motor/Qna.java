package com.pedroca.yoio.motor;
import java.util.*;
/**
 * QnA no estilo masfaatanveer/QnA-Chatbot, sem LLM e sem resposta pronta:
 * só devolve resposta de um par pergunta/resposta que foi ensinado ao yoio
 * (conversa, correção ou pesquisa já confirmada). A escolha é TF-IDF +
 * cosseno de verdade sobre os tokens normalizados da pergunta, não contagem
 * de palavra solta. Se nenhuma pergunta guardada passa do limiar, devolve
 * null: aí o motor pesquisa em vez de chutar uma resposta ruim.
 */
public final class Qna{
 /** Abaixo disso a semelhança é fraca demais pra responder sem pesquisar. */
 public static final double LIMIAR=0.35;
 private final List<String> perguntas=new ArrayList<String>();
 private final List<String> respostas=new ArrayList<String>();
 private final List<Map<String,Integer>> tfs=new ArrayList<Map<String,Integer>>();
 private final Map<String,Integer> df=new HashMap<String,Integer>();

 /** Ensina um par. Pergunta repetida atualiza a resposta, não duplica. */
 public void ensinar(String pergunta,String resposta){
  if(pergunta==null||resposta==null)return;
  String p=pergunta.trim(), r=resposta.trim();
  if(p.length()==0||r.length()==0)return;
  String chave=Normalizador.canonico(p);
  for(int i=0;i<perguntas.size();i++){
   if(Normalizador.canonico(perguntas.get(i)).equals(chave)){
    respostas.set(i,r);return;}}
  Map<String,Integer> tf=new HashMap<String,Integer>();
  for(String w:Normalizador.tokens(p)){
   Integer n=tf.get(w);tf.put(w,n==null?1:n+1);}
  if(tf.isEmpty())return;
  perguntas.add(p);respostas.add(r);tfs.add(tf);
  for(String w:tf.keySet()){
   Integer n=df.get(w);df.put(w,n==null?1:n+1);}}

 public int tamanho(){return perguntas.size();}

 private double idf(String w){
  Integer n=df.get(w);
  return Math.log(1.0+(double)perguntas.size()/(1+(n==null?0:n)));}

 /** Nota TF-IDF/cosseno da melhor pergunta guardada, 0 se não há par. */
 public double melhorNota(String pergunta){
  if(perguntas.isEmpty()||pergunta==null)return 0;
  Map<String,Integer> q=new HashMap<String,Integer>();
  for(String w:Normalizador.tokens(pergunta)){
   Integer n=q.get(w);q.put(w,n==null?1:n+1);}
  if(q.isEmpty())return 0;
  double melhor=0;
  for(int i=0;i<perguntas.size();i++){
   double dot=0,nq=0,nd=0;
   for(Map.Entry<String,Integer> e:q.entrySet()){
    double a=e.getValue()*idf(e.getKey());nq+=a*a;
    Integer d=tfs.get(i).get(e.getKey());
    if(d!=null)dot+=a*d*idf(e.getKey());}
   for(Map.Entry<String,Integer> e:tfs.get(i).entrySet()){
    double b=e.getValue()*idf(e.getKey());nd+=b*b;}
   double nota=(nq==0||nd==0)?0:dot/Math.sqrt(nq*nd);
   if(nota>melhor)melhor=nota;}
  return melhor;}

 /**
  * Resposta do par mais parecido, ou null pra pesquisar.
  * Exige pelo menos um token de conteúdo em comum (nome/tema), pra
  * "quem foi X" não casar com "quem foi Y" só pelas palavras da pergunta:
  * é assim que SOPHIE não vira Sophie Charlotte.
  */
 public String responder(String pergunta){
  if(perguntas.isEmpty()||pergunta==null)return null;
  Set<String> consulta=new HashSet<String>(Normalizador.tokens(pergunta));
  if(consulta.isEmpty())return null;
  Map<String,Integer> q=new HashMap<String,Integer>();
  for(String w:Normalizador.tokens(pergunta)){
   Integer n=q.get(w);q.put(w,n==null?1:n+1);}
  String melhor=null;double melhorNota=LIMIAR;
  for(int i=0;i<perguntas.size();i++){
   boolean conteudo=false;
   for(String w:tfs.get(i).keySet())
    if(w.length()>2&&consulta.contains(w)&&!perguntaGenerica(w)){conteudo=true;break;}
   if(!conteudo)continue;
   double dot=0,nq=0,nd=0;
   for(Map.Entry<String,Integer> e:q.entrySet()){
    double a=e.getValue()*idf(e.getKey());nq+=a*a;
    Integer d=tfs.get(i).get(e.getKey());
    if(d!=null)dot+=a*d*idf(e.getKey());}
   for(Map.Entry<String,Integer> e:tfs.get(i).entrySet()){
    double b=e.getValue()*idf(e.getKey());nd+=b*b;}
   double nota=(nq==0||nd==0)?0:dot/Math.sqrt(nq*nd);
   if(nota>melhorNota){melhorNota=nota;melhor=respostas.get(i);}}
  return melhor;}

 /** Palavras que só formam a pergunta; não provam que é o mesmo tema. */
 private static boolean perguntaGenerica(String w){
  return w.equals("quem")||w.equals("foi")||w.equals("que")||w.equals("qual")
   ||w.equals("quais")||w.equals("quando")||w.equals("onde")||w.equals("como")
   ||w.equals("porque")||w.equals("para")||w.equals("com")||w.equals("uma")
   ||w.equals("uns")||w.equals("das")||w.equals("dos")||w.equals("significado");}
}
