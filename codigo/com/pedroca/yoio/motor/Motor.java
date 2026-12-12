package com.pedroca.yoio.motor;
import java.util.*;
/** YIO-1: junta as peças. Regra, memória e pesquisa — sem IA. */
public final class Motor{
 public final Dicionario dicionario=new Dicionario();
 { DicionarioDados.carregar(dicionario); }
 public final Markov markov=new Markov();
 public final Montador montador=new Montador();

 public final Tfidf tfidf=new Tfidf();
 public final Contexto contexto=new Contexto();
 public final MemoriaLonga memoriaLonga=new MemoriaLonga();
 public final MemoriaPersistente memoria=new MemoriaPersistente();
 public final Qna qna=new Qna();
 public final ContextoLongo contextoLongo=new ContextoLongo();
 public final EstadoDialogo estado=new EstadoDialogo();
 public final Correcao correcao=new Correcao();
 public final Estilo estilo=new Estilo();
 public final Ocorridos ocorridos=new Ocorridos();
 private final List<String>gostos=new ArrayList<String>();
 public void aprenderGosto(String gosto){if(gosto!=null&&gosto.trim().length()>0)gostos.add(gosto.trim());}
 public void aprenderFrase(String frase){markov.aprender(frase);
  // Fato pessoal e memoria, nao material de montagem ("meu nome e X"
  // viraria verso torto): corpus do montador so recebe conversa/pesquisa.
  String cf=Normalizador.canonico(frase);
  if(!cf.startsWith("meu nome")&&!cf.startsWith("me chamo")
   &&!cf.startsWith("moro em")&&!cf.startsWith("gosto de")
   &&!cf.startsWith("nao gosto de"))montador.aprender(frase);tfidf.adicionar(frase);memoria.lembrarFrase(frase);memoriaLonga.lembrarFrase(frase);memoriaLonga.extrairFato(frase);contextoLongo.observar(frase);estado.observar(frase);}
 /** Par ensinado (conversa/correção/pesquisa confirmada) pro QnA responder depois. */
 public void aprenderPar(String pergunta,String resposta){qna.ensinar(pergunta,resposta);montador.aprender(resposta);}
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
  String montado=montarPedido(raw);if(montado!=null)return montado;
  String reacao=ReacaoCurta.responder(raw);if(reacao!=null)return reacao;
  Sentimento.Tom tom=Sentimento.ler(raw);
  if(tom!=Sentimento.Tom.NEUTRO)return Sentimento.responder(tom);
  String escolha=Escolha.escolher(raw,gostos);if(escolha!=null)return escolha;
  String t=Normalizador.canonico(raw);
  if(t.startsWith("significado de ")){
   String exp=dicionario.explicar(t.substring(15).trim());
   if(exp!=null)return exp;}
  String doFato=memoriaLonga.responderFato(raw);
  if(doFato!=null){contextoLongo.observarResposta(doFato);return doFato;}
  String doQna=qna.responder(raw);
  if(doQna!=null)return doQna;
  // Opiniao/conversa sem fonte confiante: monta com Markov/Montador
  // do corpus/dicionario/memoria em vez de null. Fato nao entra aqui:
  // quem/quando/onde/quantos continua null = pesquisar, sem inventar.
  if(ehOpiniao(raw)){String opiniao=montarOpiniao(raw);if(opiniao!=null)return opiniao;}
  // Eco de frase aprendida só com semelhança alta: limiar baixo devolvia
  // frase solta da conversa como se fosse resposta, que é o erro chato.
  String parecida=tfidf.maisParecido(raw,0.65);
  if(parecida!=null)return parecida;
  return null;}
 /** Pedido de montar (poema/texto/frase): gera, nunca resposta pronta. */
 public String montarPedido(String raw){
  String t=Normalizador.canonico(raw);
  boolean pede=t.startsWith("faz ")||t.startsWith("monta ")||t.startsWith("escreve ")
   ||t.startsWith("cria ")||t.contains("monta um")||t.contains("faz um");
  if(!pede)return null;
  String tema=null;int i=t.indexOf(" sobre ");
  if(i>=0)tema=t.substring(i+7).trim();
  if(tema==null){
   java.util.regex.Matcher md=java.util.regex.Pattern
    .compile("(?:poema|historia|conto) de ([a-z0-9 ]+)$").matcher(t);
   if(md.find())tema=md.group(1).trim();}
  if(tema==null||tema.length()==0){
   String assunto=contextoLongo.assunto();
   tema=assunto!=null&&assunto.length()>0?assunto:(gostos.isEmpty()?null:gostos.get(0));}
  if(t.contains("poema")||t.contains("verso"))return montarPoema(tema);
  if(t.contains("historia")||t.contains("conto"))return montarHistoria(tema);
  if(t.contains("texto")||t.contains("frase")){
   int n=10;
   java.util.regex.Matcher m=java.util.regex.Pattern.compile("(\\d+)\\s*palavras").matcher(t);
   if(m.find())n=Integer.parseInt(m.group(1));
   if(t.contains("frase")&&!t.contains("palavras"))n=8;
   return montarTexto(tema,n);}
  return null;}
 /** Pesquisa cortando palavras: fonte vira corpus pra montar depois. */
 public int aprenderPesquisa(String texto){return montador.aprenderTexto(texto);}
 /** Palavras do dicionario que puxam o tema (significado + categoria). */
 private java.util.List<String>extrasDoTema(String tema){
  java.util.List<String>extras=new ArrayList<String>();
  if(tema==null)return extras;
  for(String w:Montador.palavras(tema)){
   Dicionario.Verbete v=dicionario.buscar(w);
   if(v!=null){extras.add(v.significado);
    for(String outra:dicionario.palavras()){
     Dicionario.Verbete o=dicionario.buscar(outra);
     if(o!=null&&o.categoria!=null&&o.categoria.equals(v.categoria))extras.add(outra);}}}
  return extras;}
 /** Monta texto novo de N palavras sobre o tema; null = nao da sem copiar. */
 public String montarTexto(String tema,int palavras){
  String g=montador.gerar(tema,palavras,extrasDoTema(tema));
  return g==null?null:Character.toUpperCase(g.charAt(0))+g.substring(1)+".";}
 /** Monta poema novo sobre o tema, verso a verso; null = corpus fraco. */
 /** Historia montada: 3 frases novas distintas sobre o tema. */
 public String montarHistoria(String tema){
  java.util.List<String>frases=montarVariacoes(tema,12,3);
  if(frases.isEmpty())return null;
  StringBuilder sb=new StringBuilder();
  for(String f:frases){if(sb.length()>0)sb.append(' ');
   sb.append(Character.toUpperCase(f.charAt(0))).append(f.substring(1)).append('.');}
  return sb.toString();}
 public java.util.List<String>montarVariacoes(String tema,int palavras,int quantas){
  return montador.gerarVariacoes(tema,palavras,quantas,extrasDoTema(tema));}
 public String montarPoema(String tema){
  String g=montador.gerarPoema(tema,4,6,extrasDoTema(tema));
  if(g==null)return null;
  StringBuilder sb=new StringBuilder();
  for(String linha:g.split("\n")){
   if(sb.length()>0)sb.append('\n');
   sb.append(Character.toUpperCase(linha.charAt(0))).append(linha.substring(1));}
  return sb.toString();}
 /** Pergunta de opiniao/conversa ("voce acha que ia e bom"): nao e
  * fato pra pesquisar nem resposta pronta — e montagem. Identidade
  * ("voce e ia/humano") e fato (quem/quando/onde/quantos) ficam fora. */
 public static boolean ehOpiniao(String raw){
  if(raw==null)return false;
  String t=Normalizador.canonico(raw);
  if(t.matches("^(quem|quando|onde|quantos|quantas|significado de)\\b.*"))return false;
  if(t.matches(".*\\bvoce e (uma )?(ia|humano|humana|pessoa|chatgpt|gemini|claude)\\b.*"))return false;
  return t.matches(".*\\b(voce|vc) (acha|pensa|acredita|prefere|curte)\\b.*")
   ||t.matches(".*\\bvoce gosta de\\b.*")
   ||t.matches(".*\\bo que (voce|vc) (acha|pensa)\\b.*")
   ||t.matches(".*\\b(na sua opiniao|sua opiniao|qual sua opiniao)\\b.*")
   ||t.matches(".*\\bacha que\\b.*\\b(bom|ruim|legal|chato|certo|errado|melhor|pior)\\b.*");}
 /** Tema da opiniao: palavra de conteudo que sobra sem o gatilho. */
 private String temaOpiniao(String raw){
  java.util.Set<String>fora=new java.util.HashSet<String>(java.util.Arrays.asList(
   "voce","vc","acha","pensa","acredita","prefere","curte","gosta","que","o","a","e",
   "de","do","da","em","na","no","sua","seu","opiniao","qual","sobre","isso","ai"));
  StringBuilder sb=new StringBuilder();
  for(String w:Normalizador.canonico(raw).split(" "))
   if(w.length()>0&&!fora.contains(w)){if(sb.length()>0)sb.append(' ');sb.append(w);}
  if(sb.length()>0)return sb.toString();
  String assunto=contextoLongo.assunto();
  return assunto!=null&&assunto.length()>0?assunto:(gostos.isEmpty()?null:gostos.get(0));}
 /** Opiniao montada palavra por palavra; null so se corpus nao der. */
 /** Dicionario vira corpus (palavra+significado): opiniao monta
  * mesmo sem conversa/pesquisa antes. Idempotente: aprender dedupa. */
 public void semearDicionario(){
  for(String palavra:dicionario.palavras()){
   Dicionario.Verbete v=dicionario.buscar(palavra);
   if(v==null)continue;
   if(v.exemplo!=null&&v.exemplo.length()>0){montador.aprender(v.exemplo);markov.aprender(v.exemplo);}
   if(v.significado!=null&&v.significado.length()>0){
    montador.aprender(palavra+" "+v.significado);
    markov.aprender(palavra+" "+v.significado);}}}
 public String montarOpiniao(String raw){
  semearDicionario();
  String tema=temaOpiniao(raw);
  String g=montarTexto(tema,12);
  if(g==null)g=montarTexto(tema,10);
  if(g==null&&tema!=null&&tema.contains(" "))
   g=montarTexto(tema.substring(0,tema.indexOf(' ')),10);
  if(g==null){String assunto=contextoLongo.assunto();
   if(assunto!=null&&assunto.length()>0)g=montarTexto(assunto,10);}
  return g;}
 public String consultaPesquisa(String raw){
  if(ehOpiniao(raw))return null; // opiniao monta, nao pesquisa
  Intencao.Tipo tipo=Intencao.classificar(raw);
  if(tipo==Intencao.Tipo.PESSOAL)return null;
  String resolvida=estado.resolverPronome(raw);
  if(!resolvida.equals(raw)&&!Normalizador.canonico(resolvida).equals(Normalizador.canonico(raw)))
   return resolvida;
  String follow=contextoLongo.expandirFollowUp(raw);
  if(follow!=null)return follow;
  follow=contexto.consultaFollowUp(raw);
  if(follow!=null)return follow;
  if(tipo==Intencao.Tipo.CONVERSA&&Normalizador.tokens(raw).size()<2)return null;
  return raw;}
 /** Consulta pronta pra pesquisa: follow-up resolvido + expansao. */
 public String consultaExpandida(String raw){
  String base=consultaPesquisa(raw);
  return base==null?null:Expansao.expandir(base);}
 /** YIO-2: qual fonte responderia, com confianca e motivo (pra estudar escolha). */
 public Decisao.Escolha decidir(String raw){
  double correcao=this.correcao.corrigir(raw)!=null?1.0:0;
  double memoriaNota=memoriaLonga.responderFato(raw)!=null?0.95:0;
  String t=Normalizador.canonico(raw);
  double dic=0;
  if(t.startsWith("significado de ")&&dicionario.explicar(t.substring(15).trim())!=null)dic=0.9;
  return Decisao.decidir(correcao,memoriaNota,dic,qna.melhorNota(raw));}}
