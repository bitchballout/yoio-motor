package com.pedroca.yoio.motor;
import java.util.*;
/**
 * 10.6: inteligência de regra pra identificar a frase ANTES de agir.
 * 10.7: flexão comum é conhecida — "eu dormi nada" é conversa,
 * não vai ao Wikcionário pesquisar dormi/nada.
 * Três rotas, decididas por sinais com peso (sem IA, sem LLM):
 *
 *  PESQUISAR — pergunta/fato/notícia/entidade: vai pra pesquisa web.
 *  CONVERSAR — pessoal, opinião, saudação, reação, comando local:
 *              responde do cérebro (memória + Markov), sem pesquisar.
 *  PALAVRA   — conversa com palavra que ele não conhece: pesquisa o
 *              sentido no Wikcionário, aprende a palavra e depois o
 *              Markov gera texto usando o que aprendeu.
 *
 * "Conhecida" = está no dicionário privado, no vocabulário do
 * Montador (conversa/pesquisa cortada), nas palavras comuns daqui
 * ou é flexão de uma conhecida (comprei/comprando -> comprar).
 * Nome próprio com maiúscula no meio da frase não é palavra
 * desconhecida: é entidade, e entidade puxa pesquisa.
 *
 * 11.5: erro de digitação não é palavra nova. Antes de declarar
 * desconhecida, tenta corrigir contra o dicionário (Levenshtein +
 * Jaro-Winkler na Trie): "vc jgoa muito" e "kawaiiznho" viram
 * conversa conhecida, sem Wikcionário à toa. Correção só vale se
 * a forma corrigida for conhecida de verdade.
 */
public final class ClassificadorFrase{
 public enum Rota{PESQUISAR,CONVERSAR,PALAVRA}
 /** Quem sabe dizer se uma palavra canônica já é conhecida. */
 public interface Conhece{boolean conhece(String palavraCanonica);}
 /** Quem tenta corrigir erro de digitação (null = sem correção). */
 public interface Corrige{String corrigir(String palavraCanonica);}
 public static final class Resultado{
  public final Rota rota;public final double confianca;
  public final String motivo;public final String palavra;
  public final List<String>desconhecidas;
  /** Correções de digitação aplicadas: "jgoa->joga". */
  public final List<String>corrigidas;
  public final int pontosPesquisa,pontosConversa;
  /** Segundo voto (Naive Bayes): posterior pesquisar/conversar. */
  public final double bayesPesquisa,bayesConversa;
  Resultado(Rota r,double c,String m,String p,List<String>d,int pp,int pc){
   this(r,c,m,p,d,pp,pc,0,0,null);}
  Resultado(Rota r,double c,String m,String p,List<String>d,int pp,int pc,
    double bp,double bc,List<String>corr){
   rota=r;confianca=c;motivo=m;palavra=p;desconhecidas=d;
   pontosPesquisa=pp;pontosConversa=pc;
   bayesPesquisa=bp;bayesConversa=bc;
   corrigidas=corr==null?new ArrayList<String>():corr;}
  public String toString(){
   return rota+"("+confianca+"): "+motivo
    +(palavra!=null?" palavra="+palavra:"")
    +" [pesquisa="+pontosPesquisa+" conversa="+pontosConversa+"]";}}

