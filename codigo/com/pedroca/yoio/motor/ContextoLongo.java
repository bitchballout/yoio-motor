package com.pedroca.yoio.motor;
import java.util.*;
/**
 * YIO-2: contexto longo de verdade.
 * Guarda os ultimos turnos, pesa os temas com decaimento a cada turno
 * (assunto recente vale mais, assunto velho esfria sozinho) e resolve
 * follow-up curto ("e ela?", "continua", "por que?") expandindo a
 * consulta com o tema quente, em vez de pesquisar a frase solta.
 * 10.5: temas quentes em lista (nao so o primeiro), resposta do bot
 * pesa menos que fala da pessoa, e o contexto serializa pra
 * sobreviver ao fechar/abrir o app sem replay distorcido.
 */
public final class ContextoLongo{
 public static final int MAX_TURNOS=40;
 private static final double DECAIMENTO=0.85;
 private final List<String> turnos=new ArrayList<String>();
 private final Map<String,Double> pesos=new HashMap<String,Double>();
 private String ultimoTema="";

 public void observar(String frase){ registrar("u",frase,1.0); }
 /** 13.14 texto longo: todos os assuntos aquecem o contexto,
  * nao so o ultimo token da mensagem. */
 public void observarAssuntos(java.util.List<String>assuntos){
  if(assuntos==null)return;
  for(String a:assuntos){
   if(a==null||a.length()<3)continue;
   String tema=Normalizador.canonico(a);
   Double v=pesos.get(tema);
   pesos.put(tema,(v==null?0:v)+1.0);
   ultimoTema=tema;}}
 public void observarResposta(String frase){ registrar("b",frase,0.6); }

 private void registrar(String quem,String frase,double pesoTurno){
  if(frase==null||frase.trim().length()==0)return;
  String limpa=frase.trim().replaceAll("\\s+"," ");
  if(limpa.length()>300)limpa=limpa.substring(0,300);
  turnos.add(quem+": "+limpa);
  while(turnos.size()>MAX_TURNOS)turnos.remove(0);
  // esfria tudo que ja estava quente antes de aquecer o turno novo
  Iterator<Map.Entry<String,Double>> it=pesos.entrySet().iterator();
  while(it.hasNext()){
   Map.Entry<String,Double> e=it.next();
   double v=e.getValue()*DECAIMENTO;
   if(v<0.05)it.remove();else e.setValue(v);}
  for(String w:Normalizador.tokens(frase)){
   if(w.length()<4||generica(w))continue;
   Double v=pesos.get(w);
   pesos.put(w,(v==null?0:v)+pesoTurno);
   if("u".equals(quem))ultimoTema=w;}
 }

 /** Tema mais quente agora (peso com decaimento), ou "" se esfriou tudo. */
 public String assunto(){
  List<String> a=assuntos(1);
  return a.isEmpty()?"":a.get(0);}

 /** Temas quentes ordenados do mais quente pro mais frio. */
 public List<String> assuntos(int max){
  List<Map.Entry<String,Double>> lista=
   new ArrayList<Map.Entry<String,Double>>(pesos.entrySet());
  Collections.sort(lista,new Comparator<Map.Entry<String,Double>>(){
   public int compare(Map.Entry<String,Double> a,Map.Entry<String,Double> b){
    return Double.compare(b.getValue(),a.getValue());}});
  List<String> out=new ArrayList<String>();
  for(Map.Entry<String,Double> e:lista){
   if(out.size()>=max)break;
   if(e.getValue()>=0.2)out.add(e.getKey());}
  return out;}

 public double peso(String tema){
  Double v=pesos.get(Normalizador.canonico(tema));
  return v==null?0:v;}

 public List<String> turnos(){return new ArrayList<String>(turnos);}
 public String ultimoTema(){return ultimoTema;}
 public void limpar(){turnos.clear();pesos.clear();ultimoTema="";}

 /**
  * Follow-up curto nao tem tema proprio: devolve a consulta expandida
  * com o assunto quente. Frase com tema proprio devolve null (nao mexe).
  */
 public String expandirFollowUp(String raw){
  String t=Normalizador.canonico(raw);
  boolean curto=t.matches("mais|continua|continua isso|conta mais|fala mais|mais disso"
   +"|porque|por que|por que isso|explica melhor|e ele|e ela|e isso|e esse|e essa"
   +"|e ai|depois|e depois|como assim|serio|e verdade|e entao|entao");
  if(!curto)return null;
  String tema=assunto();
  if(tema.length()==0)return null;
  if(t.equals("mais")||t.startsWith("continua")||t.endsWith("mais"))return tema;
  return tema+" "+t;}

 /** Troca de assunto: frase nova sem nenhum tema quente em comum. */
 public boolean trocouAssunto(String raw){
  if(pesos.isEmpty())return false;
  for(String w:Normalizador.tokens(raw))
   if(peso(w)>0.3)return false;
  return Normalizador.tokens(raw).size()>=3;}

 /** Contexto vira texto pra persistir: turnos + pesos quentes. */
 public String serializar(){
  StringBuilder sb=new StringBuilder();
  for(String t:turnos)sb.append("T\t").append(limpar(t)).append("\n");
  for(String tema:assuntos(30))
   sb.append("P\t").append(tema).append("\t")
     .append(String.format(Locale.US,"%.3f",pesos.get(tema))).append("\n");
  if(ultimoTema.length()>0)sb.append("U\t").append(ultimoTema).append("\n");
  return sb.toString();}

 /** Restaura o contexto salvo, ja com um esfriamento (tempo fora). */
 public void desserializar(String dados){
  if(dados==null||dados.length()==0)return;
  limpar();
  for(String linha:dados.split("\n")){
   String[] p=linha.split("\t",3);
   if(p.length>=2&&p[0].equals("T"))turnos.add(p[1]);
   else if(p.length>=3&&p[0].equals("P")){
    try{pesos.put(p[1],Double.parseDouble(p[2])*0.8);}
    catch(NumberFormatException ignored){}}
   else if(p.length>=2&&p[0].equals("U"))ultimoTema=p[1];}
  while(turnos.size()>MAX_TURNOS)turnos.remove(0);}

 private static String limpar(String s){
  return s.replace("\t"," ").replace("\n"," ");}

 private static boolean generica(String w){
  return w.equals("quem")||w.equals("qual")||w.equals("quando")||w.equals("onde")
   ||w.equals("como")||w.equals("porque")||w.equals("para")||w.equals("estou")
   ||w.equals("pensando")||w.equals("criar")||w.equals("significado")
   ||w.equals("voce")||w.equals("isso")||w.equals("essa")||w.equals("esse")
   ||w.equals("sobre")||w.equals("entao")||w.equals("depois")||w.equals("agora")
   ||w.equals("muito")||w.equals("pouco")||w.equals("coisa")||w.equals("assim")
   ||w.equals("tambem")||w.equals("ainda")||w.equals("sempre")||w.equals("nunca")
   ||w.equals("hoje")||w.equals("ontem")||w.equals("amanha")||w.equals("gente")
   ||w.equals("pessoa")||w.equals("tipo")||w.equals("negocio")||w.equals("vezes")
   ||w.equals("errado")||w.equals("acertou")||w.equals("verdade");}
}
