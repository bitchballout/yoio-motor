package com.pedroca.yoio.motor;
import java.util.*;
/** YIO-1: junta as peças. Regra, memória e pesquisa — sem IA. */
public final class Motor{
 public final Dicionario dicionario=new Dicionario();
 { DicionarioDados.carregar(dicionario); }
 public final Markov markov=new Markov();
 public final Tfidf tfidf=new Tfidf();
 public final Contexto contexto=new Contexto();
 public final MemoriaPersistente memoria=new MemoriaPersistente();
 public final Correcao correcao=new Correcao();
 public final Estilo estilo=new Estilo();
 private final List<String>gostos=new ArrayList<String>();
 public void aprenderGosto(String gosto){if(gosto!=null&&gosto.trim().length()>0)gostos.add(gosto.trim());}
 public void aprenderFrase(String frase){markov.aprender(frase);tfidf.adicionar(frase);memoria.lembrarFrase(frase);}
 /** Resposta local, ou null quando precisa pesquisar fora. */
 public String responderLocal(String raw){
  estilo.observar(raw);
  if(correcao.ensinar(raw)) return "corrigido. não erro isso de novo.";
  String corrigida=correcao.corrigir(raw);
  if(corrigida!=null) return corrigida;
  String reacao=ReacaoCurta.responder(raw);if(reacao!=null)return reacao;
  Sentimento.Tom tom=Sentimento.ler(raw);
  if(tom!=Sentimento.Tom.NEUTRO)return Sentimento.responder(tom);
  String escolha=Escolha.escolher(raw,gostos);if(escolha!=null)return escolha;
  String t=Normalizador.canonico(raw);
  if(t.startsWith("significado de ")){
   String exp=dicionario.explicar(t.substring(15).trim());
   if(exp!=null)return exp;}
  String parecida=tfidf.maisParecido(raw,0.45);
  if(parecida!=null)return parecida;
  return null;}
 public String consultaPesquisa(String raw){
  String follow=contexto.consultaFollowUp(raw);
  if(follow!=null)return follow;
  if(Intencao.classificar(raw)==Intencao.Tipo.CONVERSA
     &&Normalizador.tokens(raw).size()<2)return null;
  return raw;}}