 // Palavras de ligação e do dia a dia: nunca são "desconhecidas".
 private static final Set<String>COMUNS=new HashSet<String>(Arrays.asList(
  // ligação / pronome / advérbio
  "o","a","os","as","um","uma","uns","umas","de","do","da","dos","das","em","no","na","nos","nas",
  "por","pelo","pela","para","pra","pro","com","sem","sobre","entre","ate","apos","antes","depois",
  "que","qual","quais","quem","como","onde","quando","porque","quanto","quantos","quantas",
  "eu","voce","vc","ele","ela","eles","elas","meu","minha","meus","minhas","seu","sua","seus","suas",
  "me","te","lhe","isso","isto","aquilo","esse","essa","este","esta","esses","essas","aquele","aquela",
  "aqui","ali","la","ai","agora","hoje","ontem","amanha","sempre","nunca","ja","ainda","tambem",
  "muito","muita","muitos","muitas","pouco","pouca","mais","menos","bem","mal","so","apenas",
  "sim","nao","talvez","quase","logo","cedo","tarde","noite","dia","manha","vez","vezes",
  "tudo","nada","todo","toda","todos","todas","inteiro","inteira","qualquer",
  "nenhum","nenhuma","algum","alguma","tanto","tanta","tantos","tantas","algo","alguem","ninguem","cada","outro","outra","outros","outras","mesmo","mesma",
  "coisa","coisas","treco","negocio","tipo","jeito","forma","parte","lado","frente","tras","cima","baixo",
  "dentro","fora","perto","longe","junto","sozinho","sozinha","serio","verdade","mentira",
  // ser/estar/ter/ir e verbos do dia a dia (infinitivo; flexão resolve)
  "ser","estar","ter","haver","ir","vir","fazer","dizer","falar","saber","querer","poder","dever",
  "ver","olhar","ouvir","escutar","pensar","achar","acreditar","sentir","gostar","amar","odiar",
  "precisar","conseguir","tentar","começar","comecar","terminar","acabar","continuar","parar",
  "ficar","passar","chegar","sair","entrar","voltar","levar","trazer","pegar","deixar","colocar",
  "tirar","dar","receber","pedir","perguntar","responder","contar","mostrar","explicar","ensinar",
  "aprender","lembrar","esquecer","conhecer","entender","imaginar","criar","montar","escrever",
  "ler","jogar","brincar","comer","beber","dormir","acordar","trabalhar","estudar","morar","viver",
  "comprar","vender","pagar","ganhar","perder","abrir","fechar","ligar","desligar","usar","mexer",
  "ajudar","cuidar","esperar","procurar","achar","encontrar","buscar","pesquisar","mandar","enviar",
  "subir","descer","seguir","servir","vestir","repetir","preferir","oferecer",
  "agradecer","sonhar","descansar","cochilar","bocejar","acordar","levantar","deitar",
  "cagar","mijar","peidar","vomitar","tossir","espirrar","bocejar","roncar","chorar","rir","sorrir","gritar","cantar","dancar","correr","andar","sentar","levantar","cair",
  "machucar","doer","curar","sarar","quebrar","consertar","arrumar","baguncar","limpar","sujar",
  "mudar","trocar","virar","crescer","nascer","morrer","existir","acontecer","parecer","funcionar",
  "travar","carregar","baixar","instalar","atualizar","apagar","guardar","salvar","perder",
  // casa / corpo / comida / rua
  "casa","quarto","sala","cozinha","banheiro","porta","janela","rua","cidade","bairro","escola",
  "trabalho","loja","mercado","padaria","farmacia","hospital","parque","praia","campo","mato",
  "carro","onibus","moto","bicicleta","celular","computador","internet","wifi","tela","foto",
  "video","musica","filme","livro","jogo","dinheiro","comida","agua","cafe","pao","pizza","bolo",
  "cabeca","pe","mao","braco","perna","barriga","costas","dente","olho","ouvido","garganta",
  "corpo","cabelo","rosto","boca","nariz","coracao","sangue","osso","pele",
  "mae","pai","irmao","irma","filho","filha","amigo","amiga","gente","pessoa","homem","mulher",
  "menino","menina","crianca","cachorro","gato","passaro","peixe","arvore","flor","chuva","sol",
  "vento","calor","frio","tempo","hora","minuto","semana","mes","ano","segunda","terca","quarta",
  "quinta","sexta","sabado","domingo","janeiro","fevereiro","marco","abril","maio","junho",
  "julho","agosto","setembro","outubro","novembro","dezembro",
  // qualidade / sentimento
  "bom","boa","ruim","legal","chato","bonito","bonita","feio","grande","pequeno","pequena","novo",
  "nova","velho","velha","certo","errado","feliz","triste","cansado","cansada","doente","saudavel",
  "forte","fraco","rapido","devagar","facil","dificil","importante","estranho","engracado",
  "famoso","famosa","rico","pobre","caro","barato","cheio","vazio","aberto","fechado","pronto",
  "sozinho","junto","quente","gelado","molhado","seco","limpo","sujo","alto","baixo","longo",
  "curto","primeiro","segundo","ultimo","melhor","pior","maior","menor","igual","diferente",
  // conversa / gíria conhecida
  "oi","ola","opa","eai","valeu","obrigado","obrigada","tchau","beleza","blz","serio","nossa",
  "eita","uai","oxe","aff","affs","mds","kkk","kkkk","haha","ata","aham","entendi","entendeu",
  "sla","sei","la","tipo","assim","ne","ta","to","tava","vou","vai","vamos","bora","partiu",
  "divo","diva","mana","amg","vei","cara","mano","galera","pessoal","papo","reto","aura","farmar",
  "fofo","fofa","fofinho","fofinha","kawaii","kawaiizinho","kawaiizinha","lindo","linda","gracinha","cute",
  "lore","vibe","crush","ship","chance","sorte","azar","senha","conta","nome","idade","aniversario",
  "yoio","bot","regra","regras","cerebro","memoria","dicionario","vocabulario","markov","motor",
  "pesquisa","pergunta","resposta","palavra","frase","texto","historia","poema","comando","ajuda",
  "quiz","teste","treino","jogo","nivel","ponto","pontos","versao","atualizacao","download",
  "sono","cansaco","fome","sede","vontade","preguica","descanso","almoco","janta",
  "concordo","concordar","concorda","concordamos","concordancia","discordo","discordar",
  "comigo","contigo","consigo","mim","ti",
  "fechou","combinado","combinada",
  "lanche","banho","cama","cobertor","travesseiro","soneca","cochilo","madrugada",
  "brasil","brasileiro","portugues","ingles","pais","idioma","mundo","terra","ceu","mar","rio",
  "matematica","historia","geografia","ciencias","fisica","quimica","biologia","redacao",
  "horas","hora","ajuda","ajudar","estudar","prova","licao","dever","exercicio","conta","contar"));

