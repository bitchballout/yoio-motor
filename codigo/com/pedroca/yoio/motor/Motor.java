package com.pedroca.yoio.motor;
import java.util.*;
/** YIO-1: junta as peças. Regra, memória e pesquisa — sem IA. */
public final class Motor{
 public final Dicionario dicionario=new Dicionario();
 { DicionarioDados.carregar(dicionario); }
 public final Markov markov=new Markov();
 public final Tfidf tfidf=new Tfidf();
 public final Contexto contexto=new Contexto();
 public final MemoriaLonga memoriaLonga=new MemoriaLonga();
 public final MemoriaPersistente memoria=new MemoriaPersistente();
 public final Qna qna=new Qna();
 public final Correcao correcao=new Correcao();
 public final Estilo estilo=new Estilo();
 public final Ocorridos ocorridos=new Ocorridos();
 private final List<String>gostos=new ArrayList<String>();
 public void aprenderGosto(String gosto){if(gosto!=null&&gosto.trim().length()>0)gostos.add(gosto.trim());}
 public void aprenderFrase(String frase){markov.aprender(frase);tfidf.adicionar(frase);memoria.lembrarFrase(frase);memoriaLonga.lembrarFrase(frase);}
 /** Par ensinado (conversa/correção/pesquisa confirmada) pro QnA responder depois. */
 public void aprenderPar(String pergunta,String resposta){qna.ensinar(pergunta,resposta);}
 /** Resposta local, ou null quando precisa pesquisar fora. */
 public String responderLocal(String raw){
  estilo.observar(raw);
  if(correcao.ensinar(raw)) return "corrigido. não erro isso de novo.";
  String perigo=Perigo.guiar(raw);
  if(perigo!=null){ ocorridos.registrar(raw); return perigo; }
  String solucao=Solucoes.resolver(raw);
  if(solucao!=null&&(Normalizador.canonico(raw).contains("problema")
      ||Normalizador.canonico(raw).contains("solucao")
      ||Normalizador.canonico(raw).contains("sem wifi")
      ||Normalizador.canonico(raw).contains("travou"))) return solucao;
  String t0=Normalizador.canonico(raw);
  if(t0.startsWith("como se fala ")||t0.startsWith("diccao de "))
   return Diccao.explicar(raw.substring(raw.indexOf(' ',raw.indexOf(' ')+1)+1).trim());
  if(t0.equals("ocorridos")||t0.equals("relatorio")) return ocorridos.relatorio();
  if(t0.startsWith("analogia de ")) return Analogia.comparar(raw.substring(12).trim());
  if(t0.equals("memoria")) return memoriaLonga.resumo();
  if(t0.equals("funcoes")||t0.equals("comandos")) return Funcoes.listar();
  if(t0.equals("tecnologia")||t0.contains("qual tecnologia")) return Tecnologia.descrever();
  if(t0.contains("como voce pensa")||t0.contains("como vc pensa")) return Inteligencia.explicarPensamento(raw);
  if(t0.startsWith("descreve ")||t0.startsWith("descricao de "))
   return Descricoes.descrever(raw.substring(raw.indexOf(' ')+1).trim());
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
  String doQna=qna.responder(raw);
  if(doQna!=null)return doQna;
  // Eco de frase aprendida só com semelhança alta: limiar baixo devolvia
  // frase solta da conversa como se fosse resposta, que é o erro chato.
  String parecida=tfidf.maisParecido(raw,0.65);
  if(parecida!=null)return parecida;
  return null;}
 public String consultaPesquisa(String raw){
  String follow=contexto.consultaFollowUp(raw);
  if(follow!=null)return follow;
  if(Intencao.classificar(raw)==Intencao.Tipo.CONVERSA
     &&Normalizador.tokens(raw).size()<2)return null;
  return raw;}}
