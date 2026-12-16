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
 private final List<Double> pesos=new ArrayList<Double>();
 private final Map<String,List<Integer>> indice=new HashMap<String,List<Integer>>();
 private final Map<String,Integer> porChave=new HashMap<String,Integer>();

 /** Ensina um par. Pergunta repetida atualiza a resposta, não duplica. */
 public void ensinar(String pergunta,String resposta){
  if(pergunta==null||resposta==null)return;
  String p=pergunta.trim(), r=resposta.trim();
  if(p.length()==0||r.length()==0)return;
  // 12.5 anti-eco: pergunta aprendida nao vira resposta. Par cuja
  // "resposta" e uma pergunta ("o que voce faz?") era o eco que a
  // pessoa normal ouvia de volta.
  if(ehPergunta(r))return;
  String chave=Normalizador.canonico(p);
  Integer existente=porChave.get(chave);
  if(existente!=null){respostas.set(existente,r);return;}
  Map<String,Integer> tf=features(p);
  if(tf.isEmpty())return;
  int novoIdx=perguntas.size();porChave.put(chave,novoIdx);
  perguntas.add(p);respostas.add(r);tfs.add(tf);pesos.add(1.0);
  for(String w:tf.keySet()){
   if(w.length()<=2||perguntaGenerica(w))continue;
   List<Integer> lista=indice.get(w);
   if(lista==null){lista=new ArrayList<Integer>();indice.put(w,lista);}
   lista.add(novoIdx);}
  for(String w:tf.keySet()){
   Integer n=df.get(w);df.put(w,n==null?1:n+1);}
  podarSePreciso();}

 public int tamanho(){return perguntas.size();}
 public static final int MAX_PARES=1000;
 /** Apaga todos os pares (esquece tudo). */
 public void limpar(){
  perguntas.clear();respostas.clear();tfs.clear();df.clear();
  pesos.clear();indice.clear();porChave.clear();ultimoIdx=-1;}
 /** Teto de pares: sai o bloco mais velho e os indices renascem. */
 private void podarSePreciso(){
  if(perguntas.size()<=MAX_PARES)return;
  int tirar=perguntas.size()-MAX_PARES+100;
  for(int i=0;i<tirar;i++){
   perguntas.remove(0);respostas.remove(0);tfs.remove(0);pesos.remove(0);}
  df.clear();indice.clear();porChave.clear();ultimoIdx=-1;
  for(int i=0;i<perguntas.size();i++){
   porChave.put(Normalizador.canonico(perguntas.get(i)),i);
   for(String w:tfs.get(i).keySet()){
    Integer n=df.get(w);df.put(w,n==null?1:n+1);
    if(w.length()<=2||perguntaGenerica(w))continue;
    List<Integer> lista=indice.get(w);
    if(lista==null){lista=new ArrayList<Integer>();indice.put(w,lista);}
    lista.add(i);}}}

 private double idf(String w){
  Integer n=df.get(w);
  return Math.log(1.0+(double)perguntas.size()/(1+(n==null?0:n)));}

 /** Nota TF-IDF/cosseno da melhor pergunta guardada, 0 se não há par. */
 public double melhorNota(String pergunta){
  if(perguntas.isEmpty()||pergunta==null)return 0;
  Map<String,Integer> q=features(pergunta);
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
  Map<String,Integer> q=features(pergunta);
  String melhor=null;double melhorNota=LIMIAR,segundaNota=0;int melhorIdx=-1;
  List<String> entidades=Entidade.extrair(pergunta);
  Set<Integer> candidatos=new HashSet<Integer>();
  for(String w:q.keySet()){
   List<Integer> lista=indice.get(w);
   if(lista!=null)candidatos.addAll(lista);}
  for(int i:candidatos){
   if(ehPergunta(respostas.get(i)))continue; // 12.5 anti-eco
   // entidade exata: nome proprio da pergunta tem que estar no par
   // ("Sophie Charlotte" nao pode cair no par da SOPHIE sozinha)
   boolean entidadeOk=true;
   for(String ent:entidades)
    for(String w:Normalizador.tokens(ent))
     if(!tfs.get(i).containsKey(w))entidadeOk=false;
   if(!entidadeOk)continue;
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
   double nota=((nq==0||nd==0)?0:dot/Math.sqrt(nq*nd))*pesos.get(i);
   if(nota>melhorNota){segundaNota=Math.max(segundaNota,melhorNota==LIMIAR?0:melhorNota);
    melhorNota=nota;melhor=respostas.get(i);melhorIdx=i;}
   else if(nota>segundaNota&&!respostas.get(i).equals(melhor))segundaNota=nota;}
  // empate apertado entre respostas diferentes: ambiguo, pesquisa
  if(melhor!=null&&segundaNota>=LIMIAR&&melhorNota-segundaNota<Decisao.MARGEM)return null;
  ultimoIdx=melhorIdx;
  return melhor;}

 private int ultimoIdx=-1;
 /** Feedback da pessoa na ultima resposta: acerto sobe o peso, erro derruba. */
 public void feedback(boolean acertou){
  if(ultimoIdx<0||ultimoIdx>=pesos.size())return;
  double v=pesos.get(ultimoIdx)*(acertou?1.15:0.6);
  pesos.set(ultimoIdx,Math.max(0.2,Math.min(1.6,v)));}
 public double pesoDe(int i){return pesos.get(i);}

 /** Unigramas + bigramas: "sophie charlotte" casa mais forte que "sophie" solto. */
 static Map<String,Integer> features(String texto){
  List<String> toks=Normalizador.tokens(texto);
  Map<String,Integer> tf=new HashMap<String,Integer>();
  for(int i=0;i<toks.size();i++){
   String w=toks.get(i);
   Integer n=tf.get(w);tf.put(w,n==null?1:n+1);
   String rad="r:"+Radical.radical(w);
   Integer rn=tf.get(rad);tf.put(rad,rn==null?1:rn+1);
   if(i+1<toks.size()){
    String b=w+"_"+toks.get(i+1);
    Integer m=tf.get(b);tf.put(b,m==null?1:m+1);}}
  return tf;}

 /** Pares guardados viram texto pra persistir entre aberturas do app. */
 public String serializar(){
  StringBuilder sb=new StringBuilder();
  for(int i=0;i<perguntas.size();i++)
   sb.append(perguntas.get(i).replace("\t"," ").replace("\n"," "))
     .append("\t").append(respostas.get(i).replace("\t"," ").replace("\n"," "))
     .append("\t").append(pesos.get(i)).append("\n");
  return sb.toString();}
 /** Serializa so os pares mais novos, com teto de pares e chars. */
 public String serializarLimite(int maxPares,int maxChars){
  List<String> linhas=new ArrayList<String>();
  int total=0;
  for(int i=perguntas.size()-1;i>=0&&linhas.size()<maxPares;i--){
   String linha=perguntas.get(i).replace("\t"," ").replace("\n"," ")
    +"\t"+respostas.get(i).replace("\t"," ").replace("\n"," ")
    +"\t"+pesos.get(i)+"\n";
   if(total+linha.length()>maxChars)continue;
   linhas.add(linha);total+=linha.length();}
  Collections.reverse(linhas);
  StringBuilder sb=new StringBuilder();
  for(String linha:linhas)sb.append(linha);
  return sb.toString();}
 public void desserializar(String dados){
  if(dados==null)return;
  for(String linha:dados.split("\n")){
   String[] p=linha.split("\t",3);
   if(p.length>=2){ensinar(p[0],p[1]);
    if(p.length==3&&perguntas.size()>0){
     try{pesos.set(perguntas.size()-1,Double.parseDouble(p[2]));}
     catch(NumberFormatException ignored){}}}}}

 /** 12.5: texto e pergunta? ("o que voce faz?", "qual seu nome") */
 public static boolean ehPergunta(String texto){
  if(texto==null)return false;
  String t=texto.trim();
  if(t.endsWith("?"))return true;
  String c=Normalizador.canonico(t);
  return c.matches("^(o que|qual|quais|quem|quando|onde|como|porque|por que|quantos|quantas|cade)\\b.*")
   &&c.split(" ").length<=8;}
 /** Palavras que só formam a pergunta; não provam que é o mesmo tema. */
 private static boolean perguntaGenerica(String w){
  return w.equals("quem")||w.equals("foi")||w.equals("que")||w.equals("qual")
   ||w.equals("quais")||w.equals("quando")||w.equals("onde")||w.equals("como")
   ||w.equals("porque")||w.equals("para")||w.equals("com")||w.equals("uma")
   ||w.equals("uns")||w.equals("das")||w.equals("dos")||w.equals("significado");}
}