 // Flexões irregulares/comuns que o corte de sufixo não resolve:
 // durmo (dormir), tinha (ter), disse (dizer), veio (vir)...
 private static final Set<String>FLEXOES=new HashSet<String>(Arrays.asList(
  "durmo","durma","durmam","tinha","tinham","tive","teve","tiveram","disse","disseram",
  "veio","vieram","vinha","vinham","dava","davam","dei","deu","deram","soube","souberam",
  "quis","quiseram","pude","puderam","trouxe","trouxeram","fiz","fez","fizeram","fui",
  "foi","foram","era","eram","sou","sao","estou","esta","estao","tava","tavam","vou",
  "vai","vao","sei","vejo","ouco","digo","faco","peco","consigo","sigo","quero","posso",
  "ponho","pus","pos","punha","mantenho","venho","tenho","tens","tem","temos","haja",
  "houve","dormi","comi","bebi","vivi","sai","cai","ri","vi","li","ouvi","pedi","senti"));
 private static final String[]SUFIXOS={
  // gerúndio/particípio
  "ando","endo","indo","ado","ido","ada","ida","ados","idas","adas","idas",
  // passado: dormi/comi/falei, dormiu/comeu/falou, dormimos, dormiram...
  "i","ei","ou","eu","iu","amos","emos","imos","aram","eram","iram","aste","este","iste",
  "astes","estes","istes","ava","avam","ia","iam",
  // subjuntivo/condicional/futuro: dormisse, falasse, dormiria, falarei
  "asse","esse","isse","assem","essem","issem","aria","eria","iria","ariam","eriam","iriam",
  "arei","erei","irei","ara","era","ira","ar","er","ir",
  // presente e plural/diminutivo/advérbio
  "a","e","o","as","es","is","am","em","ais","eis","mente","inho","inha","inhos","inhas",
  "ao","oes","oso","osa","osos","osas","avel","ivel","os","s"};

