package com.pedroca.yoio.motor;
import java.util.*;
/**
 * Memória que não esquece: serializa o aprendido para guardar
 * entre aberturas do app (SharedPreferences no Android).
 */
public final class MemoriaPersistente{
 private final List<String> frases=new ArrayList<String>();
 private final List<String> gostos=new ArrayList<String>();
 private final Map<String,String> ensinados=new LinkedHashMap<String,String>();
 public void lembrarFrase(String f){ if(f!=null&&f.trim().length()>2&&!frases.contains(f.trim())) frases.add(f.trim()); }
 public void lembrarGosto(String g){ if(g!=null&&g.trim().length()>0&&!gostos.contains(g.trim())) gostos.add(g.trim()); }
 public void ensinar(String palavra,String significado){ ensinados.put(palavra,significado); }
 public List<String> frases(){ return frases; }
 public List<String> gostos(){ return gostos; }
 public Map<String,String> ensinados(){ return ensinados; }
 public String serializar(){
  StringBuilder sb=new StringBuilder();
  for(String f:frases) sb.append("F\t").append(limpar(f)).append("\n");
  for(String g:gostos) sb.append("G\t").append(limpar(g)).append("\n");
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
