package com.pedroca.yoio.motor;
import java.util.*;
/**
 * Memória que não esquece: serializa o aprendido para guardar
 * entre aberturas do app (SharedPreferences no Android).
 * 10.5: teto de frases/gostos e dedupe canonico (mesma frase com
 * acento/caixa diferente nao duplica), serializacao limitada aos
 * itens mais novos pra preferencia nao inchar sem fim.
 */
public final class MemoriaPersistente{
 public static final int MAX_FRASES=2000;
 public static final int MAX_GOSTOS=500;
 public static final int MAX_CHARS=250000;
 private final List<String> frases=new ArrayList<String>();
 private final Set<String> frasesChaves=new HashSet<String>();
 private final List<String> gostos=new ArrayList<String>();
 private final Map<String,String> ensinados=new LinkedHashMap<String,String>();
 public void lembrarFrase(String f){
  if(f==null||f.trim().length()<=2)return;
  String t=f.trim(), chave=Normalizador.canonico(t);
  if(chave.length()==0||frasesChaves.contains(chave))return;
  frases.add(t);frasesChaves.add(chave);
  while(frases.size()>MAX_FRASES){
   String velha=frases.remove(0);
   frasesChaves.remove(Normalizador.canonico(velha));}}
 public void lembrarGosto(String g){
  if(g==null||g.trim().length()==0)return;
  String t=g.trim(), chave=Normalizador.canonico(t);
  for(String x:gostos)if(Normalizador.canonico(x).equals(chave))return;
  gostos.add(t);
  while(gostos.size()>MAX_GOSTOS)gostos.remove(0);}
 public void ensinar(String palavra,String significado){ ensinados.put(palavra,significado); }
 public void limpar(){frases.clear();frasesChaves.clear();gostos.clear();ensinados.clear();}
 /** 12.4 apagar item a item (tela de memoria). */
 public boolean esquecerFrase(String frase){
  if(frase==null)return false;
  String c=Normalizador.canonico(frase);boolean tirou=false;
  Iterator<String> it=frases.iterator();
  while(it.hasNext())if(Normalizador.canonico(it.next()).equals(c)){
   it.remove();tirou=true;}
  if(tirou)frasesChaves.remove(c);
  return tirou;}
 public boolean esquecerGosto(String valor){
  if(valor==null)return false;
  String c=Normalizador.canonico(valor);boolean tirou=false;
  Iterator<String> it=gostos.iterator();
  while(it.hasNext())if(Normalizador.canonico(it.next()).equals(c)){
   it.remove();tirou=true;}
  return tirou;}
 public boolean esquecerEnsinado(String chave){
  return chave!=null&&ensinados.remove(chave)!=null;}
 public List<String> frases(){ return frases; }
 public List<String> gostos(){ return gostos; }
 public Map<String,String> ensinados(){ return ensinados; }
 public String serializar(){
  // mais novos primeiro no corte; ordem cronologica no texto final
  List<String> linhas=new ArrayList<String>();
  int total=0;
  for(int i=frases.size()-1;i>=0;i--){
   String linha="F\t"+limpar(frases.get(i))+"\n";
   if(total+linha.length()>MAX_CHARS)break;
   linhas.add(linha);total+=linha.length();}
  Collections.reverse(linhas);
  StringBuilder sb=new StringBuilder();
  for(String linha:linhas)sb.append(linha);
  for(String g:gostos)sb.append("G\t").append(limpar(g)).append("\n");
  for(Map.Entry<String,String>e:ensinados.entrySet())
   sb.append("E\t").append(limpar(e.getKey())).append("\t").append(limpar(e.getValue())).append("\n");
  return sb.toString();}
 public static MemoriaPersistente desserializar(String dados){
  MemoriaPersistente m=new MemoriaPersistente();
  if(dados==null) return m;
  for(String linha:dados.split("\n")){
   String[] p=linha.split("\t",3);
   if(p.length>=2&&p[0].equals("F")) m.lembrarFrase(p[1]);
   else if(p.length>=2&&p[0].equals("G")) m.lembrarGosto(p[1]);
   else if(p.length>=3&&p[0].equals("E")) m.ensinar(p[1],p[2]);}
  return m;}
 private static String limpar(String s){ return s.replace("\t"," ").replace("\n"," "); }}