 /** Conhecida direto, por flexão ou por radical curto. */
 static boolean conhecida(String w,Conhece conhece){
  if(w==null||w.length()<4)return true;
  if(COMUNS.contains(w)||FLEXOES.contains(w))return true;
  String des=Leitura.desalongar(w);
  if(COMUNS.contains(des)||FLEXOES.contains(des))return true;
  if(conhece!=null&&(conhece.conhece(w)||conhece.conhece(des)))return true;
  // flexão: compre-i/compr-ando -> comprar; cas-as -> casa
  for(String suf:SUFIXOS){
   if(w.length()>suf.length()+2&&w.endsWith(suf)){
    String base=w.substring(0,w.length()-suf.length());
    // machuquei->machuc+ar, cheguei->cheg+ar, dormii->dormi
    for(String variante:Leitura.variantes(base))
     for(String fim:new String[]{"ar","er","ir","a","e","o",""}){
      String cand=variante+fim;
      if(COMUNS.contains(cand)||FLEXOES.contains(cand))return true;
      if(conhece!=null&&conhece.conhece(cand))return true;}}}
  return false;}

 private static boolean contem(String t,String...palavras){
  for(String p:palavras)
   if(t.matches(".*\\b"+p+"\\b.*"))return true;
  return false;}

 public static Resultado classificar(String raw,Conhece conhece){
  return classificar(raw,conhece,null);}
 public static Resultado classificar(String raw,Conhece conhece,Corrige corrige){
  String t=Leitura.desalongarFrase(Normalizador.canonico(raw));
  List<String>tokens=new ArrayList<String>();
  for(String w:t.split(" "))if(w.length()>0)tokens.add(w);
  int pesquisa=0,conversa=0;
  StringBuilder motivo=new StringBuilder();

  // ---- sinais de pesquisa (fato) ----
  if(t.matches("^(quem|qual|quais|quando|onde|como|porque|por que|quantos|quantas|o que|sera que|e verdade que)\\b.+")){
   pesquisa+=4;motivo.append("pergunta factual; ");}
  else if(contem(t,"quem","quando","onde","quantos","quantas")&&tokens.size()>=3){
   pesquisa+=2;motivo.append("interrogativa no meio; ");}
  if(raw!=null&&raw.contains("?")){pesquisa+=2;motivo.append("tem ?; ");}
  if(t.matches("^(pesquisa|pesquisar|busca|buscar|procura|procurar|me fala|fala sobre|conta sobre|explica|me explica|informacoes|dados sobre)\\b.+")){
   pesquisa+=5;motivo.append("pediu pesquisa; ");}
  if(contem(t,"morreu","nasceu","lancou","lancamento","ganhou","venceu","capital","preco",
     "noticias","novidades","album","filme novo","estreia","presidente","governo","eleicao",
     "campeonato","jogo de hoje","resultado","placar","clima","previsao","cotacao","dolar")){
   pesquisa+=2;motivo.append("assunto factual/noticia; ");}
  // entidade: maiúscula no meio da frase (SOPHIE, Brasil, Olivia)
  boolean entidade=false;
  java.util.Set<String>nomesProprios=new java.util.HashSet<String>();
  if(raw!=null){
   String[]partes=raw.trim().split("\\s+");
   for(int i=0;i<partes.length;i++){
    String p=partes[i].replaceAll("^[^\\p{L}]+|[^\\p{L}]+$","");
    boolean caixaAlta=p.length()>=3&&p.equals(p.toUpperCase(java.util.Locale.US))
     &&!p.equals(p.toLowerCase(java.util.Locale.US));
    if(p.length()>=3&&(i>0&&Character.isUpperCase(p.charAt(0))||caixaAlta)
       &&!COMUNS.contains(Normalizador.canonico(p))){
     entidade=true;nomesProprios.add(Normalizador.canonico(p));}}}
  if(entidade){pesquisa+=2;motivo.append("entidade nomeada; ");}

  // ---- sinais de conversa (não pesquisar) ----
  if(t.matches("^(oi|ola|opa|bom dia|boa tarde|boa noite|valeu|obrigado|obrigada|tchau|beleza|serio|nossa|eita|affs|mds|kkk+|ata|aham|entendi|sim|nao|ok|blz)( .{0,20})?$")){
   conversa+=5;motivo.append("saudacao/reacao; ");}
  // 11.7: concordar ("concordo", "ta bom" -> canonico "esta bom")
  // e conversa local, nunca pesquisa nem palavra desconhecida
  if(contem(t,"concordo","concordamos","discordo")
   ||t.matches("^(esta|ta) (bom|certo|combinado|fechado)( .{0,20})?$")){
   conversa+=5;motivo.append("concordancia; ");}
  if(t.matches("^(eu|to|estou|tava|vou|quero|preciso|penso|pensando|acho|sinto|fiquei|comprei|fui|vi|ouvi|sonhei|acordei|dormi|comi|bebi|trabalhei|estudei|joguei)\\b.*")
     ||contem(t,"pensando em","meu nome","me chamo","gosto de","nao gosto","odeio","meu aniversario",
        "moro em","tenho anos","minha favorita","meu favorito","to cansado","to feliz","to triste",
        "to cagando","me machuquei","quero criar","vou criar","sonhei")){
   conversa+=4;motivo.append("frase pessoal; ");}
  boolean opiniao=Motor.ehOpiniao(raw);
  if(opiniao){conversa+=5;motivo.append("opiniao monta; ");}
  // 12.5: cansaco/sono/tristeza de pessoa normal e conversa com
  // acolhimento, nunca pesquisa ("hoje estou cansada").
  boolean acolhimento=Acolhimento.detectar(raw)!=null;
  if(acolhimento){conversa+=5;motivo.append("acolhimento conversa; ");}
  boolean sobreYoio=(contem(t,"voce","yoio")&&contem(t,"nome","bot","regra","regras","cerebro","memoria",
     "dicionario","vocabulario","idade","humano","ia","aprendeu","pesquisa","sente","sentimento"))
     ||t.matches(".*\\b(qual (e )?(o )?seu nome|seu nome|seu modelo|sua idade|quantos anos voce|voce e (uma )?ia|quem e voce)\\b.*");
  if(sobreYoio){conversa+=4;motivo.append("sobre o proprio yoio; ");}
  boolean criativo=t.matches("^(faz|fazer|monta|montar|escreve|escrever|cria|criar|conta|contar|inventa|inventar)\\b.*")
     &&contem(t,"poema","historia","texto","frase","musica","lore","conto","verso","rima");
  if(criativo){conversa+=5;motivo.append("pedido criativo monta; ");}
  boolean conselho=t.matches(".*\\b(o que|como) eu (faco|posso|consigo|devo)\\b.*")
     ||t.matches(".*\\b(me ajuda|preciso de ajuda|o que fazer)\\b.*");
  if(conselho){conversa+=5;motivo.append("conselho pratico pessoal; ");}
  if(contem(t,"que horas","horas sao","que dia e hoje","data de hoje")){
   conversa+=5;motivo.append("hora/data local; ");}
  if(t.matches("^(nao|nunca|nem)\\b.*")&&contem(t,"dormi","comi","gosto","quero","consigo","sei","fui")){
   conversa+=4;motivo.append("negacao pessoal; ");}
  boolean comandoLocal=t.matches("^(quiz|teste|treino|treinar|proxima|continuar|ajuda|comandos|senha|chance|dado|moeda|sorteio|ship|status)\\b.*")
     ||(raw!=null&&raw.trim().startsWith("!"));
  if(comandoLocal){conversa+=5;motivo.append("comando local; ");}
  if(tokens.size()<=2&&pesquisa<4){conversa+=2;motivo.append("frase curta; ");}

  // ---- palavras desconhecidas ----
  List<String>desconhecidas=new ArrayList<String>();
  List<String>corrigidas=new ArrayList<String>();
  for(String w:tokens){
   if(w.length()<4)continue;
   if(w.matches("[0-9]+"))continue;
   if(conhecida(w,conhece))continue;
   // nome próprio não é palavra pra dicionário: é entidade
   if(nomesProprios.contains(w))continue;
   // 11.5: erro de digitação corrigido pra palavra conhecida
   // não é palavra nova ("jgoa"->"joga", "kawaiiznho"->"kawaiizinho")
   if(corrige!=null){
    String c=corrige.corrigir(w);
    if(c!=null&&!c.equals(w)&&conhecida(c,conhece)){
     String registro=w+"->"+c;
     if(!corrigidas.contains(registro))corrigidas.add(registro);
     continue;}}
   if(!desconhecidas.contains(w))desconhecidas.add(w);}
  if(!corrigidas.isEmpty())
   motivo.append("digitacao corrigida: ")
    .append(String.join(", ",corrigidas)).append("; ");
  // palavra mais longa = a que mais provavelmente ele não entendeu
  String palavra=null;
  for(String w:desconhecidas)
   if(palavra==null||w.length()>palavra.length())palavra=w;

  // ---- decisão ----
  if(opiniao||sobreYoio||comandoLocal||criativo||conselho||acolhimento)palavra=null;
  Rota rota;String palavraRota=null;
  // 12.5: opiniao/acolhimento sao conversa por definicao. Antes
  // "o que voce acha de musica pop?" somava pergunta factual + ?
  // (6) contra opiniao (5) e caia em PESQUISAR.
  if(opiniao||acolhimento)rota=Rota.CONVERSAR;
  else if(pesquisa>=4&&pesquisa>conversa){
   rota=Rota.PESQUISAR;}
  else if(palavra!=null&&conversa>=pesquisa){
   rota=Rota.PALAVRA;palavraRota=palavra;
   motivo.append("palavra desconhecida: ").append(palavra).append("; ");}
  else if(pesquisa>conversa&&pesquisa>=3){
   rota=Rota.PESQUISAR;}
  else if(palavra!=null&&pesquisa<4){
   rota=Rota.PALAVRA;palavraRota=palavra;
   motivo.append("palavra desconhecida: ").append(palavra).append("; ");}
  else rota=Rota.CONVERSAR;

  // ---- segundo voto: Naive Bayes desempata placar apertado ----
  // Sinais com peso mandam quando sao fortes; quando pesquisa e
  // conversa ficam a ate 2 pontos, o posterior do Bayes (treinado
  // em exemplos de frase) decide se passar de 0.80. Palavra
  // desconhecida e rotas protegidas (opiniao/yoio/comando/criativo/
  // conselho) nunca sao viradas pelo Bayes.
  Map<String,Double>bayes=NaiveBayes.rotas().probabilidades(t);
  double bayesPesquisa=bayes.containsKey("pesquisar")
   ?bayes.get("pesquisar"):0;
  double bayesConversa=bayes.containsKey("conversar")
   ?bayes.get("conversar"):0;
  boolean protegido=opiniao||sobreYoio||comandoLocal||criativo||conselho||acolhimento;
  // frase factual com palavra que ele ainda nao conhece ("preco do
  // dolar", "resultado do campeonato") e pesquisa, nao Wikcionario:
  // sinal factual + Bayes muito confiante viram a rota
  if(!protegido&&rota==Rota.PALAVRA&&pesquisa>=2&&conversa==0
   &&bayesPesquisa>=0.90){
   rota=Rota.PESQUISAR;palavraRota=null;
   motivo.append("bayes: fato com palavra nova pesquisa; ");}
  else if(!protegido&&palavra==null&&Math.abs(pesquisa-conversa)<=2){
   if(rota==Rota.CONVERSAR&&pesquisa>=2&&bayesPesquisa>=0.80){
    rota=Rota.PESQUISAR;
    motivo.append("bayes desempatou pra pesquisa; ");}
   else if(rota==Rota.PESQUISAR&&conversa>=2&&bayesConversa>=0.80){
    rota=Rota.CONVERSAR;
    motivo.append("bayes desempatou pra conversa; ");}}
  int total=Math.max(1,pesquisa+conversa);
  double confianca=rota==Rota.PESQUISAR?(double)pesquisa/total
   :rota==Rota.PALAVRA?0.75:(double)Math.max(conversa,1)/total;
  if(motivo.length()==0)motivo.append("sem sinal forte: conversa");
  return new Resultado(rota,Math.min(1.0,confianca),
   motivo.toString().trim(),palavraRota,desconhecidas,pesquisa,conversa,
   bayesPesquisa,bayesConversa,corrigidas);}
 private ClassificadorFrase(){}}
