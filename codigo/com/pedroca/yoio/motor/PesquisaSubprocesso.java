package com.pedroca.yoio.motor;
import java.util.*;
import java.util.concurrent.*;
/**
 * Subprocesso de pesquisa: quando o motor precisa de fato novo,
 * ele não trava a conversa. Enfileira a busca, pesquisa por trás
 * (dados, web, APIs) e guarda o resultado na memória.
 * Offline: a fila espera e tenta de novo sozinha.
 */
public final class PesquisaSubprocesso{
 public interface Buscador{ String buscar(String consulta); }
 public interface AoTerminar{ void terminou(String consulta,String resultado); }
 private final ExecutorService fila=Executors.newSingleThreadExecutor();
 private final Map<String,String> cache=new ConcurrentHashMap<String,String>();
 private final Set<String> pendentes=Collections.newSetFromMap(new ConcurrentHashMap<String,Boolean>());
 private final Buscador buscador;
 public PesquisaSubprocesso(Buscador buscador){ this.buscador=buscador; }
 public String cache(String consulta){ return cache.get(consulta); }
 public boolean pendente(String consulta){ return pendentes.contains(consulta); }
 public void pesquisar(final String consulta,final AoTerminar aoTerminar){
  if(consulta==null||consulta.trim().length()==0) return;
  String pronto=cache.get(consulta);
  if(pronto!=null){ if(aoTerminar!=null) aoTerminar.terminou(consulta,pronto); return; }
  if(!pendentes.add(consulta)) return;
  fila.execute(new Runnable(){ public void run(){
   String resultado=null;
   for(int tentativa=0;tentativa<5&&resultado==null;tentativa++){
    try{ resultado=buscador.buscar(consulta); }catch(Throwable ignored){}
    if(resultado==null){
     try{ Thread.sleep(4000L*(tentativa+1)); }catch(InterruptedException e){ break; }
    }
   }
   pendentes.remove(consulta);
   if(resultado!=null){
    cache.put(consulta,resultado);
    if(aoTerminar!=null) aoTerminar.terminou(consulta,resultado);
   }
  }});
 }
 public void parar(){ fila.shutdownNow(); }
}
