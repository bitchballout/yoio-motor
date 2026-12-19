package com.pedroca.yoio.motor;
import java.util.*;
/** YIO-3: junta as peças. Regra, memória e pesquisa — sem IA.
 * 13.0: pipeline ideia (Relacoes) -> esqueleto (GramaticaPCFG)
 * -> escrita (MarkovBidirecional + RealizadorPt) -> filtro
 * (Tabu de Blocos + anti-repeticao), com variantes da mesma ideia. */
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
 // YIO-3 (13.0): grafo de relacoes, Markov bidirecional e variantes
 public final Relacoes relacoes=new Relacoes();
 public final MarkovBidirecional bidirecional=new MarkovBidirecional();
 public final Variantes variantes=new Variantes(relacoes,bidirecional);
 // 13.8: gerador proprio em camadas (ideia->esqueleto->palavras
 // ->filtro->aprendizado), gera sozinho sem resposta pronta
 public final Gerador gerador=new Gerador(this);
 public PalavrasPtBr palavrasPtBr=new PalavrasPtBr();
 public final Estilo estilo=new Estilo();
 public final Ocorridos ocorridos=new Ocorridos();
 private final List<String>gostos=new ArrayList<String>();
 // 12.2: ultimas 2 respostas do bot pro reranking penalizar repeticao
 private final List<String>ultimasRespostas=new ArrayList<String>();
 // 12.5: roda as variantes de acolhimento/saudacao entre turnos
 private int variacaoConversa=0;
 // 13.9: a ultima resposta nasceu no Gerador (conversa sem
 // comando) ou foi rota exata (negacao, identidade, memoria,
 // dor, comando, pesquisa)? Prova/teste leem daqui.
 private boolean ultimaGerada=false;
 private String ultimaRota="exata";
 public boolean ultimaRespostaGerada(){return ultimaGerada;}
 public String ultimaRota(){return ultimaRota;}
 private String marcarGerada(String rota,String texto){
  if(texto!=null){ultimaGerada=true;ultimaRota=rota;}
  return texto;}
 // 13.1: variante DE MODELO (Leve/Normal/Max). Padrao Normal:
 // quem ja usava continua igual ate escolher outra.
 private VarianteModelo variante=VarianteModelo.NORMAL;
 // 13.5: lingua da conta (app define); negacao de pedido
 // externo sai na lingua do pedido, esta desempata.
 private String idioma="pt";
 public void definirIdioma(String i){if(i!=null&&i.length()>0)idioma=i;}
 public String idioma(){return idioma;}
 public VarianteModelo variante(){return variante;}
 public void definirVariante(VarianteModelo v){
  if(v!=null)variante=v;}
 public void definirVariante(String id){
  variante=VarianteModelo.de(id);}
 // 13.2: memoria FTS5 como contexto (app liga o BancoLocal)
 private BuscaLocal.Fonte fonteMemoria=null;
 public void definirFonteMemoria(BuscaLocal.Fonte f){fonteMemoria=f;}
 public BuscaLocal.Fonte fonteMemoria(){return fonteMemoria;}
 /** Tema quente + entidade da sessao (vies 3x e reranking +3). */
 public java.util.List<String>temaEntidadeSessao(){
  java.util.List<String>out=new ArrayList<String>();
  String quente=contextoLongo.assunto();
  if(quente!=null&&quente.length()>0)out.add(quente);
  for(String a:contextoLongo.assuntos(variante.temasContexto))if(!out.contains(a))out.add(a);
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
  markov.definirViesTema(vies); // 13.8 Markov no tema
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
 public void aprenderFrase(String frase){
  // 12.5 anti-eco: pergunta da pessoa e memoria/contexto, nao
  // material de montagem nem de busca local. Era assim que
  // "o que voce faz?" voltava como resposta e "capital" vazava
  // pra opiniao seguinte.
  boolean pergunta=frase!=null&&frase.trim().endsWith("?");
  if(!pergunta)markov.aprenderPeso(frase,2); // 13.8 conversa treina o Markov
  // Fato pessoal e memoria, nao material de montagem ("meu nome e X"
  // viraria verso torto): corpus do montador so recebe conversa/pesquisa.
  String cf=Normalizador.canonico(frase);
  if(!pergunta&&!cf.startsWith("meu nome")&&!cf.startsWith("me chamo")
   &&!cf.startsWith("moro em")&&!cf.startsWith("gosto de")
   &&!cf.startsWith("nao gosto de"))montador.aprender(frase);
  if(!pergunta){tfidf.adicionar(frase);bm25.adicionar(frase);
   relacoes.aprender(frase);bidirecional.aprender(frase);}
  hmm.aprender(blocos.analisar(frase,"conversa",null,null,dicionario,null).palavras);memoria.lembrarFrase(frase);memoriaLonga.lembrarFrase(frase);memoriaLonga.extrairFato(frase);contextoLongo.observar(frase);estado.observar(frase);blocos.aprender(frase,dicionario);}
 /** 13.20 arena: aprendizado leve em lote (900 personas x turnos
  * nao pode travar o aparelho): Markov, montador, relacoes e
  * bidirecional aprendem palavra/estrutura; memoria/HMM/blocos
  * ficam pra conversa de verdade com a pessoa. */
 public void aprenderArena(String frase){
  if(frase==null||frase.trim().length()==0)return;
  markov.aprenderPeso(frase,1);
  montador.aprender(frase);
  relacoes.aprender(frase);
  bidirecional.aprender(frase);}
 /** Par ensinado (conversa/correção/pesquisa confirmada) pro QnA responder depois. */
 public void aprenderPar(String pergunta,String resposta){
  qna.ensinar(pergunta,resposta);montador.aprender(resposta);
  String tema=estado.entidade()!=null?estado.entidade():contextoLongo.assunto();
  if(tema!=null&&tema.length()>0)contexto.lembrar(tema,resposta);}
 /** Resposta do bot entra no contexto (peso menor) e aquece o tema. */
 public void aprenderResposta(String resposta){
  if(resposta==null||resposta.trim().length()==0)return;
  ultimasRespostas.add(resposta.trim());
  gerador.registrarMolde(resposta);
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
  ultimaGerada=false;ultimaRota="exata";
  estilo.observar(raw);
  if(correcao.ensinar(raw)) return "corrigido. não erro isso de novo.";
  String perigo=Perigo.guiar(raw);
  if(perigo!=null){ ocorridos.registrar(raw); return perigo; }
  // 13.5: pedido de acao externa/conta dos outros ("use meu
  // eBay e compre", "controle minha loja") nega na lingua do
  // pedido: voce tem maos pra fazer isso. Pesquisa e
  // recomendacao sem conta nao entram aqui.
  String maos=Maos.responder(raw,idioma,variacaoConversa);
  if(maos!=null){variacaoConversa++;return maos;}
  String solucao=Solucoes.resolver(raw);
  if(solucao!=null&&(Normalizador.canonico(raw).contains("problema")
      ||Normalizador.canonico(raw).contains("solucao")
      ||Normalizador.canonico(raw).contains("sem wifi")
      ||Normalizador.canonico(raw).contains("travou"))) return solucao;
  String t0=Normalizador.canonico(raw);
  String trad=traduzirPedido(raw);if(trad!=null)return trad;
  if(t0.startsWith("como se fala ")||t0.startsWith("diccao de "))
   return Diccao.explicar(raw.substring(raw.indexOf(' ',raw.indexOf(' ')+1)+1).trim());
  if(t0.equals("ocorridos")||t0.equals("relatorio")) return ocorridos.relatorio();
  if(t0.startsWith("analogia de ")) return Analogia.comparar(raw.substring(12).trim());
  if(t0.equals("memoria")) return memoriaLonga.resumo();
  if(t0.equals("modelo")||t0.startsWith("modelo ")){
   String alvo=raw.replaceFirst("(?i)^!?modelo\\s*","").trim();
   if(alvo.length()==0)
    return "modelo atual: "+variante.nome+" — "+variante.descricao
     +"\n"+variante.listaComAtual()
     +"\ntroca com !modelo leve, !modelo normal ou !modelo max"
     +" (ou nas Configurações). Trocar não apaga memória nem conta.";
   VarianteModelo nova=VarianteModelo.de(alvo);
   definirVariante(nova);
   return "pronto, agora tô no "+nova.nome+" 🐰 "+nova.descricao
    +". Memória e conta continuam as mesmas.";}
  if(t0.equals("arena")||t0.equals("personas")){ // 13.20 arena 900 personas
   return Arena.prova(this);}
  if(t0.equals("treino")){ // 13.3 numeros reais do treino
   int novas=Treino.aplicar(this);
   return "treino do motor (regras, sem IA): "+Treino.totalFrases()
    +" frases do dia a dia, "+Treino.totalPalavras()
    +" palavras, "+relacoes.tamanho()+" temas com relacao, corpus com "
    +montador.tamanhoCorpus()+" frases"
    +(novas>0?" (+"+novas+" agora)":"")
    +". Vocabulario do gerador: "
    +palavrasPtBr.vocabularioGerador()
    +" palavras ensinadas por classe (objeto "
    +palavrasPtBr.objetosGerador()+", qualidade "
    +palavrasPtBr.qualidadesGerador()+", verbo "
    +palavrasPtBr.verbosGerador()
    +"). Isso alimenta a montagem, nao e resposta pronta.";}
  if(t0.equals("gera")||t0.startsWith("gera ")){
   // 13.8 prova do gerador: frases montadas na hora + placar
   String tema=raw.replaceFirst("(?i)^!?gera\\s+(de\\s+|sobre\\s+)?","").trim();
   Gerador.Resultado r=gerador.gerar(
    tema.length()==0?null:tema,variante.variantesFrase);
   if(r.frases.isEmpty())return "nao encaixou gerar sobre \""
    +(tema.length()==0?"isso":tema)
    +"\" ainda — conversa comigo sobre isso que eu aprendo material.";
   StringBuilder sb=new StringBuilder("gerando sozinho sobre "
    +r.tema+(r.relacao==null?"":" (ideia: "+r.tema+" -> "+r.relacao+")")
    +", montado na hora, sem frase pronta:");
   for(String f:r.frases)
    sb.append("\n- ").append(Character.toUpperCase(f.charAt(0)))
     .append(f.substring(1)).append(".");
   sb.append("\n").append(r.placar());
   sb.append("\n").append(gerador.placarSessao());
   return sb.toString();}
  if(t0.startsWith("variantes")){ // canonico tira o "!": !variantes cafe
   String tema=raw.replaceFirst("(?i)^!?variantes\\s+(de\\s+)?","").trim();
   if(tema.length()==0)tema="cafe";
   java.util.List<String>vs=variantesDe(tema,variante.variantesFrase);
   if(vs.isEmpty())return "ainda nao tenho relacao aprendida pra \""
    +tema+"\" — conversa comigo sobre isso que eu aprendo a ligacao.";
   StringBuilder sb=new StringBuilder("ideia: "
    +Normalizador.canonico(tema)+" -> "
    +relacoes.descobrir(tema).get(0)+"\nvariantes (YIO-3):");
   for(String v:vs)sb.append("\n- ").append(v);
   return sb.toString();}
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
  // 13.14 texto longo: pega o texto todo antes de qualquer
  // rota exata de um assunto so (acolhimento, identidade,
  // concordancia, opiniao de um tema). Comando, perigo e
  // negacao externa ja passaram acima.
  String textoLongo=responderTextoLongo(raw);
  if(textoLongo!=null)return textoLongo;
  // 13.2 pessoa normal no caminho principal do motor (antes so
  // a camada do app salvava): identidade, dor, jogo, memoria.
  String identidade=identidade(raw);if(identidade!=null)return identidade;
  String dor=dor(raw);if(dor!=null)return dor;
  if(t0.contains("jogo da velha"))
   return "jogo da velha, bora 🐰 tu é o X e começa, eu sou o O. "
    +"É só tocar na casa livre 👆";
  String daMemoria=perguntarMemoria(raw);
  if(daMemoria!=null)return daMemoria;
  if(Conta.tentaTrocarNome(raw)){
   String nome=Conta.extrairTrocaNome(raw);
   if(nome!=null){memoriaLonga.lembrarFato("nome",nome);
    return "pronto, "+nome+" 🐰✨ guardei teu nome.";}}
  if(t0.matches(".*\\bonde eu moro\\b.*")
    &&memoriaLonga.fato("cidade")==null
    &&memoriaLonga.responderFato(raw)==null)
   return "isso tu ainda não me contou 🐰 me fala onde tu mora que eu guardo.";
  if(t0.matches("^(obrigad[oa]|valeu|brigad[oa])[.! ]*$"))
   return "por nada 🐰 fico por aqui.";
  if(t0.matches(".*\\b(tchau|ate logo|ate mais|fui)\\b.*")
    &&t0.split(" ").length<=5)
   return "tchau 🐰 até logo, cuide-se.";
  if(t0.contains("to cagando")||t0.contains("estou cagando")
    ||t0.contains("tô cagando"))
   return "kkkk vai lá 🐰 eu espero aqui, sem pressa.";
  if(t0.contains("criar uma lore")||t0.contains("criando uma lore"))
   return "lore nova? conta aí 🐰 quem é o personagem e o que ele apronta?";
  // 13.4: gosto dito vira confirmacao (antes caia em null)
  String tg=Normalizador.canonico(raw);
  java.util.regex.Matcher mg=java.util.regex.Pattern
   .compile("^(?:eu )?(?:gosto|amo|adoro|curto) de (.+)$").matcher(tg);
  if(mg.find()){String gosto=mg.group(1).trim();
   aprenderGosto(gosto);memoriaLonga.extrairFato("gosto de "+gosto);
   return "anotado 🐰 tu gosta de "+gosto+", guardei.";}
  // 13.4: pronome + avaliacao ("ela e boa ne") opina sobre o
  // assunto/gosto quente em vez de null
  if(tg.matches("^(ela|ele|isso) e (boa|bom|legal|ruim)( ne)?$")){
   String assunto=gostos.isEmpty()?(memoriaLonga.gostos().isEmpty()?null
     :memoriaLonga.gostos().get(0)):gostos.get(0);
   if(assunto==null||assunto.length()==0)assunto=contextoLongo.assunto();
   if(assunto!=null)return montarOpiniao("o que voce acha de "+assunto+"?");}
  // corretor no caminho principal: palavra torta com correcao
  // segura vira confirmacao curta, nao pesquisa generica
  boolean factual=t0.matches("^(quem|quando|onde|qual|quais|quantos|quantas|cade)\\b.*");
  // 13.11 corretor nao rouba conversa longa: em frase de
  // assunto ("meu cachorro aprendeu um truque novo") palavra
  // desconhecida e tema pra aprender, nao erro pra confirmar.
  boolean fraseCurta=Normalizador.tokens(raw).size()<=5;
  for(String w:factual||!fraseCurta?java.util.Collections.<String>emptyList():Normalizador.tokens(raw)){
   String c=corrigirPalavra(w);
   if(!c.equals(Normalizador.canonico(w))&&w.length()>3
     &&!c.startsWith(Normalizador.canonico(w))
     &&dicionario.buscar(Normalizador.canonico(w))==null
     &&!palavrasPtBr.conhece(Normalizador.canonico(w))
     &&blocos.analisar(w,"conversa",null,null,dicionario,null)
       .palavras.get(0).classe==Blocos.Classe.DESCONHECIDA)
    return "vc quis dizer "+c+"? 🐰 entendi assim — me conta mais.";}
  String montado=montarPedido(raw);
  if(montado!=null)return ultimaGerada?montado
   :marcarGerada("gerador-montagem",montado);
  String concordancia=Concordancia.responder(raw);
  if(concordancia!=null)return concordancia;
  String reacao=ReacaoCurta.responder(raw);if(reacao!=null)return reacao;
  // 12.5/13.2: acolhimento antes da saudacao ("boa noite, estou
  // cansado" acolhe, nao so cumprimenta)
  String acolhimento=ehTextoLongo(raw)?null
   :Acolhimento.responder(raw,variacaoConversa);
  if(acolhimento!=null){variacaoConversa++;return acolhimento;}
  String saudacao=saudacao(raw);if(saudacao!=null)return saudacao;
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
  if(doQna!=null&&!ehEco(doQna,raw))return doQna;
  // Opiniao/conversa sem fonte confiante: monta com Markov/Montador
  // do corpus/dicionario/memoria em vez de null. Fato nao entra aqui:
  // quem/quando/onde/quantos continua null = pesquisar, sem inventar.
  buscarContextoMemoria(raw); // 13.2 FTS5 aquece tema/relacoes
  if(ehOpiniao(raw)){String opiniao=montarOpiniao(raw);
   if(opiniao!=null)return opiniao;
   String porBlocos=montarComBlocos(temaOpiniao(raw),"opiniao");
   if(porBlocos!=null)return porBlocos;}
  // 13.9: conversa aberta sem comando gera texto sozinho pelo
  // Gerador em camadas (ideia->esqueleto->palavras->filtro),
  // em vez de null/pesquisa ou eco de frase aprendida. Fato e
  // recomendacao/pesquisa continuam fora: null = pesquisar.
  String conversa=conversaGerada(raw);
  if(conversa!=null)return conversa;
  // Eco de frase aprendida só com semelhança alta: limiar baixo devolvia
  // frase solta da conversa como se fosse resposta, que é o erro chato.
  String parecida=tfidf.maisParecido(raw,0.65);
  if(parecida!=null&&!ehEco(parecida,raw))return parecida;
  // BM25 com radical/bigrama pega o que o cosseno deixou passar
  // (flexao diferente, frase curta e direta). Limiar alto pra nao
  // devolver frase solta como resposta.
  String relevante=bm25.maisRelevante(raw,0.45);
  if(relevante!=null&&!ehEco(relevante,raw))
   return relevante;
  return null;}
 /** 13.11 temas da conversa presos: substantivo de conteudo
  * (objeto/sujeito/entidade dos blocos+POS) vence qualidade e
  * verbo — "cachorro aprendeu truque novo" e cachorro/truque,
  * nao "novo" (que fugia pra videogame novo). Qualidade
  * generica (novo/boa/bom/dificil) nunca vira tema se ha
  * substantivo na frase. Devolve [tema, ancora] ranqueados. */
 public java.util.List<String> temasConversa(String raw){
  java.util.Set<String>fora=new java.util.HashSet<String>(
   java.util.Arrays.asList("eu","vc","voce","a","o","as","os","um",
    "uma","de","do","da","em","no","na","que","e","to","tou","estou",
    "ta","tava","hj","hoje","ontem","amanha","muito","mais","bem",
    "mal","so","ja","pra","pro","com","sem","meu","minha","seu","sua",
    "isso","esse","essa","foi","era","ser","ter","quero","queria",
    "acho","pensando","pensar","falar","conta","me","te","ai","ne",
    "todo","toda","dia","vez","coisa","gente","ainda","agora","depois",
    "antes","quando","onde","como","porque","pq","tambem","tb",
    "ajuda","deixa","guarda","fica","rende","combina","faz","vai",
    "vem","traz","leva","pede","merece","parece","continua",
    "novo","nova","novos","novas","bom","boa","bons","boas","ruim",
    "grande","pequeno","pequena","dificil","facil","bonito","bonita",
    "legal","chato","chata","puxado","puxada","calmo","calma",
    "azul","verde","vermelho","vermelha","preto","preta","branco",
    "branca","amarelo","amarela","todo","toda","muita","muito",
    "bastante","pouco","pouca","outro","outra","mesmo","mesma",
    "primeiro","primeira","ultimo","ultima","certo","certa",
    "para","nas","nos","pelo","pela","sobre","entre","ate",
    "desde","contra","adoro","gosta","gosto","acha","comi",
    "comprei","aprendeu","atrasou","cresceu","caiu","ficou",
    "joga","fez","estava","dormiu","tocar","aprender","viajar","fugiu","mudou","perdeu","perdi","plantei","plantou","comprou","aprendeu","atrasou","caiu","choveu","acordou","chegou",
    "andar","tomar","comer"));
  Blocos.Quadro q=analisarComPos(raw,"conversa",null,null);
  java.util.Map<String,Blocos.Classe>classe=
   new java.util.HashMap<String,Blocos.Classe>();
  for(Blocos.Bloco b:q.palavras)classe.put(b.palavra,b.classe);
  final java.util.Map<String,Integer>peso=
   new java.util.HashMap<String,Integer>();
  java.util.List<String>candidatas=new java.util.ArrayList<String>();
  int posicao=0;String anterior="";
  for(String w:Normalizador.canonico(raw).split(" ")){
   posicao++;
   String antes=anterior;anterior=w;
   if(w.length()<3||fora.contains(w)||peso.containsKey(w))continue;
   Blocos.Classe c=classe.get(w);
   int p=0;
   if(c==Blocos.Classe.OBJETO||c==Blocos.Classe.SUJEITO
     ||c==Blocos.Classe.ENTIDADE||c==Blocos.Classe.LUGAR
     ||ehNomeProsa(w))p+=100;
   else if(c==Blocos.Classe.DESCONHECIDA)p+=40;
   else if(c==Blocos.Classe.QUALIDADE)p-=80;
   else if(c==Blocos.Classe.VERBO)p-=80;
   else if(c!=null)p-=80;
   // "meu cachorro", "uma pizza": possessivo/artigo antes
   // denuncia substantivo de conteudo mesmo sem POS conhecer
   // (HMM chama cachorro de NEGACAO e celular de VERBO).
   boolean possessivo=antes.matches("meu|minha|seu|sua|nosso|nossa");
   if(possessivo)p+=200;
   if(antes.matches("o|a|os|as|um|uma|uns|umas|do|da|no|na|em|de|pelo|pela|perto|dentro|fora"))p+=35;
   // infinitivo solto e acao, nao assunto (tomar cafe -> cafe)
   if(!possessivo&&w.matches(".*(ar|er|ir)$")&&w.length()>=5)p-=45;
   // sufixo de qualidade denuncia mesmo sem POS
   if(w.matches(".*(oso|osa|ivo|iva|ado|ada|ido|ida)$"))p-=30;
   // verbo flexionado comum nao e tema
   if(w.matches(".*(ou|eu|iu|ava|ando|endo|indo)$")
     &&c==Blocos.Classe.VERBO)p-=30;
   p+=Math.min(relacoes.descobrir(w).size(),5);
   p+=(dicionario.buscar(w)!=null?2:0)+Math.min(w.length(),10)/2;
   p-=posicao*4; // primeiro substantivo costuma ser o assunto
   peso.put(w,p);candidatas.add(w);}
  java.util.Collections.sort(candidatas,
   new java.util.Comparator<String>(){
    public int compare(String a,String b){
     return peso.get(b)-peso.get(a);}});
  java.util.List<String>temas=new java.util.ArrayList<String>();
  for(String w:candidatas){
   // ancora/tema so palavra de conteudo com peso positivo:
   // verbo flexionado nao vira segundo assunto da frase.
   if(peso.get(w)<30&&!temas.isEmpty())continue;
   String tema=w;
   if(tema.startsWith("chov"))tema="chuva";
   else if(tema.startsWith("dorm"))tema="sono";
   else if(tema.startsWith("estud"))tema="estudar";
   if(!temas.contains(tema))temas.add(tema);
   if(temas.size()>=3)break;}
  return temas;}

 // ---------- 13.14: texto longo, pega o texto todo ----------
 /** Mensagem longa de conversa: muitos tokens e varios
  * assuntos. Curta continua nas rotas exatas de sempre. */
 public boolean ehTextoLongo(String raw){
  if(raw==null)return false;
  String t=Normalizador.canonico(raw);
  if(t.length()==0||raw.trim().startsWith("!"))return false;
  int tokens=Normalizador.tokens(raw).size();
  if(tokens<18)return false;
  return segmentosTextoLongo(raw).size()>=3||tokens>=28;}
 /** Oracoes/assuntos da mensagem: virgula, ponto, depois,
  * entao, mas, porque e "e sobre/ou se/e o que" separam. */
 public java.util.List<String> segmentosTextoLongo(String raw){
  java.util.List<String>out=new ArrayList<String>();
  if(raw==null)return out;
  String t=Normalizador.semAcento(raw).toLowerCase(Locale.US)
   .replaceAll("[,;.!?\\n]+","|")
   .replaceAll("\\b(depois|entao|mas|porque)\\b","|")
   .replaceAll("\\be sobre\\b","|sobre")
   .replaceAll("\\bou se\\b","|se")
   .replaceAll("\\be o que\\b","|o que")
   .replaceAll("[^a-z0-9| ]"," ")
   .replaceAll("\\s+"," ");
  for(String parte:t.split("\\|")){
   String seg=Normalizador.canonico(parte);
   if(seg.split(" ").length>=2)out.add(seg);}
  return out;}
 private static final java.util.Set<String>FORA_TEXTO_LONGO=
  new java.util.HashSet<String>(java.util.Arrays.asList(
   "acordei","tomei","fui","voltei","fiquei","conversei","faria",
   "acha","tudo","isso","lugar","correndo","dele","dela","gente",
   "jogar","cedo","bem","muito","hoje","ontem","amanha","depois",
   "antes","agora","ainda","tambem","quando","onde","como","porque",
   "voce","vc","eu","meu","minha","seu","sua","com","sem","para",
   "pra","pro","que","foi","era","estava","estou","tava","quero",
   "queria","acho","pensando","falar","conta","sobre","entre",
   "outro","outra","mesmo","mesma","novo","nova","bom","boa",
   "ruim","dificil","facil","grande","pequeno","pequena","legal",
   "puxado","puxada","calmo","calma","todo","toda","dia","vez",
   "coisa","aqui","ali","mais","menos","so","ja","ne","ai",
   "ela","ele","assim","perto","seco","seca","molhado","molhada",
   "baguncado","baguncada","devo","faco","andar","comi","fiz",
   "fazer","jogar","tomar","comer","dormir","acordar","estudar",
   "trabalhar","chegar","voltar","ficar","pensar","falar"));
 /** Assuntos principais de cada parte, na ordem do texto,
  * sem duplicata: substantivo de conteudo de cada oracao. */
 public java.util.List<String> assuntosTextoLongo(String raw){
  java.util.List<String>assuntos=new ArrayList<String>();
  for(String seg:segmentosTextoLongo(raw)){
   java.util.List<String>daParte=new ArrayList<String>();
   // palavra de conteudo conhecida na ordem em que aparece
   for(String w:Normalizador.canonico(seg).split(" ")){
    String tema=normalizarAssuntoLongo(w);
    if(tema!=null&&(NOME_PROSA.contains(tema)
      ||palavrasPtBr.ehObjetoGerador(tema))
      &&!daParte.contains(tema))daParte.add(tema);}
   for(String w:temasConversa(seg)){
    String tema=normalizarAssuntoLongo(w);
    if(tema!=null&&!daParte.contains(tema))daParte.add(tema);}
   int limite=Math.min(daParte.size(),4);
   for(int i=0;i<limite;i++)
    if(!assuntos.contains(daParte.get(i)))
     assuntos.add(daParte.get(i));}
  // acolhimento/dor sao assunto do texto, mesmo sendo qualidade
  String tudo=Normalizador.canonico(raw);
  if(tudo.matches(".*\\bcansad[oa]s?\\b.*")
    &&!assuntos.contains("cansado"))assuntos.add("cansado");
  if(tudo.matches(".*\\b(triste|tristes|chorando)\\b.*")
    &&!assuntos.contains("triste"))assuntos.add("triste");
  if(tudo.matches(".*\\b(dor|machuquei|machucou)\\b.*")
    &&!assuntos.contains("dor"))assuntos.add("dor");
  return assuntos;}
 private String normalizarAssuntoLongo(String w){
  if(w==null||w.length()<3||FORA_TEXTO_LONGO.contains(w))return null;
  if(w.startsWith("chov"))return "chuva";
  if(w.startsWith("cansad")||w.startsWith("exausta")
    ||w.startsWith("exausto"))return "cansado";
  if(w.startsWith("dorm"))return "sono";
  if(w.startsWith("estud"))return "estudar";
  if(w.matches(".*(ando|endo|indo)$"))return null;
  if(w.matches(".*(ei|ou|eu|iu|ava|avam|amos|emos|aram|eram|iram|aste|este|iste)$")
    &&!NOME_PROSA.contains(w))return null;
  if(VERBO_AMBIGUO_PROSA.contains(w)
    &&!NOME_PROSA.contains(w))return null;
  if(ehQualidadeProsa(w)&&!w.equals("cansado"))return null;
  if(VERBO_CONJUGADO_COMUM.contains(w))return null;
  return w;}
 /** Resposta de texto longo: cobre pelo menos 3 assuntos de
  * partes diferentes + a pergunta final, em prosa, sem
  * poema e sem molde repetido. Acolhimento/dor viram um dos
  * assuntos, nao a resposta inteira. Null se nao e longo. */
 public String responderTextoLongo(String raw){
  if(!ehTextoLongo(raw))return null;
  String t=Normalizador.canonico(raw);
  // fato puro sem narrativa continua pesquisa, sem inventar
  if(t.matches("^(quem|quando|onde|qual|quais|quantos|quantas|cade)\\b.*")
    &&segmentosTextoLongo(raw).size()<4)return null;
  java.util.List<String>assuntos=assuntosTextoLongo(raw);
  if(assuntos.size()<3)return null;
  // memoria/contexto: todos os assuntos aquecem, nao so um
  contextoLongo.observarAssuntos(assuntos);
  for(String seg:segmentosTextoLongo(raw))relacoes.aprender(seg);
  estado.definirTema(assuntos.get(assuntos.size()-1));
  memoriaLonga.lembrarFrase(raw);
  // escolha espalhada pelo texto: comeco, meio e fim
  java.util.List<String>escolhidos=new ArrayList<String>();
  int n=assuntos.size();
  // dois assuntos de cada terco: comeco, meio e fim do texto
  for(int terco=0;terco<3;terco++){
   int ini=(terco*n)/3,fim=((terco+1)*n)/3,pegou=0;
   for(int pos=ini;pos<fim&&pegou<2;pos++){
    String a=assuntos.get(pos);
    if(a.equals("cansado")||a.equals("triste")||a.equals("dor"))
     continue;
    if(!escolhidos.contains(a)){escolhidos.add(a);pegou++;}}}
  // cansaço/dor entram na cobertura, sem sequestrar
  for(String especial:new String[]{"cansado","dor","sono","triste"})
   if(assuntos.contains(especial)&&!escolhidos.contains(especial)){
    if(escolhidos.size()>=6)escolhidos.set(4,especial);
    else escolhidos.add(especial);}
  while(escolhidos.size()<3)
   for(String a:assuntos)
    if(!escolhidos.contains(a)){escolhidos.add(a);break;}
  String a=escolhidos.get(0),b=escolhidos.get(1),
   c=escolhidos.get(2);
  String d=escolhidos.size()>3?escolhidos.get(3):c;
  String e=escolhidos.size()>4?escolhidos.get(4):d;
  String f=escolhidos.size()>5?escolhidos.get(5):e;
  int molde=Math.floorMod((raw+"|"+variacaoConversa).hashCode(),4);
  variacaoConversa++;
  StringBuilder sb=new StringBuilder();
  switch(molde){
   case 0:
    sb.append("Peguei o texto todo, não só um pedaço: ")
     .append(a).append(" e ").append(b)
     .append(" ficaram comigo logo de cara. ");
    sb.append("Também entrou ").append(c).append(" com ")
     .append(d).append(", porque isso muda o peso do resto. ");
    sb.append("E ").append(e).append(" junto de ").append(f)
     .append(" eu guardei aqui pra gente continuar sem perder o fio. ");
    break;
   case 1:
    sb.append("Li até o fim: ").append(a).append(", ")
     .append(b).append(" e ").append(c)
     .append(" eu acompanhei na ordem que tu contou. ");
    sb.append("Depois ainda veio ").append(d).append(" com ")
     .append(e).append(", então não vou resumir teu dia numa palavra só. ");
    sb.append(f).append(" também ficou guardado no assunto. ");
    break;
   case 2:
    sb.append("Não foi só ").append(a).append(": teve ")
     .append(b).append(", teve ").append(c)
     .append(" e teve ").append(d).append(" no caminho. ");
    sb.append(e).append(" com ").append(f)
     .append(" fechou a parte que eu precisava guardar. ");
    break;
   default:
    sb.append("Acompanhei o caminho inteiro, de ").append(a)
     .append(" até ").append(f).append(", passando por ")
     .append(b).append(" e ").append(c).append(". ");
    sb.append(d).append(" e ").append(e)
     .append(" também entraram na minha memória da conversa. ");
    break;}
  // pergunta final respondida, nao ignorada
  boolean cansado=assuntos.contains("cansado");
  boolean chuvaSol=assuntos.contains("chuva")
   &&assuntos.contains("sol");
  if(t.contains("o que voce faria")||t.contains("no meu lugar")){
   sb.append(t.contains("amanha")||t.contains("manha")
    ?"No teu lugar amanhã de manhã, eu iria com calma"
    :"No teu lugar, eu iria com calma");
   if(cansado)sb.append(", descansaria antes");
   if(chuvaSol)sb.append(" e só sairia pra ")
    .append(assuntos.contains("bola")?"jogar bola":"aproveitar")
    .append(" se o sol aparecesse, porque chuva pede adiar sem culpa");
   sb.append(".");}
  else if(t.contains("estudar primeiro")
    ||t.contains("devo estudar")){
   String alvo=assuntos.contains("historia")?"historia"
    :assuntos.contains("prova")?"prova":f;
   sb.append("Eu começaria por ").append(alvo)
    .append(", com calma, e só depois revisaria o resto.");}
  else if(t.contains("que eu faco")||t.contains("o que eu faco")){
   sb.append("Eu cuidaria de ").append(a)
    .append(" primeiro e deixaria o resto pra depois, sem pressa.");}
  else if(t.contains("o que voce acha")
    ||t.contains("o que vc acha")){
   sb.append("O que eu acho é que foi muita coisa junta, mas deu pra acompanhar o caminho inteiro");
   if(cansado)sb.append(" e esse cansaço merece descanso de verdade");
   sb.append(".");}
  else if(chuvaSol){
   sb.append("Se fizer sol, aproveita; se chover, adia sem culpa");
   if(cansado)sb.append(" e descansa esse cansaço");
   sb.append(".");}
  else if(t.contains("?")){
   sb.append("E a tua pergunta final eu não ignorei: pelo conjunto, eu seguiria com calma e prestando atenção em ")
    .append(f).append(".");}
  else if(cansado){
   sb.append("E esse cansaço aí merece descanso, sem apagar o resto do que tu contou.");}
  if(assuntos.contains("triste"))
   sb.append(" E essa tristeza eu também peguei, não passou batida.");
  if(assuntos.contains("dor"))
   sb.append(" Essa dor eu também não vou ignorar: me conta onde dói e desde quando.");
  String resposta=sb.toString().trim();
  gerador.registrarMolde(resposta);
  return marcarGerada("gerador-texto-longo",resposta);}
 /** 13.9 tema da conversa aberta, agora preso no substantivo. */
 private String temaConversa(String raw){
  java.util.List<String>temas=temasConversa(raw);
  if(!temas.isEmpty())return temas.get(0);
  String assunto=contextoLongo.assunto();
  return assunto!=null&&assunto.length()>0?assunto
   :(gostos.isEmpty()?null:gostos.get(0));}
 /** 13.9 conversa aberta: gera texto sozinho, sem comando.
  * Null quando e fato/pesquisa/recomendacao (app pesquisa com
  * fonte) ou quando o gerador nao encaixa nada coerente. */
 // ---------- 13.12: prosa de conversa, sem cara de poema ----------
 private static final java.util.Set<String>VERBO_CONJUGADO_COMUM=
  new java.util.HashSet<String>(java.util.Arrays.asList(
   "e","esta","estou","ta","sou","era","foi","estava","estavam","cansa","cansou","abana","abanou","evita","evitou","conversa","conversou","aproxima","aproximou","anima","animou","vai","vou","tem","tinha",
   "fica","ficou","parece","continua","anda","segue","precisa","preciso",
   "quero","quer","consigo","consegue","posso","pode","deve","devia",
   "ia","iria","seria","estava","estavam","eram","foram","vamos","vem",
   "veio","teve","ajuda","ajudou","combina","combinou","guarda","guardou",
   "rende","rendeu","pede","pediu","lembra","lembrou","aprende","aprendeu",
   "dorme","dormiu","acorda","acordou","come","comeu","bebe","bebeu",
   "olha","olhou","escuta","escutou","fala","falou","conta","contou",
   "mostra","mostrou","chama","chamou","chega","chegou","volta","voltou",
   "passa","passou","comeca","comecou","termina","terminou","abre","abriu",
   "fecha","fechou","toca","tocou","canta","cantou","danca","joga","jogou",
   "estuda","estudou","trabalha","trabalhou","descansa","descansou",
   "sonha","sonhou","pensa","pensou","sente","sentiu","gosta","ama",
   "curte","acho","acha","sei","sabe","lembro","guardo","ajudo","combino",
   "fico","rendo","peco","aprendo","durmo","acordo","como","bebo","olho",
   "escuto","falo","conto","mostro","chamo","chego","volto","passo",
   "comeco","termino","abro","fecho","toco","canto","danco","jogo",
   "estudo","trabalho","descanso","sonho","penso","sinto","gruda","grudou",
   "prende","prendeu","molha","molhou","esquenta","esquentou","refresca",
   "anima","animou","acalma","acalmou","organiza","organizou","mistura",
   "divide","merece","mereceu","pareceu","continuou","seguiu","andou",
   "resolve","atrapalha","melhora","piora","importa","funciona","vale",
   "muda","mudou","puxa","mexe","segura","empurra","atravessa","respira",
   "aparece","some","deixa","deixou","faz","fez","diz","disse","ve","viu",
   "ouve","ouviu","conhece","conheceu","entende","entendeu","percebe",
   "imagina","acredita","espera","esperou","tenta","tentou","usa","usou",
   "vive","viveu","mora","morou","cresce","cresceu","nasce","nasceu",
   "cai","caiu","corre","correu","anda","andou","sobe","subiu","desce",
   "desceu","entra","entrou","sai","saiu","bate","bateu","quebra","quebrou",
   "ganha","ganhou","perde","perdeu","compra","comprou","vende","vendeu",
   "paga","pagou","recebe","recebeu","manda","mandou","traz","trouxe",
   "leva","levou","pega","pegou","larga","largou","segura","solta","soltou"));
 private static boolean ehInfinitivoProsa(String w){
  return w.length()>3&&(w.endsWith("ar")||w.endsWith("er")
   ||w.endsWith("ir"))&&!w.matches(
   "^(lugar|mar|ar|lar|par|som|cor|flor|amor|calor|valor|motor|"
   +"computador|celular|professor|melhor|maior|menor|pior|senhor)$");}
 private static boolean ehGerundioProsa(String w){
  return w.endsWith("ando")||w.endsWith("endo")||w.endsWith("indo");}
 private static boolean ehParticipioProsa(String w){
  return w.length()>4&&(w.endsWith("ado")||w.endsWith("ada")
   ||w.endsWith("ados")||w.endsWith("adas")||w.endsWith("ido")
   ||w.endsWith("ida")||w.endsWith("idos")||w.endsWith("idas"));}
 boolean ehVerboConjugadoProsa(String w,Blocos.Classe classe){
  if(w==null||w.length()==0)return false;
  if(VERBO_CONJUGADO_COMUM.contains(w))return true;
  if(ehInfinitivoProsa(w)||ehGerundioProsa(w)
   ||ehParticipioProsa(w))return false;
  if(classe==Blocos.Classe.VERBO)return true;
  // forma virtual forte: terminacao de tempo/pessoa + paradigma
  // confirma que a forma existe (falei, falariamos, partissemos)
  if(w.matches(".*(ou|eu|iu|ava|avas|avamos|avam|ia|ias|iamos|iam|"
    +"ei|aste|este|iste|astes|estes|istes|aram|eram|iram|asse|"
    +"esse|isse|asses|esses|isses|assemos|essemos|issemos|aria|"
    +"eria|iria|arias|erias|irias|ariamos|eriamos|iriamos|arei|"
    +"erei|irei|aras|eras|iras|arao|erao|irao|ando|endo|indo)$")
   &&palavrasPtBr.conheceVirtual(w))return true;
  return false;}
 /** Nota de prosa de conversa (0-100): frase completa com
  * sujeito, verbo conjugado e complemento, no maximo 2 oracoes
  * ligadas por e/mas/porque/que/quando, sem qualidade empilhada,
  * sem substantivo empilhado, sem fragmento solto e sem fecho
  * fraco. Lexical de proposito: classe de bloco sem POS erra
  * demais pra decidir sozinha. E o filtro que impede a conversa
  * de soar verso. */
 private static final java.util.Set<String>FUNC_PROSA=
  new java.util.HashSet<String>(java.util.Arrays.asList(
   "o","a","os","as","um","uma","uns","umas","de","do","da","dos",
   "das","em","no","na","nos","nas","com","sem","para","pra","por",
   "pelo","pela","ao","aos","e","mas","porque","pois","que","quando",
   "se","como","ou","entao","ai","meu","minha","seu","sua","esse",
   "essa","este","esta","aquele","aquela","isso","isto","aquilo",
   "eu","tu","voce","vc","ele","ela","nos","voces","eles","elas",
   "gente","me","te","lhe","muito","pouco","bem","mal","ja","ainda",
   "sempre","nunca","hoje","amanha","ontem","agora","depois","antes",
   "cedo","tarde","aqui","ali","la","mais","menos","tao","so",
   "tambem","ne","viu","sabe","olha","tipo","assim","dai","sobre","ate","apos","entre","contra","desde","durante","dele","dela","deles","delas","nisso","nisto","naquilo","nesse","nessa","neste","nesta","naquele","naquela","desse","dessa","deste","desta"));
 private static final java.util.Set<String>QUALIDADE_PROSA=
  new java.util.HashSet<String>(java.util.Arrays.asList(
   "feliz","triste","boa","bom","novo","nova","puxada","puxado",
   "quente","frio","fria","cheirosa","cheiroso","grande","pequeno",
   "pequena","bonita","bonito","curto","curta","longo","longa",
   "leve","forte","fraco","fraca","rapido","rapida","lento","lenta",
   "facil","dificil","importante","estranho","estranha","normal",
   "raro","rara","famoso","famosa","secreto","secreta","cansado",
   "cansada","animado","animada","calmo","calma","bravo","brava",
   "surpreso","surpresa","curioso","curiosa","confuso","confusa",
   "grato","grata","apaixonado","apaixonada","entediado","entediada",
   "preocupado","preocupada","ansioso","ansiosa","sincera","sincero",
   "nenhuma","nenhum","toda","todo","todas","todos","outra","outro",
   "mesma","mesmo","primeira","primeiro","ultima","ultimo","cheia",
   "cheio","vazia","vazio","aberta","aberto","fechada","fechado",
   "pronta","pronto","certa","certo","errada","errado","legal",
   "chata","chato","doida","doido","fofa","fofo","linda","lindo"));
 private boolean ehQualidadeProsa(String w){
  return QUALIDADE_PROSA.contains(w)
   ||palavrasPtBr.ehQualidadeGerador(w);}
 private static final java.util.Set<String>NOME_PROSA=
  new java.util.HashSet<String>(java.util.Arrays.asList(
   "celular","computador","livro","caderno","caneta","bicicleta",
   "carro","onibus","roupa","sapato","mochila","chave","porta",
   "janela","mesa","cadeira","cama","relogio","dinheiro","foto",
   "escola","casa","rua","cidade","bairro","praia","parque","loja",
   "mercado","hospital","biblioteca","cinema","praca","quarto",
   "cozinha","banheiro","sala","quintal","estrada","rio","cachorro",
   "cachorra","gato","gata","truque","pizza","bolo","chuva","mar",
   "sol","lua","vento","arvore","flor","ceu","nuvem","calor","frio",
   "terra","fogo","agua","animal","passaro","peixe","estrela",
   "musica","album","cancao","artista","show","playlist","ritmo",
   "melodia","letra","refrao","pop","clipe","filme","tempo","dia",
   "noite","manha","semana","mes","ano","amigo","amiga","primo",
   "prima","irmao","irma","mae","pai","professor","professora",
   "vizinho","colega","pessoa","crianca","adulto","familia","turma",
   "equipe","publico","conversa","assunto","memoria","verdade",
   "sentimento","pressa","calma","alegria","tristeza","saudade",
   "medo","raiva","sono","fome","sede","dor","chao","sofa","portao",
   "avo","avoa","neto","neta","filho","filha","tomate","legume",
   "sopa","cenoura","aula","matematica","prova","nota","licao",
   "recreio","quadro","estojo","lapis","borracha","regua","tesoura",
   "cola","papel","historia","geografia","ciencias","ingles","artes",
   "merenda","uniforme","boletim","falta","presenca","horario",
   "quadra","patio","formatura","vestibular","enem","redacao",
   "leitura","gramatica","vocabulario","ortografia","pontuacao",
   "internet","site","aplicativo","tela","teclado","mouse","senha",
   "login","conta","email","mensagem","notificacao","atualizacao",
   "download","upload","arquivo","pasta","video","audio","microfone",
   "camera","bateria","carregador","wifi","sinal","link","busca",
   "navegador","perfil","seguidor","curtida","comentario","story",
   "reels","feed","algoritmo","programacao","codigo","robo","bot",
   "cache","servidor","nuvem","backup","arroz","feijao","macarrao",
   "hamburguer","batata","salada","fruta","banana","maca","laranja",
   "morango","chocolate","biscoito","pao","queijo","leite","cafe",
   "suco","refrigerante","sorvete","acai","pipoca","coxinha","pastel",
   "esfiha","tapioca","cuscuz","farofa","vinagrete","churrasco",
   "frango","carne","ovo","lanche","janta","almoco","sobremesa",
   "tempero","sal","acucar","pimenta","festa","cabeca","coracao",
   "olho","mao","pe","boca","nariz","orelha","cabelo","corpo","mente",
   "alma","vida","morte","mundo","lugar","coisa","jeito","forma",
   "parte","lado","meio","comeco","fim","inicio","final","centro",
   "fundo","topo","frente","tras","dentro","fora","cima","baixo",
   "jogo","turma","cantina","banho","licao","tela","cerca","plantas",
   "quintal","recreio","onibus","praca","mercado","carregador"));
 private boolean ehNomeProsa(String w){
  if(NOME_PROSA.contains(w))return true;
  if(FUNC_PROSA.contains(w)||ehQualidadeProsa(w))return false;
  if(VERBO_CONJUGADO_COMUM.contains(w))return false;
  if(ehInfinitivoProsa(w)||ehGerundioProsa(w))return false;
  return palavrasPtBr.ehObjetoGerador(w)
   ||(!palavrasPtBr.conhece(w)&&w.length()>=3);}
 /** Presente por regra: fala->falar, come->comer, dorme->dormir,
  * falo->falar. So conta com sujeito antes, pra substantivo
  * ambiguo (conversa, ajuda, casa) nao virar verbo sozinho. */
 private boolean ehPresenteProsa(String w){
  if(w.length()<3||FUNC_PROSA.contains(w)
   ||ehQualidadeProsa(w))return false;
  if(w.endsWith("a")||w.endsWith("e"))
   return palavrasPtBr.ehVerboGerador(w+"r");
  if(w.endsWith("o")){
   String radical=w.substring(0,w.length()-1);
   return palavrasPtBr.ehVerboGerador(radical+"ar")
    ||palavrasPtBr.ehVerboGerador(radical+"er")
    ||palavrasPtBr.ehVerboGerador(radical+"ir");}
  if(w.endsWith("am")||w.endsWith("em")){
   String radical=w.substring(0,w.length()-2);
   return palavrasPtBr.ehVerboGerador(radical+"ar")
    ||palavrasPtBr.ehVerboGerador(radical+"er")
    ||palavrasPtBr.ehVerboGerador(radical+"ir");}
  return false;}
 private static final java.util.Set<String>VERBO_AMBIGUO_PROSA=
  new java.util.HashSet<String>(java.util.Arrays.asList(
   "conversa","ajuda","guarda","fala","conta","mostra","chama",
   "volta","passa","compra","vende","paga","manda","leva","pega",
   "larga","solta","anda","segue","muda","puxa","mexe","segura",
   "empurra","atravessa","respira","aparece","some","deixa","usa",
   "vive","mora","cresce","nasce","cai","corre","sobe","desce",
   "entra","sai","bate","quebra","ganha","perde","recebe","traz",
   "fica","parece","continua","precisa","quer","consegue","pode",
   "deve","gosta","ama","curte","acha","sabe","conhece","entende",
   "percebe","imagina","acredita","espera","tenta","resolve",
   "atrapalha","melhora","piora","importa","funciona","vale",
   "gruda","prende","molha","refresca","anima","acalma","organiza",
   "mistura","divide","merece","rende","pede","lembra","aprende",
   "dorme","acorda","come","bebe","olha","escuta","canta","danca",
   "joga","estuda","trabalha","descansa","sonha","pensa","sente",
   "cansa","abana","evita","aproxima","combina","toca","abre",
   "fecha","chega","comeca","termina","esquenta","ajuda"));
 private boolean ehVerboProsa(String w,String anterior){
  // "e" canonico e conjuncao na conversa; verbo ser aparece
  // como era/foi/esta nas candidatas geradas
  if(w.equals("e"))return false;
  if(VERBO_AMBIGUO_PROSA.contains(w)){
   // presente ambiguo com substantivo (conversa, ajuda, guarda)
   // so e verbo com sujeito ou ligacao antes: "rendeu conversa"
   // nao tem dois verbos, "a gente conversa" tem um
   return anterior!=null&&(anterior.matches(
     "^(eu|tu|voce|vc|ele|ela|nos|voces|eles|elas|gente|"
     +"porque|e|mas|que|quando|se|como|entao|sempre|demais|ja|"
     +"ainda|tambem|so|bem|mal|muito|pouco|hoje|ontem|amanha)$")
     ||ehNomeProsa(anterior)||ehQualidadeProsa(anterior));}
  if(VERBO_CONJUGADO_COMUM.contains(w))return true;
  if(ehInfinitivoProsa(w)||ehGerundioProsa(w)
   ||ehParticipioProsa(w))return false;
  if(w.matches(".*(ou|eu|iu|ava|avas|avamos|avam|ia|ias|iamos|"
    +"iam|ei|aste|este|iste|astes|estes|istes|aram|eram|iram|"
    +"asse|esse|isse|asses|esses|isses|assemos|essemos|issemos|"
    +"aria|eria|iria|arias|erias|irias|ariamos|eriamos|iriamos|"
    +"arei|erei|irei|aras|eras|iras|arao|erao|irao)$")
   &&palavrasPtBr.conheceVirtual(w))return true;
  // presente so com sujeito colado antes (pronome ou nome)
  if(anterior!=null&&(anterior.matches(
    "^(eu|tu|voce|vc|ele|ela|nos|voces|eles|elas|gente)$")
    ||ehNomeProsa(anterior))&&ehPresenteProsa(w))return true;
  return false;}
 public double notaProsa(String frase){
  if(frase==null)return 0;
  String limpa=frase.trim();
  if(limpa.length()==0||limpa.contains("\n"))return 5;
  String[]w=Normalizador.canonico(limpa)
   .replaceAll("[^a-z0-9 ]"," ").trim().split("\\s+");
  int n=w.length;
  if(n<4)return 12;
  double nota=42;
  java.util.List<Integer>verbos=new ArrayList<Integer>();
  int qualidades=0,desconhecidas=0;
  for(int i=0;i<n;i++){
   String anterior=i>0?w[i-1]:null;
   boolean verbo=ehVerboProsa(w[i],anterior);
   // segundo verbo escondido: "sentimento escondido pesa",
   // "gato ronronando acalma", "acorda cedo organiza"
   if(!verbo&&i>0&&ehPresenteProsa(w[i])
     &&!NOME_PROSA.contains(w[i])
     &&!FUNC_PROSA.contains(anterior)
     &&!ehVerboProsa(anterior,i>1?w[i-2]:null))verbo=true;
   // "aula de memoria e conversa depois": conversa depois de
   // ligacao sem verbo antes e substantivo, nao oracao
   if(verbo&&verbos.isEmpty()&&anterior!=null
     &&anterior.matches("^(e|mas|porque|que|quando|se|como)$")
     &&VERBO_AMBIGUO_PROSA.contains(w[i]))verbo=false;
   if(verbo)verbos.add(i);
   if(ehQualidadeProsa(w[i]))qualidades++;
   if(!FUNC_PROSA.contains(w[i])&&!palavrasPtBr.conhece(w[i])
    &&!ehVerboProsa(w[i],anterior))desconhecidas++;}
  if(verbos.isEmpty())nota-=40;
  else{
   nota+=14;
   int v0=verbos.get(0);
   boolean sujeito=false;
   for(int i=0;i<v0;i++)
    if(w[i].matches("^(eu|tu|voce|vc|ele|ela|nos|voces|eles|"
      +"elas|gente)$")||ehNomeProsa(w[i]))sujeito=true;
   if(ehInfinitivoProsa(w[0])||ehGerundioProsa(w[0]))
    sujeito=false;
   if(v0==0&&w[0].matches("^(acho|sei|quero|preciso|consigo|"
    +"lembro|guardo|ajudo|combino|fico|penso|sinto|gosto|falo|"
    +"conto|mostro|chamo|chego|volto|passo|comeco|termino|abro|"
    +"fecho|toco|canto|danco|jogo|estudo|trabalho|descanso|"
    +"sonho|durmo|acordo|como|bebo|olho|escuto|aprendo|peco|"
    +"rendo)$"))sujeito=true;
   if(sujeito)nota+=13;else nota-=24;
   if(v0==0&&!w[0].matches("^(acho|sei|quero|preciso|consigo|"
    +"lembro|guardo|ajudo|combino|fico|penso|sinto|gosto)$"))
    nota-=14;
   boolean complemento=false;
   for(int i=v0+1;i<n;i++)
    if(ehNomeProsa(w[i])||ehQualidadeProsa(w[i])
     ||ehInfinitivoProsa(w[i])
     ||w[i].matches("^(bem|mal|cedo|tarde|hoje|amanha|ontem|"
      +"agora|depois|antes|aqui|ali|muito|pouco|tudo|nada)$"))
     complemento=true;
   if(complemento)nota+=12;else nota-=20;
   if(verbos.size()>2)nota-=12*(verbos.size()-2);
   for(int k=1;k<verbos.size();k++){
    boolean ligacao=false;
    for(int i=verbos.get(k-1)+1;i<verbos.get(k);i++)
     if(w[i].matches("^(e|mas|porque|pois|que|quando|se|como|"
      +"ou|entao|ai|depois)$"))ligacao=true;
    if(!ligacao)nota-=42;else nota+=4;}
  }
  if(ehInfinitivoProsa(w[0])||ehGerundioProsa(w[0]))nota-=22;
  if(ehQualidadeProsa(w[0]))nota-=14;
  if(w[0].matches("^(de|do|da|em|no|na|com|sem|para|pra|por|"
   +"ao|e|mas|porque|que)$"))nota-=12;
  if(qualidades>2)nota-=10*(qualidades-2);
  java.util.Set<String>conteudoVisto=new java.util.HashSet<String>();
  for(String x:w)
   if(x.length()>3&&!FUNC_PROSA.contains(x)
     &&!conteudoVisto.add(x))nota-=18;
  for(int i=1;i<n;i++)
   if(ehInfinitivoProsa(w[i])
     &&!w[i-1].matches("^(a|pra|para|de|preciso|quero|consigo|"
      +"pode|deve|vai|vou|ajuda|precisa|quer|consegue)$"))
    nota-=30;
  for(int i=1;i<n;i++){
   if(ehQualidadeProsa(w[i-1])&&ehQualidadeProsa(w[i]))nota-=18;
   if(ehNomeProsa(w[i-1])&&ehNomeProsa(w[i])
    &&!w[i].matches("^(pop|rock|neon|online|offline|show|top)$"))
    nota-=24;
   if(ehVerboProsa(w[i-1],i>1?w[i-2]:null)
    &&ehVerboProsa(w[i],w[i-1]))nota-=22;
   if(w[i].equals(w[i-1])&&w[i].length()>2)nota-=12;}
  String ultima=w[n-1];
  if(ultima.matches("^(e|mas|porque|que|de|do|da|em|no|na|com|"
   +"sem|para|pra|por|ao|a|o|os|as|um|uma|se|como|quando|mais|"
   +"menos|antes|depois|muito|pouco|tudo|nada)$"))
   nota-=24;
  // oracao subordinada aberta no fim: "quando o tempo"
  for(int i=Math.max(0,n-3);i<n;i++)
   if(w[i].matches("^(quando|se|como|que|porque)$")&&i>=n-3)
    nota-=35;
  if(ultima.matches("^(pede|ajuda|deixa|guarda|combina|rende|"
   +"precisa|quer|gosta|fica|passa|chega|comeca|termina|abre|"
   +"fecha|escuta|olha|mostra|conta|chama|merece|organiza|"
   +"mistura|divide|anima|acalma|molha|esquenta|refresca)$"))
   nota-=25;
  if(n>=2&&w[n-2].matches("^(e|mas|porque|que|quando)$")
   &&(ehNomeProsa(ultima)||ehQualidadeProsa(ultima)))nota-=25;
  if(n>=6&&n<=12)nota+=8;
  else if(n>13)nota-=4*(n-13);
  else if(n<5)nota-=8;
  if(palavrasPtBr.tamanho()>0)nota-=6*desconhecidas;
  // fragmento de verso empilha conteudo sem ligacao:
  // prosa de conversa tem artigo/preposicao/pronome no meio
  int funcionais=0;
  for(String x:w)if(FUNC_PROSA.contains(x))funcionais++;
  if(n>=8&&funcionais<=1)nota-=20;
  if(limpa.endsWith(".")||limpa.endsWith("!"))nota+=4;
  if(nota<0)nota=0;
  if(nota>100)nota=100;
  return nota;}
 /** Prosa de verdade: nota alta o bastante pra nao soar verso. */
 public boolean ehProsaConversa(String frase){
  return notaProsa(frase)>=60;}
 public String conversaGerada(String raw){
  if(raw==null)return null;
  String t=Normalizador.canonico(raw);
  if(t.length()==0||raw.trim().startsWith("!"))return null;
  // fato e pesquisa nao viram geracao livre
  if(t.matches("^(quem|quando|onde|qual|quais|quantos|quantas|cade)\\b.*"))
   return null;
  if(t.matches("^(como|porque|por que)\\b.*")&&t.contains("?"))
   return null;
  if(t.matches(".*\\b(recomenda|recomendar|indica|indicar|pesquisa|pesquisar|procura|procurar|busca|buscar)\\b.*"))
   return null;
  if(classificarFrase(raw).rota==ClassificadorFrase.Rota.PESQUISAR
    &&t.contains("?"))return null;
  buscarContextoMemoria(raw);
  java.util.List<String>temas=temasConversa(raw);
  String tema=!temas.isEmpty()?temas.get(0):temaConversa(raw);
  if(tema==null||tema.length()==0)return null;
  String ancora=temas.size()>1?temas.get(1):null;
  Gerador.Resultado r=gerador.gerarComAncora(tema,ancora,8);
  String cabeca=tema.split(" ")[0];
  String melhor=null;double melhorNota=-1e9;
  int posicaoCoerente=0;
  for(String f:r.frasesCoerentes){
   posicaoCoerente++;
   if(ehEco(f,raw)||!Montador.palavras(f).contains(cabeca))continue;
   double flu=montador.fluencia(f);
   if(!ehProsaConversa(f))continue;
   // esqueleto de prosa novo tem par nunca visto (fluencia
   // baixa) mas frase completa: nao veta pelo par
   if(flu<0.6&&notaProsa(f)<80)continue;
   double nota=flu*10+montador.juncoes(f)+notaProsa(f)*0.8
    -posicaoCoerente*7.0
    -gerador.penalidadeMolde(f)
    -Montador.palavras(f).size()*0.4
    +(ancora!=null&&Montador.palavras(f).contains(ancora)?20:0)
    -(ancora!=null&&!Montador.palavras(f).contains(ancora)?20:0);
   for(String anterior:ultimasDuasRespostas()){
    java.util.Set<String>sa=new java.util.HashSet<String>(
     Montador.palavras(f));
    java.util.Set<String>sb=new java.util.HashSet<String>(
     Montador.palavras(anterior));
    int comum=0;for(String x:sa)if(sb.contains(x))comum++;
    int uniao=sa.size()+sb.size()-comum;
    if(uniao>0&&(double)comum/uniao>0.45)nota-=35;}
   if(nota>melhorNota){melhorNota=nota;melhor=f;}}
  // 13.11 se nenhuma coerente prendeu tema+ancora, usa a
  // melhor gerada presa (esqueleto forcado) em vez de fugir
  // pra frase de outro assunto ou cair em eco/pesquisa.
  if(melhor==null){
   for(String f:r.frases){
    if(ehEco(f,raw)||!ehProsaConversa(f))continue;
    java.util.List<String>w=Montador.palavras(f);
    if(w.contains(cabeca)
      &&(ancora==null||w.contains(ancora))){melhor=f;break;}}}
  if(melhor==null){
   for(String f:r.frases){
    if(ehEco(f,raw))continue;
    java.util.List<String>w=Montador.palavras(f);
    if(w.contains(cabeca)
      &&(ancora==null||w.contains(ancora))){melhor=f;break;}}}
  if(melhor==null&&ancora!=null){
   for(String f:r.frases){
    if(ehEco(f,raw))continue;
    if(Montador.palavras(f).contains(cabeca)){melhor=f;break;}}}
  if(melhor==null)return null;
  return marcarGerada("gerador-conversa",
   Character.toUpperCase(melhor.charAt(0))+melhor.substring(1)+".");}
 /** 12.5 bonus pessoa normal: "oi, tudo bem?" responde o tudo bem
  * e usa o nome que ela deu, sem soar atendimento. */
 public String saudacao(String raw){
  if(raw==null)return null;
  String t=Normalizador.canonico(raw);
  boolean cumprimenta=t.matches("^(oi|ola|opa|eai|bom dia|boa tarde|boa noite)\\b.*");
  boolean perguntaBem=t.matches(".*\\b(tudo bem|como voce esta|como vc esta|como esta|tudo certo)\\b.*");
  if(!cumprimenta&&!perguntaBem)return null;
  if(t.split(" ").length>7)return null; // saudacao com assunto segue o fluxo
  String nome=memoriaLonga.fato("nome");
  if(nome!=null&&nome.trim().length()>0){
   StringBuilder cap=new StringBuilder();
   for(String parte:nome.trim().split(" ")){
    if(cap.length()>0)cap.append(' ');
    cap.append(Character.toUpperCase(parte.charAt(0)))
     .append(parte.substring(1));}
   nome=cap.toString();}
  String chama=nome!=null&&nome.trim().length()>0?", "+nome.trim():"";
  String[]opcoes=perguntaBem?new String[]{
    "oi"+chama+"! tudo bem por aqui, e contigo?",
    "tudo bem por aqui"+chama+". e tu, como tá?",
    "oi"+chama+", tô bem. me conta, como foi teu dia?"}
   :new String[]{
    "oi"+chama+"! que bom te ver por aqui. como tu tá?",
    "oi"+chama+", cheguei. o que manda hoje?",
    "oi"+chama+"! conversa comigo, tô por aqui."};
  return opcoes[Math.floorMod(variacaoConversa++,opcoes.length)];}
 /** 12.5 anti-eco: candidata que e pergunta da propria pessoa
  * (aprendida) ou igual a um turno dela nao vira resposta. */
 public boolean ehEco(String candidata,String raw){
  if(candidata==null)return true;
  String c=candidata.trim();
  if(c.endsWith("?"))return true;
  String cc=Normalizador.canonico(c);
  if(cc.matches("^(o que|qual|quais|quem|quando|onde|como|porque|por que|quantos|quantas|cade)\\b.*")
     &&cc.split(" ").length<=8)return true;
  if(raw!=null&&cc.equals(Normalizador.canonico(raw)))return true;
  for(String turno:contextoLongo.turnos())
   if(turno.startsWith("u: ")
     &&cc.equals(Normalizador.canonico(turno.substring(3))))return true;
  return false;}
 /** 13.3: frase montada so passa se encaixar inteira no tabu,
  * tiver verbo e nao trazer bloco desconhecido (era assim que
  * "Cafe me ajuda a surpresa monta resposta seca." passava). */
 public boolean fraseMontadaCoerente(String frase){
  if(frase==null)return false;
  java.util.List<String>w=Montador.palavras(frase);
  if(w.size()<5||terminaPendente(w))return false;
  Blocos.Quadro q=analisarComPos(frase,"conversa",null,null);
  boolean temVerbo=false;int verbos=0;
  for(Blocos.Bloco b:q.palavras){
   if(b.classe==Blocos.Classe.VERBO){temVerbo=true;verbos++;}
   if(b.classe==Blocos.Classe.DESCONHECIDA)return false;}
  return temVerbo&&verbos<=2&&q.concordanciaOk()
   &&q.encaixesOk()==q.encaixesTotal();}
 /** 13.3: texto sobre tema tem que tocar numa relacao forte
  * dele (cafe->acordar/ajuda), senao e salada com o tema no meio. */
 public boolean tocaRelacao(String texto,String tema){
  if(texto==null||tema==null)return false;
  String ct=Normalizador.canonico(texto);
  java.util.List<String>rels=relacoes.descobrir(tema);
  for(int i=0;i<rels.size()&&i<6;i++)
   if(ct.contains(rels.get(i)))return true;
  return ct.contains("ajuda")||ct.contains("combina")
   ||ct.contains("guarda");}
 /** 13.3: cada frase da historia passa no mesmo filtro. */
 public boolean historiaCoerente(String hist){
  if(hist==null)return false;
  int boas=0,total=0;
  for(String f:hist.split("\\.")){
   if(f.trim().length()==0)continue;total++;
   if(fraseMontadaCoerente(f.trim())
     &&ehProsaConversa(f.trim()))boas++;}
  return total>=2&&boas==total;}
 /** Pedido de montar (texto/frase/historia): gera prosa, nunca
  * resposta pronta. Poema foi removido na 13.12: pedido de
  * poema/verso/rima vira prosa gerada no tema, sem verso. */
 public String montarPedido(String raw){
  Treino.aplicar(this); // 13.3 corpus treinado sustenta a montagem
  String t=Normalizador.canonico(raw);
  boolean pede=t.startsWith("faz ")||t.startsWith("monta ")||t.startsWith("escreve ")
   ||t.startsWith("cria ")||t.contains("monta um")||t.contains("faz um")
   ||t.contains("conta uma historia")||t.contains("conta um conto")
   ||t.contains("me conta uma");
  if(!pede)return null;
  String tema=null;int i=t.indexOf(" sobre ");
  if(i>=0)tema=t.substring(i+7).trim()
   .replaceFirst("^(o|a|os|as|um|uma) ","");
  if(tema==null){
   java.util.regex.Matcher md=java.util.regex.Pattern
    .compile("(?:poema|historia|conto) de ([a-z0-9 ]+)$").matcher(t);
   if(md.find())tema=md.group(1).trim();}
  if(tema==null||tema.length()==0){
   String assunto=contextoLongo.assunto();
   tema=assunto!=null&&assunto.length()>0?assunto:(gostos.isEmpty()?null:gostos.get(0));}
  if(t.contains("poema")||t.contains("poesia")
    ||t.contains("verso")||t.contains("rima")){
   // 13.12 sem poema: prosa gerada no tema, uma frase completa
   // por vez, sem quebra de verso. Tema sai do pedido; a
   // palavra poema/verso/rima nunca vira o assunto.
   String temaProsa=tema;
   if(temaProsa!=null)temaProsa=temaProsa
    .replaceAll("\\b(poema|poesia|verso|versos|rima|rimas)\\b"," ")
    .replaceAll("\\s+"," ").trim();
   if(temaProsa==null||temaProsa.length()==0)temaProsa="conversa";
   Gerador.Resultado rg=gerador.gerar(temaProsa,4);
   java.util.List<String>frasesProsa=new ArrayList<String>();
   for(String f:rg.frasesCoerentes)
    if(ehProsaConversa(f)&&montador.fluencia(f)>=0.5)
     frasesProsa.add(f);
   if(frasesProsa.isEmpty())
    for(String f:rg.frases)
     if(ehProsaConversa(f))frasesProsa.add(f);
   StringBuilder sb=new StringBuilder(
    "poema não, eu não faço verso. ");
   int usadas=0;
   for(String f:frasesProsa){
    if(usadas>=2)break;
    if(usadas>0)sb.append(' ');
    sb.append(Character.toUpperCase(f.charAt(0)))
     .append(f.substring(1)).append('.');
    usadas++;}
   if(usadas==0)sb.append("Eu lembro de ").append(temaProsa)
    .append(" quando penso na conversa de hoje.");
   return marcarGerada("gerador-prosa",sb.toString());}
  if(t.contains("historia")||t.contains("conto")){
   // 13.9: historia nasce no Gerador (frases geradas na hora)
   if(tema!=null){
    Gerador.Resultado rg=gerador.gerar(tema,
     Math.max(3,variante.frasesHistoria));
    java.util.List<String>frasesHist=new ArrayList<String>();
    for(String f:rg.frasesCoerentes)
     if(montador.fluencia(f)>=0.65&&ehProsaConversa(f))
      frasesHist.add(f);
    if(frasesHist.size()>=3){
     StringBuilder sb=new StringBuilder();
     for(String f:frasesHist){if(sb.length()>0)sb.append(' ');
      sb.append(Character.toUpperCase(f.charAt(0)))
       .append(f.substring(1)).append('.');}
     return marcarGerada("gerador-historia",sb.toString());}}
   String hist=montarHistoria(tema);
   // 13.3: historia fraca (1 frase curta, ex. "Mar faz com
   // historia.") nao passa — variantes PCFG/relacao assumem.
   if(hist!=null&&hist.split("\\.").length>=2
     &&Normalizador.tokens(hist).size()>=10
     &&tocaRelacao(hist,tema)&&historiaCoerente(hist)
     &&(tema==null||Normalizador.canonico(hist)
     .contains(Normalizador.canonico(tema).split(" ")[0])))return hist;
   java.util.List<String>vs=tema==null?new ArrayList<String>()
    :variantesDe(tema,3);
   if(!vs.isEmpty()){
    StringBuilder sb=new StringBuilder();
    for(String v:vs){if(sb.length()>0)sb.append(' ');
     sb.append(Character.toUpperCase(v.charAt(0)))
      .append(v.substring(1)).append('.');}
    return sb.toString();}
   java.util.List<String>vars=tema==null?new ArrayList<String>()
    :montarVariacoes(tema,12,variante.frasesHistoria);
   if(vars.size()>=2){
    StringBuilder sb=new StringBuilder();
    for(String f:vars){if(sb.length()>0)sb.append(' ');
     sb.append(Character.toUpperCase(f.charAt(0)))
      .append(f.substring(1)).append('.');}
    return sb.toString();}
   String txt=montarTexto(tema,12);
   if(txt!=null&&Normalizador.canonico(txt)
     .contains(Normalizador.canonico(tema).split(" ")[0]))return txt;
   String porBlocos=montarComBlocos(tema,"conversa");
   if(porBlocos!=null&&Normalizador.canonico(porBlocos)
     .contains(Normalizador.canonico(tema).split(" ")[0]))
    return porBlocos;
   return tema==null?null:"Era uma vez "+tema
    +", e a conversa dele ainda esta sendo aprendida por aqui.";}
  if(t.contains("texto")||t.contains("frase")){
   int n=10;
   java.util.regex.Matcher m=java.util.regex.Pattern.compile("(\\d+)\\s*palavras").matcher(t);
   if(m.find())n=Integer.parseInt(m.group(1));
   if(t.contains("frase")&&!t.contains("palavras"))n=8;
   // 13.8: frase pedida nasce no gerador em camadas
   if(!t.contains("palavras")&&tema!=null){
    Gerador.Resultado rg=gerador.gerar(tema,3);
    for(String f:rg.frases)
     if(fraseMontadaCoerente(f)&&ehProsaConversa(f)
       &&tocaRelacao(f,tema))
      return marcarGerada("gerador-frase",f+".");}
   String montada=montarTexto(tema,n);
   if(t.contains("palavras")){
    // 13.11 contagem exata E tema preso: tenta de novo ate
    // a montagem conter o tema pedido, sem fugir do assunto.
    String cabecaTema=tema==null?null
     :Normalizador.canonico(tema).split(" ")[0];
    for(int tent=0;tent<16&&cabecaTema!=null;tent++){
     if(montada!=null&&Normalizador.canonico(montada)
       .contains(cabecaTema))break;
     String outra=montarTexto(tema,n);
     if(outra!=null)montada=outra;}
    return montada;}
   // 13.3: frase montada torta/sem tema nao vai — variante da
   // ideia (relacao+PCFG) e coerente por construcao.
   if(montada!=null&&tema!=null
     &&Normalizador.canonico(montada).contains(
       Normalizador.canonico(tema).split(" ")[0])
     &&fraseMontadaCoerente(montada)
     &&tocaRelacao(montada,tema))return montada;
   java.util.List<String>vs=tema==null?new ArrayList<String>()
    :variantesDe(tema,1);
   if(!vs.isEmpty()){
    String v=vs.get(0);
    return Character.toUpperCase(v.charAt(0))+v.substring(1)+".";}
   return montada;}
  return null;}
 /** Pesquisa cortando palavras: fonte vira corpus pra montar depois. */
 public int aprenderPesquisa(String texto){
  blocos.aprenderTexto(texto,dicionario);
  relacoes.aprenderTexto(texto);bidirecional.aprenderTexto(texto);
  markov.aprenderTexto(texto,1); // 13.8 pesquisa alimenta o Markov
  return montador.aprenderTexto(texto);}
 /** 13.8: gera frases novas na hora pelo gerador em camadas. */
 public Gerador.Resultado gerar(String tema,int quantas){
  return gerador.gerar(tema,quantas);}
 /** 13.8: uma fala gerada sozinho (autonomia/!sozinho/silencio). */
 public String gerarSozinho(String tema){
  return gerador.gerarSozinho(tema);}
 /** YIO-3: variantes da mesma ideia (!variantes cafe), reranqueadas
  * e sem repetir as ultimas respostas. */
 public java.util.List<String>variantesDe(String tema,int quantas){
  return variantes.gerar(tema,quantas,ultimasDuasRespostas());}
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
  Blocos.Quadro quadro=analisarComPos(frase,intencao,rota,memoriaBlocos);
  Hmm.Etiquetas etiquetas=hmm.etiquetar(frase);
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
  // 12.2/13.1: candidatas dos blocos (2 Leve, 5 Normal, 12 Max),
  // reranking escolhe a melhor
  java.util.List<String>candidatas=new ArrayList<String>();
  for(int i=0;i<variante.candidatas*4
      &&candidatas.size()<variante.candidatas;i++){
   String g=blocos.gerar(temaFinal,intencao,todosGostos,nota);
   if(g!=null&&!candidatas.contains(g))candidatas.add(g);}
  if(candidatas.isEmpty())return null;
  java.util.List<String>vies=new ArrayList<String>(temaEntidadeSessao());
  if(temaFinal!=null&&!vies.contains(temaFinal))vies.add(temaFinal);
  return Reranking.escolher(filtrarConcordancia(candidatas),vies,
   ultimasDuasRespostas(),blocos,dicionario);}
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
  palavras=variante.palavrasMontagem(palavras); // 13.1 teto da variante
  // 12.2/13.1: candidatas do Montador (2/5/12), reranking escolhe
  java.util.List<String>candidatas=montador.gerarVariacoes(
   tema,palavras,variante.candidatas,extrasDoTema(tema));
  java.util.List<String>limpas=new ArrayList<String>();
  for(String c:candidatas){
   boolean desconhecida=false;
   for(Blocos.Bloco b:analisarComPos(c,"conversa",null,null).palavras)
    if(b.classe==Blocos.Classe.DESCONHECIDA)desconhecida=true;
   if(!desconhecida)limpas.add(c);}
  if(!limpas.isEmpty())candidatas=limpas;
  if(candidatas.isEmpty()){
   String g=montador.gerar(tema,palavras,extrasDoTema(tema));
   return g==null?null:Character.toUpperCase(g.charAt(0))+g.substring(1)+".";}
  java.util.List<String>vies=new ArrayList<String>(temaEntidadeSessao());
  if(tema!=null&&!vies.contains(tema))vies.add(tema);
  String g=Reranking.escolher(filtrarConcordancia(candidatas),vies,
   ultimasDuasRespostas(),blocos,dicionario);
  return g==null?null:Character.toUpperCase(g.charAt(0))+g.substring(1)+".";}
 /** Historia montada: 3 frases novas distintas sobre o tema. */
 public String montarHistoria(String tema){
  java.util.List<String>frases=montarVariacoes(tema,
   variante.palavrasMontagem(12),variante.frasesHistoria);
  if(frases.isEmpty())return null;
  StringBuilder sb=new StringBuilder();
  for(String f:frases){if(sb.length()>0)sb.append(' ');
   sb.append(Character.toUpperCase(f.charAt(0))).append(f.substring(1)).append('.');}
  return sb.toString();}
 public java.util.List<String>montarVariacoes(String tema,int palavras,int quantas){
  return montador.gerarVariacoes(tema,palavras,quantas,extrasDoTema(tema));}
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
  Treino.aplicar(this); // 13.3 corpus limpo do dia a dia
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
 /** Avaliacao flexionada pro candidato do Gerador virar opiniao. */
 private String avaliacaoCoerente(String tema,double nota){
  String cabeca=tema.split(" ")[0];
  boolean fem=cabeca.endsWith("a")||cabeca.endsWith("e")
   &&java.util.Arrays.asList("noite","saudade","amizade","cidade",
     "fome","sede","vontade","verdade","liberdade").contains(cabeca);
  if(nota>=0)return fem?"boa":"bom";
  return "ruim";}
 public String montarOpiniao(String raw){
  semearDicionario();
  String tema=temaOpiniao(raw);
  if(tema==null||tema.length()==0){
   String assunto=contextoLongo.assunto();
   tema=assunto!=null&&assunto.length()>0?assunto:(gostos.isEmpty()?null:gostos.get(0));}
  if(tema!=null&&tema.length()>0){
   double nota=notaOpiniao(tema);
   String melhor=null;double melhorNota=-1e9;
   for(String avaliacao:new String[]{nota>=0?"bom":"ruim"}){
    java.util.List<String>extras=new ArrayList<String>(extrasDoTema(tema));
    Dicionario.Verbete v=dicionario.buscar(avaliacao);
    if(v!=null&&v.significado!=null)extras.add(v.significado);
    extras.add(avaliacao);
    String temaCurto=tema.contains(" ")?tema.substring(0,tema.indexOf(' ')):tema;
    java.util.List<String>obrigatorias=java.util.Arrays.asList(avaliacao,temaCurto);
    // 12.5: varias candidatas por avaliacao, so entra a coerente.
    // Antes a primeira montagem ia direto e saia frase sem sentido
    // com palavra do tema anterior vazando ("capital" na opiniao).
    java.util.Set<String>vistas=new java.util.HashSet<String>();
    for(int rodada=0;rodada<variante.rodadasOpiniao;rodada++)
     for(int tam:variante.tamanhosOpiniao){
      String g=montador.gerarCom(tema,tam,extras,obrigatorias);
      if(g==null||!vistas.add(g))continue;
      if(!opiniaoCoerente(g,tema,avaliacao))continue;
      aplicarViesSessao();
      double notaCandidato=montador.fluencia(g)*2.0+montador.novidade(g)
       -Math.max(0,Montador.palavras(g).size()-8)*0.35
       +montador.juncoes(g)*0.2+(avaliacao.equals("bom")?nota:-nota)
       +Reranking.pontuar(g,temaEntidadeSessao(),ultimasDuasRespostas(),
         blocos,dicionario);
      if(notaCandidato>melhorNota){melhorNota=notaCandidato;melhor=g;}}}
   // 13.2: opiniao tambem sorteia estrutura da PCFG do YIO-3
   // (antes so !variantes usava). Candidata PCFG passa pelo
   // mesmo filtro de coerencia/concordancia e entra no reranking.
   variacaoConversa++;
   for(String avaliacao:new String[]{nota>=0?"bom":"ruim"}){
    for(String g:variantes.opiniao(tema,avaliacao,
      variante.candidatas,ultimasDuasRespostas(),variacaoConversa)){
     if(!opiniaoCoerente(g,tema,avaliacao))continue;
     double notaCandidato=2.0+new java.util.Random().nextDouble()*1.5
      +(avaliacao.equals("bom")?nota:-nota)
      +Reranking.pontuar(g,temaEntidadeSessao(),ultimasDuasRespostas(),
        blocos,dicionario);
     if(notaCandidato>melhorNota){melhorNota=notaCandidato;melhor=g;}}}
   // 13.9: opiniao tambem nasce no Gerador em camadas, nao so
   // no Montador/PCFG soltos — candidatas geradas entram no
   // mesmo filtro de coerencia e no reranking.
   for(String g:gerador.gerar(tema,4).frasesCoerentes){
    String cand="acho "+tema+" "+avaliacaoCoerente(tema,nota)
     +" porque "+g;
    if(!opiniaoCoerente(cand,tema,nota>=0?"bom":"ruim"))continue;
    double notaCandidato=9.0+montador.fluencia(cand)*2.0
     +notaProsa(cand)*0.05
     +Reranking.pontuar(cand,temaEntidadeSessao(),
       ultimasDuasRespostas(),blocos,dicionario);
    if(notaCandidato>melhorNota){melhorNota=notaCandidato;melhor=cand;}}
   if(melhor!=null)
    return marcarGerada("gerador-opiniao",
     Character.toUpperCase(melhor.charAt(0))+melhor.substring(1)+".");
   // Nenhuma candidata coerente: opiniao curta montada do tema e
   // da nota, com motivo ligado ao tema. Sem inventar fato e sem
   // devolver a frase quebrada so porque foi a que o Markov deu.
   return marcarGerada("gerador-opiniao",opiniaoCurta(tema,nota));}
  String g=montarTexto(tema,12);
  if(g==null)g=montarTexto(tema,10);
  return g;}
 /** 12.5: candidata de opiniao so passa se falar do tema, dizer
  * bom/ruim, ter verbo, concordar, nao terminar pendurada e nao
  * trazer palavra do tema quente anterior que nao e este tema. */
 public boolean opiniaoCoerente(String g,String tema,String avaliacao){
  if(g==null||tema==null)return false;
  java.util.List<String>w=Montador.palavras(g);
  if(w.size()<4||w.size()>12)return false; // 13.3 opiniao curta e coerente
  java.util.Set<String>palavras=new java.util.HashSet<String>(w);
  boolean temTema=false;
  for(String tw:Montador.palavras(tema))
   if(palavras.contains(tw))temTema=true;
  if(!temTema)return false;
  String primeira=w.get(0);
  if(!primeira.equals("acho")&&!primeira.equals("eu")
    &&!Montador.palavras(tema).contains(primeira))return false;
  boolean temAvaliacao=palavras.contains("bom")||palavras.contains("boa")
   ||palavras.contains("ruim")||palavras.contains("legal")
   ||palavras.contains("chato")||palavras.contains("chata");
  if(!temAvaliacao)return false;
  // 13.4: avaliacao repetida ("boa ... e bom escuta") e motivo
  // solto ("porque eu entendi") sao o torto que sobrava.
  int avaliacoes=0;
  for(String x:w)if(x.equals("bom")||x.equals("boa")||x.equals("ruim")
    ||x.equals("legal")||x.equals("chato")||x.equals("chata"))avaliacoes++;
  if(avaliacoes>1)return false;
  // esqueleto de opiniao (acho + tema + avaliacao) ja e
  // estrutura coerente; fluencia de pares do corpus nao pode
  // vetar o motivo curto montado dele.
  boolean esqueletoOpiniao=primeira.equals("acho")&&temTema
   &&temAvaliacao;
  if(montador.fluencia(g)<(esqueletoOpiniao?0.1:0.55))return false;
  String cg=Normalizador.canonico(g);
  if(cg.contains("porque eu "))return false;
  for(int i=0;i+1<w.size();i++)
   if(w.get(i).equals("e")&&(w.get(i+1).equals("bom")
     ||w.get(i+1).equals("boa")))return false;
  // palavra de outro assunto quente vazando pra opiniao = fora
  java.util.Set<String>doTema=new java.util.HashSet<String>(
   Montador.palavras(tema));
  for(String quente:temaEntidadeSessao())
   for(String qw:Montador.palavras(quente))
    if(qw.length()>3&&!doTema.contains(qw)&&palavras.contains(qw)
      &&!qw.equals(avaliacao))return false;
  Blocos.Quadro q=analisarComPos(g,"opiniao",null,null);
  boolean temVerbo=false;int verbos=0;
  java.util.Set<String>radicais=new java.util.HashSet<String>();
  for(Blocos.Bloco b:q.palavras){
   if(b.classe==Blocos.Classe.VERBO){temVerbo=true;verbos++;}
   if(b.classe==Blocos.Classe.DESCONHECIDA)return false;
   // ligacao de verdade e palavra de ligacao; "mail"/"gruda"
   // caindo em ligacao e sinal de frase torta montada
   if(b.classe==Blocos.Classe.LIGACAO&&!java.util.Arrays.asList(
     "e","mas","ou","porque","pois","que","de","do","da","dos","das",
     "em","no","na","nos","nas","com","sem","pra","para","por","pelo",
     "pela","um","uma","uns","umas","o","a","os","as","meu","minha",
     "seu","sua","esse","essa","este","esta","ao","aos","se","como",
     "quando","muito","mais","bem","so","tambem","ai","ne","ta")
     .contains(b.palavra))return false;
   // radical de conteudo repetido ("guardada ... guardado")
   if(b.palavra.length()>3&&!radicais.add(Radical.radical(b.palavra)))
    return false;}
  if(!temVerbo||verbos>2)return false; // 13.3 verbo demais = salada
  if(!q.concordanciaOk())return false;
  if(terminaPendente(w))return false;
  // 13.12 opiniao e prosa: fragmento com cara de verso fora
  if(!ehProsaConversa(g)&&notaProsa(g)<50)return false;
  return q.encaixesOk()==q.encaixesTotal();}
 private boolean terminaPendente(java.util.List<String>w){
  if(w.isEmpty())return true;
  String ultima=w.get(w.size()-1);
  return java.util.Arrays.asList("a","o","de","do","da","em","no","na",
   "com","sem","pra","para","por","e","mas","ou","que","se","como",
   "meu","minha","seu","sua","esse","essa","eu","ele","ela","voce")
   .contains(ultima);}
 /** Opiniao curta e coerente a partir do tema e da nota dele. */
 public String opiniaoCurta(String tema,double nota){
  String cabeca=tema.trim().split(" ")[0];
  boolean feminino="F".equals(Blocos.generoDe(cabeca,Blocos.Classe.OBJETO));
  String avaliacao=nota>=0?(feminino?"boa":"bom"):"ruim";
  String[]motivosBom={"combina com conversa leve e rende assunto",
   "combina com a festa e anima o dia",
   "fica na memoria e rende conversa leve",
   "gruda na conversa e anima a festa"};
  String[]motivosRuim={"quebra o ritmo e confunde a conversa",
   "nao combina com a conversa de hoje",
   "trava a conversa e nao rende assunto",
   "fica sem sentido na conversa comigo"};
  String[]motivos=nota>=0?motivosBom:motivosRuim;
  String motivo=motivos[Math.floorMod(
   variacaoConversa+new java.util.Random().nextInt(motivos.length),
   motivos.length)];
  variacaoConversa++;
  String frase="acho "+tema+" "+avaliacao+" porque "+motivo+".";
  return Character.toUpperCase(frase.charAt(0))+frase.substring(1);}
 /** 13.2: POS OpenNLP (com pre-POS de giria) alimenta os Blocos
  * no caminho principal: classe do POS vence desconhecida e
  * objeto generico quando o POS ve verbo/qualidade/sujeito.
  * HMM desempata o que sobrar. Original nunca e alterado. */
 public Blocos.Quadro analisarComPos(String frase,String intencao,
   String rota,java.util.List<String>memoriaBlocos){
  Blocos.Quadro quadro=blocos.analisar(frase,intencao,rota,
   memoriaBlocos,dicionario,null);
  if(pos.pronto()){
   java.util.List<Blocos.Classe>classesPos=pos.classesDaFrase(frase);
   if(classesPos!=null&&classesPos.size()==quadro.palavras.size())
    for(int i=0;i<quadro.palavras.size();i++){
     Blocos.Bloco b=quadro.palavras.get(i);
     Blocos.Classe cp=classesPos.get(i);
     if(cp==Blocos.Classe.DESCONHECIDA)continue;
     boolean vence=b.classe==Blocos.Classe.DESCONHECIDA
      ||(b.classe==Blocos.Classe.OBJETO
        &&(cp==Blocos.Classe.VERBO||cp==Blocos.Classe.QUALIDADE
          ||cp==Blocos.Classe.SUJEITO))
      ||(b.classe==Blocos.Classe.LIGACAO&&cp==Blocos.Classe.VERBO);
     if(vence)quadro.palavras.set(i,
      new Blocos.Bloco(b.palavra,cp,"pos"));}}
  Hmm.Etiquetas etiquetas=hmm.etiquetar(frase);
  if(etiquetas.blocos.size()==quadro.palavras.size())
   for(int i=0;i<quadro.palavras.size();i++){
    Blocos.Bloco b=quadro.palavras.get(i);
    Blocos.Classe tag=etiquetas.blocos.get(i).classe;
    if(b.classe==Blocos.Classe.DESCONHECIDA
     &&tag!=Blocos.Classe.DESCONHECIDA)
     quadro.palavras.set(i,new Blocos.Bloco(b.palavra,tag,"hmm"));}
  return quadro;}
 /** 13.2: concordancia valida ANTES do reranking — candidata
  * grotesca ("eles dorme", "ela cansado") nem entra na escolha,
  * se sobrar pelo menos uma limpa. */
 public java.util.List<String>filtrarConcordancia(
   java.util.List<String>candidatas){
  if(candidatas==null||candidatas.size()<=1)return candidatas;
  java.util.List<String>limpas=new ArrayList<String>();
  for(String c:candidatas)
   if(c!=null&&analisarComPos(c,"conversa",null,null).concordanciaOk())
    limpas.add(c);
  return limpas.isEmpty()?candidatas:limpas;}
 /** Identidade no motor: sem IA, regras, o que ele faz. */
 public String identidade(String raw){
  String t=Normalizador.canonico(raw);
  if(t.matches(".*\\bvoce e (uma )?(ia|humano|humana|pessoa|chatgpt|gemini|claude|robo)\\b.*")
    ||t.equals("quem e voce")||t.equals("quem e vc"))
   return "não. Sou o yoio, um bot de regras — sem IA e sem modelo "
    +"de linguagem. Aprendo com a conversa e monto minhas frases "
    +"com o motor YIO-3.";
  if(t.matches("^(o que voce faz|o que vc faz|pra que voce serve|"
    +"para que voce serve|o que voce sabe fazer)\\??$"))
   return "eu converso, lembro de tu, pesquiso, resumo matéria, "
    +"traduzo, uso dicionário e aprendo palavra nova. Tudo por "
    +"regra, sem IA 🐰";
  return null;}
 /** Dor/machucado: pergunta detalhe antes de pesquisar, sem
  * diagnosticar. Emergencia continua no Perigo (192). */
 public String dor(String raw){
  String t=Normalizador.canonico(raw);
  if(t.contains("me machuquei")||t.contains("me machuquei")
    ||t.matches(".*\\b(machuquei|cai e|torci|queimei|cortei)\\b.*")
      &&t.length()<40)
   return "poxa, sinto muito 🐰 onde foi, como aconteceu e está "
    +"sangrando ou doendo muito? Me conta que eu pesquiso o "
    +"cuidado certo pra isso.";
  if(t.matches(".*\\bdor (de|na|no)\\b.*")||t.contains("estou com dor")
    ||t.contains("to com dor")||t.contains("tô com dor")){
   String onde=t.replaceAll(".*\\bdor (de|na|no) ","").replace("?","").trim();
   return "poxa, dor "+(onde.length()>0&&onde.length()<25?"de "+onde:"")
    +" é chato 🐰 descansa um pouco, bebe água e me conta: "
    +"começou quando e tá forte? Se piorar muito, procura um médico.";}
  return null;}
 /** "como se fala X em ingles": traducao curta conhecida, sem
  * cair na diccao (silabas) por engano. */
 public String traduzirPedido(String raw){
  String t=Normalizador.canonico(raw);
  java.util.regex.Matcher m=java.util.regex.Pattern.compile(
   "como se (fala|diz) (.+?) em (ingles|espanhol|frances)").matcher(t);
  if(!m.find())return null;
  String palavra=m.group(2).trim(),lingua=m.group(3);
  String[][]dic={{"obrigado","thank you","gracias","merci"},
   {"obrigada","thank you","gracias","merci"},
   {"oi","hi","hola","salut"},{"tchau","bye","adios","au revoir"},
   {"bom dia","good morning","buenos dias","bonjour"},
   {"boa noite","good night","buenas noches","bonne nuit"},
   {"por favor","please","por favor","s'il vous plait"},
   {"desculpa","sorry","perdon","pardon"},
   {"eu te amo","i love you","te quiero","je t'aime"}};
  int col=lingua.equals("ingles")?1:lingua.equals("espanhol")?2:3;
  for(String[]linha:dic)if(linha[0].equals(palavra))
   return "\""+palavra+"\" em "+lingua+" é \""+linha[col]+"\" 🐰";
  return null; // desconhecida: pesquisa/tradutor do app resolve
 }
 /** 13.2 memoria de verdade: "o que eu falei sobre X" busca no
  * indice FTS5 (fonte do app) e responde com o trecho real.
  * Sem fonte/sem achado, diz que nao achou — nao inventa. */
 public String perguntarMemoria(String raw){
  String t=Normalizador.canonico(raw);
  java.util.regex.Matcher m=java.util.regex.Pattern.compile(
   "(?:o que (?:eu|a gente) (?:falei|conversou|conversamos)|"
   +"lembra quando (?:eu )?falei|o que voce lembra) (?:sobre |de )?(.+?)\\??$")
   .matcher(t);
  if(!m.find())return null;
  String tema=m.group(1).trim();
  if(fonteMemoria==null)
   return "ainda não tenho busca na memória ligada aqui 🐰 "
    +"tenta !busca-local "+tema;
  java.util.List<String[]>achados=fonteMemoria.buscar(tema,3);
  // so trecho da pessoa, nao a propria pergunta de agora
  java.util.List<String[]>dela=new ArrayList<String[]>();
  for(String[]a:achados)
   if(a!=null&&a.length>=2&&"U".equals(a[0])
     &&!Normalizador.canonico(a[1]).equals(t))dela.add(a);
  if(dela.isEmpty())
   return "procurei na memória e não achei tu falando de "
    +tema+" 🐰 me conta de novo que eu guardo.";
  StringBuilder sb=new StringBuilder("lembro sim 🐰 tu falou:");
  for(String[]a:dela)
   sb.append("\n• ").append(BuscaLocal.trecho(a[1],tema,140));
  return sb.toString();}
 /** 13.2: antes de opinar/conversar, busca contexto relevante
  * no FTS5 e aquece tema/relacoes com o que a pessoa ja falou.
  * So leitura: nao grava nada novo nem ressuscita apagado
  * (apagado sai do indice na tela de memoria). */
 public int buscarContextoMemoria(String raw){
  if(fonteMemoria==null||raw==null||raw.trim().startsWith("!"))return 0;
  String tema=ehOpiniao(raw)?temaOpiniao(raw):null;
  if(tema==null||tema.length()==0){
   for(String w:Normalizador.tokens(raw))
    if(w.length()>3){tema=w;break;}}
  if(tema==null||tema.length()==0)return 0;
  int usados=0;
  try{
   for(String[]a:fonteMemoria.buscar(tema,3)){
    if(a==null||a.length<2||!"U".equals(a[0]))continue;
    if(Normalizador.canonico(a[1]).equals(Normalizador.canonico(raw)))
     continue;
    contextoLongo.observar(a[1]);relacoes.aprender(a[1]);usados++;}}
  catch(Throwable ignored){}
  return usados;}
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
  // 12.2/13.1: candidatas do Markovify (2/5/12), reranking
  java.util.List<String>candidatas=new ArrayList<String>();
  for(int i=0;i<variante.candidatas*3
      &&candidatas.size()<variante.candidatas;i++){
   String g=null;
   if(tema!=null&&tema.trim().length()>0)
    g=markovifyCache.makeSentenceWithStart(tema.trim().split(" ")[0],30);
   if(g==null)g=markovifyCache.makeSentence(40,0.5,8,5,16);
   if(g==null)g=markovifyCache.makeShortSentence(140);
   if(g!=null&&!candidatas.contains(g))candidatas.add(g);}
  if(candidatas.isEmpty())return null;
  java.util.List<String>vies=new ArrayList<String>(temaEntidadeSessao());
  if(tema!=null&&!vies.contains(tema))vies.add(tema);
  return Reranking.escolher(filtrarConcordancia(candidatas),vies,
   ultimasDuasRespostas(),blocos,dicionario);}
 /** Depois de aprender o sentido, Markov gera texto com a palavra. */
 public String montarComPalavra(String palavra){
  if(palavra==null||palavra.trim().length()==0)return null;
  semearDicionario(); // corpus do dicionario sustenta a montagem
  String g=montarTexto(palavra.trim(),12);
  if(g==null||!Normalizador.canonico(g)
    .contains(Normalizador.canonico(palavra.trim())))
   g=montarTexto(palavra.trim(),10);
  if(g==null||!Normalizador.canonico(g)
    .contains(Normalizador.canonico(palavra.trim()))){
   // 13.11 gerador preso na palavra aprendida
   Gerador.Resultado r=gerador.gerar(palavra.trim(),4);
   for(String f:r.frases)if(Montador.palavras(f).contains(
     Normalizador.canonico(palavra.trim()).split(" ")[0])){
    g=Character.toUpperCase(f.charAt(0))+f.substring(1)+".";break;}}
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
