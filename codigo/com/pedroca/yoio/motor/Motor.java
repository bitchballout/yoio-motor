package com.pedroca.yoio.motor;
import java.util.*;
/** YIO-2: junta as peças. Regra, memória e pesquisa — sem IA. */
public final class Motor{
 public final Dicionario dicionario=new Dicionario();
 { DicionarioDados.carregar(dicionario); }
 public final Markov markov=new Markov();
 public final Montador montador=new Montador();

 public final Tfidf tfidf=new Tfidf();
 public final Bm25 bm25=new Bm25();
 public final Hmm hmm=new Hmm();
 public final Contexto contexto=new Contexto();
 public final MemoriaLonga memoriaLonga=new MemoriaLonga();
 public final MemoriaPersistente memoria=new MemoriaPersistente();
 public final Qna qna=new Qna();
 public final ContextoLongo contextoLongo=new ContextoLongo();
 public final EstadoDialogo estado=new EstadoDialogo();
 public final Correcao correcao=new Correcao();
 public final Blocos blocos=new Blocos();
 public final PosOpenNlp pos=new PosOpenNlp(); // 12.3 OpenNLP POS
 public final PalavrasPtBr palavrasPtBr=new PalavrasPtBr();
 public final Estilo estilo=new Estilo();
 public final Ocorridos ocorridos=new Ocorridos();
 private final List<String>gostos=new ArrayList<String>();
 // 12.2: ultimas 2 respostas do bot pro reranking penalizar repeticao
 private final List<String>ultimasRespostas=new ArrayList<String>();
 /** Tema quente + entidade da sessao (vies 3x e reranking +3). */
 public java.util.List<String>temaEntidadeSessao(){
  java.util.List<String>out=new ArrayList<String>();
  String quente=contextoLongo.assunto();
  if(quente!=null&&quente.length()>0)out.add(quente);
  for(String a:contextoLongo.assuntos(3))if(!out.contains(a))out.add(a);
  if(estado.entidade()!=null&&estado.entidade().length()>0
   &&!out.contains(estado.entidade()))out.add(estado.entidade());
  return out;}
 /** Ultimas 2 respostas: lista propria + turnos "b:" do contexto. */
 public java.util.List<String>ultimasDuasRespostas(){
  java.util.List<String>out=new ArrayList<String>(ultimasRespostas);
  if(out.size()<2){
   java.util.List<String>turnos=contextoLongo.turnos();
   for(int i=turnos.size()-1;i>=0&&out.size()<2;i--)
    if(turnos.get(i).startsWith("b: ")){
     String r=turnos.get(i).substring(3);
     if(!out.contains(r))out.add(0,r);}}
  while(out.size()>2)out.remove(0);
  return out;}
 private void aplicarViesSessao(){
  java.util.List<String>vies=temaEntidadeSessao();
  montador.definirViesTema(vies);
  if(markovifyCache!=null)markovifyCache.definirViesTema(vies);}
 public void aprenderGosto(String gosto){
  if(gosto==null||gosto.trim().length()==0)return;
  String g=gosto.trim(), chave=Normalizador.canonico(g);
  for(String x:gostos)if(Normalizador.canonico(x).equals(chave))return;
  gostos.add(g);while(gostos.size()>200)gostos.remove(0);}
 public List<String> gostos(){return new ArrayList<String>(gostos);}
 /** 12.4 apagar gosto tambem da lista da sessao. */
 public boolean esquecerGostoSessao(String valor){
  if(valor==null)return false;
  String c=Normalizador.canonico(valor);boolean tirou=false;
  java.util.Iterator<String> it=gostos.iterator();
  while(it.hasNext())if(Normalizador.canonico(it.next()).equals(c)){
   it.remove();tirou=true;}
  return tirou;}
 public void limparUltimasRespostas(){ultimasRespostas.clear();}
 public void aprenderFrase(String frase){markov.aprender(frase);
  // Fato pessoal e memoria, nao material de montagem ("meu nome e X"
  // viraria verso torto): corpus do montador so recebe conversa/pesquisa.
  String cf=Normalizador.canonico(frase);
  if(!cf.startsWith("meu nome")&&!cf.startsWith("me chamo")
   &&!cf.startsWith("moro em")&&!cf.startsWith("gosto de")
   &&!cf.startsWith("nao gosto de"))montador.aprender(frase);tfidf.adicionar(frase);bm25.adicionar(frase);
  hmm.aprender(blocos.analisar(frase,"conversa",null,null,dicionario,null).palavras);memoria.lembrarFrase(frase);memoriaLonga.lembrarFrase(frase);memoriaLonga.extrairFato(frase);contextoLongo.observar(frase);estado.observar(frase);blocos.aprender(frase,dicionario);}
 /** Par ensinado (conversa/correção/pesquisa confirmada) pro QnA responder depois. */
 public void aprenderPar(String pergunta,String resposta){
  qna.ensinar(pergunta,resposta);montador.aprender(resposta);
  String tema=estado.entidade()!=null?estado.entidade():contextoLongo.assunto();
  if(tema!=null&&tema.length()>0)contexto.lembrar(tema,resposta);}
 /** Resposta do bot entra no contexto (peso menor) e aquece o tema. */
 public void aprenderResposta(String resposta){
  if(resposta==null||resposta.trim().length()==0)return;
  ultimasRespostas.add(resposta.trim());
  while(ultimasRespostas.size()>2)ultimasRespostas.remove(0);
  contextoLongo.observarResposta(resposta);
  String quente=contextoLongo.assunto();
  if(quente.length()>0)estado.definirTema(quente);}
 /** Entidade vinda do app (topico exato da pesquisa/nome minusculo). */
 public void definirEntidade(String entidade){estado.definirEntidade(entidade);}
 /** Contexto+slot+fatos viram texto unico pra persistir no app. */
 public String serializarContexto(){
  return contextoLongo.serializar()+estado.serializar()+memoriaLonga.serializar()+blocos.serializar();}
 public void desserializarContexto(String dados){
  if(dados==null||dados.length()==0)return;
  contextoLongo.desserializar(dados);
  estado.desserializar(dados);
  memoriaLonga.desserializar(dados);
  blocos.desserializar(dados);
  for(String g:memoriaLonga.gostos())aprenderGosto(g);}
 public void esquecerGostos(){
  gostos.clear();memoriaLonga.esquecer("gostos");memoriaLonga.esquecer("nao_gostos");}
 /** Esquece conversa/fatos/pares; dicionario e corpus de montagem ficam. */
 public void esquecerContextoMemoria(){
  qna.limpar();contextoLongo.limpar();estado.limpar();
  contexto.limpar();memoriaLonga.limpar();gostos.clear();blocos.limparAprendido();}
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
  if(t0.contains("blocos")||t0.contains("tabu")
   ||t0.contains("como voce entendeu")||t0.contains("como vc entendeu"))
   return analisarBlocos(raw);
  if(t0.equals("funcoes")||t0.equals("comandos")) return Funcoes.listar();
  if(t0.startsWith("!leitura")||t0.startsWith("leitura ")){
   String alvo=raw.replaceFirst("(?i)^!?leitura\\s*","");
   if(alvo.trim().length()==0)alvo="eu nao dormi nada hoje";
   return Leitura.ler(alvo).descrever()
    +"\nrota: "+classificarFrase(alvo).rota;}
  if(t0.equals("radical")||t0.startsWith("radical ")){
   String alvo=raw.replaceFirst("(?i)^!?radical\\s+(de\\s+)?","").trim();
   if(alvo.length()==0)alvo="cantoras";
   StringBuilder sb=new StringBuilder("radical (stemming, sem IA):");
   for(String w:Normalizador.tokens(alvo))
    sb.append("\n").append(w).append(" -> ").append(Radical.radical(w));
   return sb.toString();}
  if(t0.equals("tfidf")||t0.startsWith("tfidf ")){
   String alvo=raw.replaceFirst("(?i)^!tfidf\\s*","").trim();
   if(alvo.length()==0)return "manda !tfidf <frase> que eu mostro as frases guardadas mais parecidas (TF-IDF + radical + bigrama, sem IA)";
   java.util.List<String>top=tfidf.ranking(alvo,3);
   if(top.isEmpty())return "nenhuma frase guardada parecida com isso ainda";
   StringBuilder sb=new StringBuilder("mais parecidas (TF-IDF):");
   for(String f:top)sb.append("\n• ").append(f);
   return sb.toString();}
  if(t0.equals("bayes")||t0.startsWith("bayes ")){
   String alvo=raw.replaceFirst("(?i)^!bayes\\s*","").trim();
   if(alvo.length()==0)alvo="quem ganhou o jogo ontem";
   NaiveBayes nb=NaiveBayes.rotas();
   java.util.Map<String,Double>post=nb.probabilidades(alvo);
   StringBuilder sb=new StringBuilder("naive bayes (sem IA):");
   for(java.util.Map.Entry<String,Double>e:post.entrySet())
    sb.append("\n").append(e.getKey()).append(": ")
     .append(Math.round(e.getValue()*100)).append("%");
   java.util.List<String>porque=nb.explicar(alvo,4);
   if(!porque.isEmpty())sb.append("\nempurraram: ")
    .append(String.join(", ",porque));
   sb.append("\nrota final: ").append(classificarFrase(alvo).rota);
   return sb.toString();}
  if(t0.equals("hmm")||t0.startsWith("hmm ")){
   String alvo=raw.replaceFirst("(?i)^!hmm\\s*","").trim();
   if(alvo.length()==0)alvo="eu sou kawaiizinho fofinho";
   Hmm.Etiquetas et=hmm.etiquetar(alvo);
   return "hmm + viterbi (sem IA):\n"+et.descrever()
    +"\nlog da sequencia: "+String.format(Locale.US,"%.2f",et.logProbabilidade)
    +" · treinado em "+hmm.frasesTreinadas()+" frases";}
  if(t0.equals("bm25")||t0.startsWith("bm25 ")){
   String alvo=raw.replaceFirst("(?i)^!bm25\\s*","").trim();
   if(alvo.length()==0)return "manda !bm25 <frase> que eu mostro as frases guardadas mais relevantes (BM25, sem IA)";
   java.util.List<Integer>ordem=bm25.ranquear(alvo);
   if(ordem.isEmpty())return "nenhuma frase guardada relevante pra isso ainda";
   StringBuilder sb=new StringBuilder("mais relevantes (BM25):");
   for(int i=0;i<ordem.size()&&i<3;i++){
    int idx=ordem.get(i);
    sb.append("\n• ").append(bm25.ranking(alvo,3).get(i))
     .append(" (").append(String.format(Locale.US,"%.2f",bm25.nota(alvo,idx)))
     .append(")");}
   return sb.toString();}
  if(t0.equals("corrige")||t0.startsWith("corrige ")){
   String alvo=raw.replaceFirst("(?i)^!corrige\\s*","").trim();
   if(alvo.length()==0)alvo="kawaiiznho";
   StringBuilder sb=new StringBuilder("corretor (Levenshtein + Jaro-Winkler na Trie, sem IA):");
   for(String w:Normalizador.tokens(alvo)){
    String c=corrigirPalavra(w);
    sb.append("\n").append(w).append(" -> ").append(c);
    if(!c.equals(w))sb.append(" (distancia ").append(Corretor.distancia(w,c))
     .append(", semelhanca ")
     .append(Math.round(Corretor.jaroWinkler(w,c)*100)).append("%)");
    else sb.append(" (sem correcao segura)");}
   return sb.toString();}
  if(t0.equals("prefixo")||t0.startsWith("prefixo ")){
   String alvo=raw.replaceFirst("(?i)^!prefixo\\s*","").trim();
   if(alvo.length()==0)alvo="kawa";
   if(palavrasPtBr.tamanho()==0)
    return "dicionario ainda carregando, tenta de novo ja ja";
   java.util.List<String>completa=palavrasPtBr.prefixo(alvo,12);
   if(completa.isEmpty())
    return "nenhuma palavra do dicionario comeca com \""+alvo+"\"";
   return "prefixo na Trie ("+palavrasPtBr.tamanho()+" palavras, "
    +palavrasPtBr.nos()+" nos):\n"+String.join(", ",completa);}
  if(t0.equals("resumo")||t0.startsWith("resumo ")){
   String alvo=raw.replaceFirst("(?i)^!resumo\\s*","").trim();
   if(alvo.length()<80)
    return "manda !resumo <texto grande> que eu extraio as frases centrais (TextRank + MMR, sem IA)";
   java.util.List<String>chaves=Resumo.palavrasChave(alvo,5);
   return "resumo (TextRank + MMR, sem IA):\n"+Resumo.resumir(alvo,2)
    +(chaves.isEmpty()?"":"\npalavras-chave: "+String.join(", ",chaves));}
  if(t0.equals("pos")||t0.startsWith("pos ")){
   String alvo=raw.replaceFirst("(?i)^!pos\\s*","").trim();
   if(alvo.length()==0)alvo="eu dormi nada hoje e a musica nova tocou";
   return pos.descrever(alvo);}
  if(t0.equals("tecnologia")||t0.contains("qual tecnologia")) return Tecnologia.descrever();
  if(t0.contains("como voce pensa")||t0.contains("como vc pensa")) return Inteligencia.explicarPensamento(raw);
  if(t0.startsWith("descreve ")||t0.startsWith("descricao de "))
   return Descricoes.descrever(raw.substring(raw.indexOf(' ')+1).trim());
  String corrigida=correcao.corrigir(raw);
  if(corrigida!=null) return corrigida;
  String montado=montarPedido(raw);if(montado!=null)return montado;
  String concordancia=Concordancia.responder(raw);
  if(concordancia!=null)return concordancia;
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
  if(ehOpiniao(raw)){String opiniao=montarOpiniao(raw);
   if(opiniao!=null)return opiniao;
   String porBlocos=montarComBlocos(temaOpiniao(raw),"opiniao");
   if(porBlocos!=null)return porBlocos;}
  // Eco de frase aprendida só com semelhança alta: limiar baixo devolvia
  // frase solta da conversa como se fosse resposta, que é o erro chato.
  String parecida=tfidf.maisParecido(raw,0.65);
  if(parecida!=null)return parecida;
  // BM25 com radical/bigrama pega o que o cosseno deixou passar
  // (flexao diferente, frase curta e direta). Limiar alto pra nao
  // devolver frase solta como resposta.
  String relevante=bm25.maisRelevante(raw,0.45);
  if(relevante!=null
   &&!Normalizador.canonico(relevante).equals(Normalizador.canonico(raw)))
   return relevante;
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
 public int aprenderPesquisa(String texto){
  blocos.aprenderTexto(texto,dicionario);
  return montador.aprenderTexto(texto);}
 /** 10.8 tabu de blocos: mostra como ele entendeu a frase —
  * bloco de intencao, bloco de memoria e cada palavra com sua
  * classe encaixando (ou nao) na seguinte, tipo Scratch. */
 public String analisarBlocos(String raw){
  String frase=raw==null?"":raw.trim();
  String t=Normalizador.canonico(frase);
  for(String prefixo:new String[]{"!blocos ","blocos ","tabu ",
   "mostra os blocos ","como voce entendeu ","como vc entendeu "})
   if(t.startsWith(prefixo)){frase=frase.substring(prefixo.length()).trim();break;}
  if(Normalizador.canonico(frase).equals("blocos")
   ||Normalizador.canonico(frase).equals("tabu")
   ||frase.length()==0){
   java.util.List<String>turnos=contextoLongo.turnos();
   frase=turnos.isEmpty()?"eu dormi nada hoje":turnos.get(turnos.size()-1)
    .replaceFirst("^[ub]:","").trim();}
  java.util.List<String>memoriaBlocos=new ArrayList<String>();
  String assunto=contextoLongo.assunto();
  if(assunto!=null&&assunto.length()>0)memoriaBlocos.add("tema: "+assunto);
  if(estado.entidade()!=null)memoriaBlocos.add("entidade: "+estado.entidade());
  if(!memoriaLonga.gostos().isEmpty())
   memoriaBlocos.add("gosto: "+memoriaLonga.gostos().get(0));
  String intencao=ehOpiniao(frase)?"opiniao"
   :Intencao.classificar(frase).name().toLowerCase(Locale.US);
  String rota=classificarFrase(frase).rota.name().toLowerCase(Locale.US);
  Blocos.Quadro quadro=blocos.analisar(frase,intencao,rota,
   memoriaBlocos,dicionario,null);
  // HMM/Viterbi olha a frase inteira: bloco desconhecido ganha a
  // classe que o contexto torna mais provavel
  Hmm.Etiquetas etiquetas=hmm.etiquetar(frase);
  if(etiquetas.blocos.size()==quadro.palavras.size())
   for(int i=0;i<quadro.palavras.size();i++){
    Blocos.Bloco b=quadro.palavras.get(i);
    Blocos.Classe tag=etiquetas.blocos.get(i).classe;
    if(b.classe==Blocos.Classe.DESCONHECIDA
     &&tag!=Blocos.Classe.DESCONHECIDA)
     quadro.palavras.set(i,new Blocos.Bloco(b.palavra,tag,"hmm"));}
  // 12.4: POS OpenNLP com normalizacao pre-POS (vc/pq/tb/tava)
  // preenche bloco que o tabu/HMM nao soube classificar. A frase
  // original nao muda: so a analise usa a forma expandida.
  if(pos.pronto()){
   java.util.List<Blocos.Classe> classesPos=pos.classesDaFrase(frase);
   if(classesPos!=null&&classesPos.size()==quadro.palavras.size())
    for(int i=0;i<quadro.palavras.size();i++){
     Blocos.Bloco b=quadro.palavras.get(i);
     Blocos.Classe cp=classesPos.get(i);
     if(b.classe==Blocos.Classe.DESCONHECIDA
      &&cp!=Blocos.Classe.DESCONHECIDA)
      quadro.palavras.set(i,new Blocos.Bloco(b.palavra,cp,"pos"));}}
  return quadro.descrever()
   +"\nhmm/viterbi: "+etiquetas.descrever();}
 /** 10.8 gerar encaixando blocos palavra/classe/intencao/memoria. */
 public String montarComBlocos(String tema,String intencao){
  String temaFinal=tema;
  if(temaFinal==null||temaFinal.trim().length()==0){
   String assunto=contextoLongo.assunto();
   temaFinal=assunto!=null&&assunto.length()>0?assunto
    :(gostos.isEmpty()?null:gostos.get(0));}
  java.util.List<String>todosGostos=new ArrayList<String>(gostos);
  todosGostos.addAll(memoriaLonga.gostos());
  double nota=temaFinal==null?0:notaOpiniao(temaFinal);
  // 12.2: 5 candidatas dos blocos, reranking escolhe a melhor
  java.util.List<String>candidatas=new ArrayList<String>();
  for(int i=0;i<20&&candidatas.size()<5;i++){
   String g=blocos.gerar(temaFinal,intencao,todosGostos,nota);
   if(g!=null&&!candidatas.contains(g))candidatas.add(g);}
  if(candidatas.isEmpty())return null;
  java.util.List<String>vies=new ArrayList<String>(temaEntidadeSessao());
  if(temaFinal!=null&&!vies.contains(temaFinal))vies.add(temaFinal);
  return Reranking.escolher(candidatas,vies,ultimasDuasRespostas(),
   blocos,dicionario);}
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
  aplicarViesSessao(); // 12.2: tema quente/entidade pesa 3x
  // 12.2: 5 candidatas do Montador, reranking escolhe a melhor
  java.util.List<String>candidatas=montador.gerarVariacoes(
   tema,palavras,5,extrasDoTema(tema));
  if(candidatas.isEmpty()){
   String g=montador.gerar(tema,palavras,extrasDoTema(tema));
   return g==null?null:Character.toUpperCase(g.charAt(0))+g.substring(1)+".";}
  java.util.List<String>vies=new ArrayList<String>(temaEntidadeSessao());
  if(tema!=null&&!vies.contains(tema))vies.add(tema);
  String g=Reranking.escolher(candidatas,vies,ultimasDuasRespostas(),
   blocos,dicionario);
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
   "de","do","da","em","na","no","sua","seu","opiniao","qual","sobre","isso","ai",
   // a avaliacao nao e tema: ela sai da montagem, nao da pergunta
   "bom","ruim","legal","chato","certo","errado","melhor","pior","boa","ma"));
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
 // Palavras de avaliacao que ele conhece: a nota da opiniao sai de
 // quanto elas andam junto do tema no corpus/dicionario/gostos.
 private static final java.util.Set<String>POSITIVAS=new java.util.HashSet<String>(
  java.util.Arrays.asList("bom","boa","legal","ajuda","combina","guarda","sentido",
   "bonito","divo","amo","adoro","gosto","curto","melhor","certo","brilha","nova"));
 private static final java.util.Set<String>NEGATIVAS=new java.util.HashSet<String>(
  java.util.Arrays.asList("ruim","chato","quebra","confunde","odeio","pior","errado",
   "trava","travou","travamento","atraso","erro","sumir","vergonha","medo","estraga"));
 /** Nota do tema: positivo = puxa pra bom, negativo = pra ruim.
  * Corpus (tema junto de palavra boa/ruim), dicionario (significado
  * do tema) e gostos aprendidos. Nada de avaliacao fixa por tema. */
 public double notaOpiniao(String tema){
  if(tema==null)return 0;
  java.util.List<String>palavrasTema=Montador.palavras(tema);
  double nota=1.5*(montador.contarJunto(palavrasTema,POSITIVAS)
   -montador.contarJunto(palavrasTema,NEGATIVAS));
  for(String w:palavrasTema){
   Dicionario.Verbete v=dicionario.buscar(w);
   if(v!=null&&v.significado!=null)
    for(String s:Montador.palavras(v.significado)){
     if(POSITIVAS.contains(s))nota+=0.8;
     if(NEGATIVAS.contains(s))nota-=0.8;}}
  for(String g:gostos)if(tema.contains(Normalizador.canonico(g)))nota+=3;
  for(String g:memoriaLonga.gostos())
   if(tema.contains(Normalizador.canonico(g)))nota+=3;
  return nota;}
 /** Opiniao montada falando se acha bom ou ruim: monta a versao
  * "bom" e a versao "ruim" com Markov/Montador e fica com a que
  * o corpus sustenta melhor (nota do tema + fluencia/novidade da
  * montagem). A avaliacao aparece dentro da frase montada e varia
  * com o que ele aprendeu — nao e resposta pronta ensaiada. */
 public String montarOpiniao(String raw){
  semearDicionario();
  String tema=temaOpiniao(raw);
  if(tema==null||tema.length()==0){
   String assunto=contextoLongo.assunto();
   tema=assunto!=null&&assunto.length()>0?assunto:(gostos.isEmpty()?null:gostos.get(0));}
  if(tema!=null&&tema.length()>0){
   double nota=notaOpiniao(tema);
   String melhor=null;double melhorNota=-1e9;
   for(String avaliacao:new String[]{"bom","ruim"}){
    java.util.List<String>extras=new ArrayList<String>(extrasDoTema(tema));
    Dicionario.Verbete v=dicionario.buscar(avaliacao);
    if(v!=null&&v.significado!=null)extras.add(v.significado);
    extras.add(avaliacao);
    // Tema e avaliacao juntos na frase: opiniao sobre ia tem que
    // falar de ia e de bom/ruim, nao so montar frase solta.
    String temaCurto=tema.contains(" ")?tema.substring(0,tema.indexOf(' ')):tema;
    java.util.List<String>obrigatorias=java.util.Arrays.asList(avaliacao,temaCurto);
    String g=null;
    for(int rodada=0;rodada<8&&g==null;rodada++)
     for(int tam:new int[]{12,11,13,10,14}){
      g=montador.gerarCom(tema,tam,extras,obrigatorias);
      if(g!=null)break;}
    if(g==null)
     g=montador.gerarCom(temaCurto,12,extras,obrigatorias);
    if(g==null)continue;
    aplicarViesSessao();
    double notaCandidato=montador.fluencia(g)*2.0+montador.novidade(g)
     +montador.juncoes(g)*0.2+(avaliacao.equals("bom")?nota:-nota)
     // 12.2: reranking (+3 tema, +2 encaixe, -4 repeticao) na nota
     +Reranking.pontuar(g,temaEntidadeSessao(),ultimasDuasRespostas(),
       blocos,dicionario);
    if(notaCandidato>melhorNota){melhorNota=notaCandidato;melhor=g;}}
   if(melhor!=null)
    return Character.toUpperCase(melhor.charAt(0))+melhor.substring(1)+".";}
  String g=montarTexto(tema,12);
  if(g==null)g=montarTexto(tema,10);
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
  // Sem entidade no slot, pronome ainda pode apontar pro tema quente
  String tPron=Normalizador.canonico(raw);
  if(tPron.matches(".*\\b(ela|ele|dela|dele|isso|disso|nisso)\\b.*")
     &&contextoLongo.assunto().length()>0){
   String tema=java.util.regex.Matcher.quoteReplacement(contextoLongo.assunto());
   String trocada=tPron.replaceAll("\\b(dela|dele|disso|nisso)\\b","de "+tema)
    .replaceAll("\\b(ela|ele|isso)\\b",tema);
   if(!trocada.equals(tPron))return trocada;}
  String follow=contextoLongo.expandirFollowUp(raw);
  if(follow!=null)return follow;
  follow=contexto.consultaFollowUp(raw);
  if(follow!=null)return follow;
  if(tipo==Intencao.Tipo.CONVERSA&&Normalizador.tokens(raw).size()<2)return null;
  // 10.6: frase pessoal/conversa ou palavra desconhecida nao vira
  // pesquisa web generica — conversa monta, palavra vai ao Wikcionario.
  ClassificadorFrase.Resultado rota=classificarFrase(raw);
  // So bloqueia com sinal de conversa: frase-tema sem verbo pessoal
  // ("musica da cantora") continua sendo consulta de pesquisa.
  if(rota.rota!=ClassificadorFrase.Rota.PESQUISAR&&rota.pontosConversa>0)
   return null;
  return raw;}
 /** 10.6: identifica a frase — pesquisar, conversar ou palavra
  * desconhecida (Wikcionário primeiro, Markov depois). Conhecida =
  * dicionário privado ou vocabulário aprendido do Montador. */
 public ClassificadorFrase.Resultado classificarFrase(String raw){
  return ClassificadorFrase.classificar(raw,new ClassificadorFrase.Conhece(){
   public boolean conhece(String palavra){
    return dicionario.buscar(palavra)!=null||montador.conhece(palavra)
     ||palavrasPtBr.conhece(palavra);}},
   new ClassificadorFrase.Corrige(){
    public String corrigir(String palavra){return corrigirPalavra(palavra);}});}
 /** 11.5: correção de digitação — Trie do dicionário gigante
  * primeiro, dicionário privado/gíria depois. Sem correção
  * segura, devolve a palavra como veio. */
 public String corrigirPalavra(String palavra){
  String p=Normalizador.canonico(palavra);
  if(p.length()==0)return p;
  String daTrie=palavrasPtBr.corrigir(p);
  if(!daTrie.equals(p))return daTrie;
  java.util.Set<String>vocab=new java.util.HashSet<String>(dicionario.palavras());
  vocab.addAll(java.util.Arrays.asList("kawaiizinho","kawaiizinha","fofinho",
   "fofinha","hyperpop","kawaii","lore","vibe","crush","yoio"));
  return Corretor.corrigir(p,vocab);}
 /** Sentido pesquisado no Wikcionário vira aprendizado: entra no
  * dicionário privado e no corpus, pro Markov usar depois. */
 public void aprenderSentido(String palavra,String definicao){
  if(palavra==null||definicao==null)return;
  String p=palavra.trim(),d=definicao.trim();
  if(p.length()==0||d.length()==0)return;
  dicionario.ensinar(p,d,"wikcionario","");
  montador.aprender(p+" "+d);
  markov.aprender(p+" "+d);}
 private Markovify markovifyCache=null;private int markovifyCorpus=-1;
 /** 10.7 Markovify estilo local (sem API): cadeia state_size=2 do
  * corpus do Montador, make_sentence com rejeição por overlap.
  * Com tema, tenta começar pela palavra do tema. */
 public String montarMarkovify(String tema){
  semearDicionario();
  int n=montador.tamanhoCorpus();
  if(markovifyCache==null||markovifyCorpus!=n){
   Markovify mk=new Markovify(2);
   for(String frase:montador.frasesCorpus())mk.aprender(frase);
   markovifyCache=mk;markovifyCorpus=n;}
  aplicarViesSessao(); // 12.2: vies 3x tema quente/entidade
  // 12.2: 5 candidatas do Markovify (backoff incluso), reranking
  java.util.List<String>candidatas=new ArrayList<String>();
  for(int i=0;i<12&&candidatas.size()<5;i++){
   String g=null;
   if(tema!=null&&tema.trim().length()>0)
    g=markovifyCache.makeSentenceWithStart(tema.trim().split(" ")[0],30);
   if(g==null)g=markovifyCache.makeSentence(40,0.5,8,5,16);
   if(g==null)g=markovifyCache.makeShortSentence(140);
   if(g!=null&&!candidatas.contains(g))candidatas.add(g);}
  if(candidatas.isEmpty())return null;
  java.util.List<String>vies=new ArrayList<String>(temaEntidadeSessao());
  if(tema!=null&&!vies.contains(tema))vies.add(tema);
  return Reranking.escolher(candidatas,vies,ultimasDuasRespostas(),
   blocos,dicionario);}
 /** Depois de aprender o sentido, Markov gera texto com a palavra. */
 public String montarComPalavra(String palavra){
  if(palavra==null||palavra.trim().length()==0)return null;
  semearDicionario(); // corpus do dicionario sustenta a montagem
  String g=montarTexto(palavra.trim(),12);
  if(g==null)g=montarTexto(palavra.trim(),10);
  if(g==null){
   java.util.List<String>v=montarVariacoes(palavra.trim(),10,1);
   if(!v.isEmpty())g=Character.toUpperCase(v.get(0).charAt(0))
    +v.get(0).substring(1)+".";}
  return g;}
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
