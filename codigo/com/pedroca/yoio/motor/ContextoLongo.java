package com.pedroca.yoio.motor;
import java.util.*;
/**
 * YIO-2: contexto longo de verdade.
 * Guarda os ultimos turnos, pesa os temas com decaimento a cada turno
 * (assunto recente vale mais, assunto velho esfria sozinho) e resolve
 * follow-up curto ("e ela?", "continua", "por que?") expandindo a
 * consulta com o tema quente, em vez de pesquisar a frase solta.
 */
public final class ContextoLongo{
 public static final int MAX_TURNOS=40;
 private static final double DECAIMENTO=0.85;
 private final List<String> turnos=new ArrayList<String>();
 private final Map<String,Double> pesos=new HashMap<String,Double>();
 private String ultimoTema="";

 public void observar(String frase){ registrar("u",frase); }
 public void observarResposta(String frase){ registrar("b",frase); }

 private void registrar(String quem,String frase){
  if(frase==null||frase.trim().length()==0)return;
  turnos.add(quem+": "+frase.trim());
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
   pesos.put(w,(v==null?0:v)+1.0);
   ultimoTema=w;}
 }

 /** Tema mais quente agora (peso com decaimento), ou "" se esfriou tudo. */
 public String assunto(){
  String melhor="";double maior=0;
  for(Map.Entry<String,Double> e:pesos.entrySet())
   if(e.getValue()>maior){maior=e.getValue();melhor=e.getKey();}
  return melhor;}

 public double peso(String tema){
  Double v=pesos.get(Normalizador.canonico(tema));
  return v==null?0:v;}

 public List<String> turnos(){return new ArrayList<String>(turnos);}

 /**
  * Follow-up curto nao tem tema proprio: devolve a consulta expandida
  * com o assunto quente. Frase com tema proprio devolve null (nao mexe).
  */
 public String expandirFollowUp(String raw){
  String t=Normalizador.canonico(raw);
  boolean curto=t.matches("mais|continua|continua isso|porque|por que|explica melhor|e ele|e ela|e isso|e ai|depois|e depois|como assim|serio|e verdade");
  if(!curto)return null;
  String tema=assunto();
  if(tema.length()==0)return null;
  if(t.equals("mais")||t.startsWith("continua"))return tema;
  return tema+" "+t;}

 /** Troca de assunto: frase nova sem nenhum tema quente em comum. */
 public boolean trocouAssunto(String raw){
  if(pesos.isEmpty())return false;
  for(String w:Normalizador.tokens(raw))
   if(peso(w)>0.3)return false;
  return Normalizador.tokens(raw).size()>=3;}

 private static boolean generica(String w){
  return w.equals("quem")||w.equals("qual")||w.equals("quando")||w.equals("onde")
   ||w.equals("como")||w.equals("porque")||w.equals("para")||w.equals("estou")
   ||w.equals("pensando")||w.equals("criar")||w.equals("significado")
   ||w.equals("voce")||w.equals("isso")||w.equals("essa")||w.equals("esse");}
}
