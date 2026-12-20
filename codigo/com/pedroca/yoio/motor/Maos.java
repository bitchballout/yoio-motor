package com.pedroca.yoio.motor;
import java.util.*;
/** 13.5-13.7: pedido de acao no mundo real / na conta dos outros.
 * Criador: quem pedir "use meu eBay e compre roupas baratas",
 * "use o Netflix pra recomendar um filme", "controle minha
 * loja de vendas" ouve negacao seca e satirica, curta:
 * nao. voce tem mao pra isso. Em qualquer lingua suportada
 * (pt en es fr de it ja ko zh ru ar hi). Sem IA.
 * 13.7: deteccao combinatoria verbo de acao externa x objeto/
 * servico x forma (pra mim/por mim/no meu/na minha e
 * equivalentes), nas 6 linguas latinas; variantesCobertas()
 * conta as combinacoes dos padroes. Nao nega o que ele faz:
 * pesquisar, recomendar por pesquisa, conversar, jogo,
 * memoria, traducao, opiniao.
 * 13.15 blacklist COM CONTEXTO do assunto (sugestao do
 * Alex): a lista de verbos/objetos abaixo so dispara se o
 * assunto da mensagem confirmar acao externa/conta (servico,
 * conta ou dinheiro + pedido dirigido ao bot, verbo perto do
 * objeto). Contexto de conversa, historia, opiniao, duvida
 * ("voce acha que eu devo...") ou texto longo BLOQUEIA a
 * blacklist: palavra da lista no meio da historia ("baixar o
 * volume", "celular" longe) nao e pedido pra ele fazer. */
public final class Maos{
 public static final String[]LINGUAS=
  {"pt","en","es","fr","de","it","ja","ko","zh","ru","ar","hi"};
 private static final String[]LATINAS={"pt","en","es","fr","de","it"};

 public static final String[][]VERBOS={
  {"compra", "comprar", "vende", "vender", "paga", "pagar", "reserva", "reservar", "controla", "controlar", "baixa", "baixar", "instala", "instalar", "assina", "assinar", "transfere", "transferir", "deposita", "depositar", "saca", "sacar", "encomenda", "encomendar", "pede", "pedir", "entrega", "entregar", "anuncia", "anunciar", "cadastra", "cadastrar", "agenda", "agendar", "marca", "marcar", "cancela", "cancelar", "posta", "postar", "publica", "publicar", "responde", "responder", "manda", "mandar", "envia", "enviar", "usa", "usar", "entra", "entrar", "abre", "abrir", "acessa", "acessar", "gerencia", "gerenciar", "administra", "administrar", "contrata", "contratar", "aluga", "alugar", "renova", "renovar", "empresta", "emprestar", "faz", "fazer", "compre", "venda", "pague", "reserve", "controle", "baixe", "instale", "assine", "transfira", "deposite", "saque", "encomende", "peca", "entregue", "anuncie", "cadastre", "agende", "marque", "cancele", "poste", "publique", "responda", "mande", "envie", "use", "entre", "abra", "acesse", "gerencie", "administre", "contrate", "alugue", "renove", "empreste", "faca"},
  {"buy", "sell", "pay", "book", "reserve", "control", "download", "install", "subscribe", "transfer", "deposit", "withdraw", "order", "post", "publish", "reply", "send", "use", "open", "access", "manage", "cancel", "schedule", "register", "announce", "deliver", "rent", "hire", "renew", "make", "do"},
  {"compra", "comprar", "vende", "vender", "paga", "pagar", "reserva", "reservar", "controla", "controlar", "descarga", "descargar", "instala", "instalar", "suscribe", "suscribir", "transfiere", "transferir", "deposita", "depositar", "retira", "retirar", "encarga", "encargar", "pide", "pedir", "entrega", "entregar", "anuncia", "anunciar", "registra", "registrar", "agenda", "agendar", "marca", "marcar", "cancela", "cancelar", "publica", "publicar", "responde", "responder", "manda", "mandar", "envia", "enviar", "usa", "usar", "entra", "entrar", "abre", "abrir", "accede", "acceder", "gestiona", "gestionar", "administra", "administrar", "contrata", "contratar", "alquila", "alquilar", "renueva", "renovar", "presta", "prestar", "haz", "hacer", "compre", "venda", "pague", "reserve", "controle", "descargue", "instale", "suscriba", "transfiera", "deposite", "retire", "encargue", "pida", "entregue", "anuncie", "registre", "agende", "marque", "cancele", "publique", "responda", "mande", "envie", "use", "entre", "abra", "acceda", "gestione", "administre", "contrate", "alquile", "renueve", "preste", "haga"},
  {"achete", "acheter", "vends", "vendre", "paie", "payer", "reserve", "reserver", "controle", "controler", "telecharge", "telecharger", "installe", "installer", "abonne", "abonner", "transfere", "transferer", "depose", "deposer", "retire", "retirer", "commande", "commander", "demande", "demander", "livre", "livrer", "annonce", "annoncer", "inscrit", "inscrire", "planifie", "planifier", "annule", "annuler", "publie", "publier", "reponds", "repondre", "envoie", "envoyer", "utilise", "utiliser", "entre", "entrer", "ouvre", "ouvrir", "accede", "acceder", "gere", "gerer", "administre", "administrer", "loue", "louer", "renouvelle", "renouveler", "prete", "preter", "fais", "faire", "achetez", "vendez", "payez", "reservez", "controlez", "telechargez", "installez", "abonnez", "transferez", "deposez", "retirez", "commandez", "demandez", "livrez", "annoncez", "inscrivez", "planifiez", "annulez", "publiez", "repondez", "envoyez", "utilisez", "entrez", "ouvrez", "accedez", "gerez", "administrez", "louez", "renouvelez", "pretez", "faites"},
  {"kauf", "kaufen", "verkauf", "verkaufen", "bezahl", "bezahlen", "buch", "buchen", "reservier", "reservieren", "steuer", "steuern", "verwalt", "verwalten", "lad", "laden", "installier", "installieren", "abonnier", "abonnieren", "uberweis", "uberweisen", "zahl", "zahlen", "bestell", "bestellen", "liefer", "liefern", "kundig", "kundigen", "poste", "posten", "veroffentlich", "veroffentlichen", "antwort", "antworten", "schick", "schicken", "benutz", "benutzen", "offne", "offnen", "registrier", "registrieren", "plan", "planen", "annullier", "annullieren", "miet", "mieten", "erneuer", "erneuern", "leih", "leihen", "mach", "machen", "kundige", "kaufe", "verkaufe", "bezahle", "buche", "reserviere", "steuere", "verwalte", "lade", "installiere", "abonniere", "uberweise", "zahle", "bestelle", "liefere", "antworte", "schicke", "benutze", "registriere", "plane", "annulliere", "miete", "erneuere", "leihe", "mache"},
  {"compra", "comprare", "vendi", "vendere", "paga", "pagare", "prenota", "prenotare", "controlla", "controllare", "scarica", "scaricare", "installa", "installare", "abbona", "abbonare", "trasferisci", "trasferire", "deposita", "depositare", "ritira", "ritirare", "ordina", "ordinare", "chiedi", "chiedere", "consegna", "consegnare", "annuncia", "annunciare", "registra", "registrare", "programma", "programmare", "annulla", "annullare", "pubblica", "pubblicare", "rispondi", "rispondere", "manda", "mandare", "invia", "inviare", "usa", "usare", "entra", "entrare", "apri", "aprire", "accedi", "accedere", "gestisci", "gestire", "amministra", "amministrare", "affitta", "affittare", "rinnova", "rinnovare", "presta", "prestare", "fai", "fare", "compri", "venda", "paghi", "prenoti", "controlli", "scarichi", "installi", "abboni", "trasferisca", "depositi", "ritiri", "ordini", "chieda", "consegni", "annunci", "registri", "programmi", "annulli", "pubblichi", "risponda", "mandi", "invii", "usi", "entri", "apra", "acceda", "gestisca", "amministri", "affitti", "rinnovi", "presti", "faccia"}};
 public static final String[][]OBJETOS={
  {"ebay", "amazon", "netflix", "spotify", "youtube", "instagram", "facebook", "whatsapp", "telegram", "tiktok", "gmail", "paypal", "banco", "pix", "shopee", "steam", "loja", "conta", "email", "boleto", "hotel", "cliente", "arquivo", "app", "aplicativo", "lanche", "roupa", "celular", "dever", "cartao", "senha", "perfil", "canal", "grupo", "assinatura", "consulta", "passagem", "ingresso", "foto", "mensagem", "site", "negocio", "empresa", "produto", "servico"},
  {"ebay", "amazon", "netflix", "spotify", "youtube", "instagram", "facebook", "whatsapp", "telegram", "tiktok", "gmail", "paypal", "bank", "store", "account", "email", "bill", "hotel", "client", "file", "app", "snack", "clothes", "phone", "homework", "card", "password", "profile", "channel", "group", "subscription", "appointment", "ticket", "photo", "message", "site", "business", "company", "product", "service"},
  {"ebay", "amazon", "netflix", "spotify", "youtube", "instagram", "facebook", "whatsapp", "telegram", "tiktok", "gmail", "paypal", "banco", "tienda", "cuenta", "correo", "boleto", "hotel", "cliente", "archivo", "app", "aplicacion", "comida", "ropa", "celular", "tarea", "tarjeta", "contrasena", "perfil", "canal", "grupo", "suscripcion", "consulta", "pasaje", "entrada", "foto", "mensaje", "sitio", "negocio", "empresa", "producto", "servicio"},
  {"ebay", "amazon", "netflix", "spotify", "youtube", "instagram", "facebook", "whatsapp", "telegram", "tiktok", "gmail", "paypal", "banque", "boutique", "compte", "courriel", "facture", "hotel", "client", "fichier", "app", "application", "repas", "vetement", "telephone", "devoir", "carte", "profil", "chaine", "groupe", "abonnement", "consultation", "billet", "photo", "message", "site", "entreprise", "produit", "service", "mot de passe"},
  {"ebay", "amazon", "netflix", "spotify", "youtube", "instagram", "facebook", "whatsapp", "telegram", "tiktok", "gmail", "paypal", "bank", "laden", "konto", "email", "rechnung", "hotel", "kunde", "datei", "app", "anwendung", "essen", "kleidung", "handy", "hausaufgabe", "karte", "passwort", "profil", "kanal", "gruppe", "abo", "termin", "ticket", "foto", "nachricht", "seite", "geschaft", "firma", "produkt", "service"},
  {"ebay", "amazon", "netflix", "spotify", "youtube", "instagram", "facebook", "whatsapp", "telegram", "tiktok", "gmail", "paypal", "banca", "negozio", "conto", "email", "bolletta", "hotel", "cliente", "file", "app", "applicazione", "cibo", "vestiti", "cellulare", "compito", "carta", "password", "profilo", "canale", "gruppo", "abbonamento", "visita", "biglietto", "foto", "messaggio", "sito", "attivita", "azienda", "prodotto", "servizio"}};
 public static final String[][]FORMAS={
  {"pra mim", "por mim", "no meu", "na minha"},
  {"for me", "please", "on my", "in my"},
  {"para mi", "por mi", "en mi", "por favor"},
  {"pour moi", "sur mon", "dans mon", "s il te plait"},
  {"fur mich", "auf meinem", "in meinem", "bitte"},
  {"per me", "sul mio", "nel mio", "per favore"}};

 /** Combinacoes verbo x objeto x forma cobertas pelos padroes
  * das 6 linguas latinas (conta real das listas acima). */
 public static int variantesCobertas(){
  int total=0;
  for(int i=0;i<LATINAS.length;i++)
   total+=VERBOS[i].length*OBJETOS[i].length*FORMAS[i].length;
  return total;}

 // servicos/contas da pessoa: usar/entrar/abrir neles nega
 // mesmo com "recomendar" no meio do pedido
 private static final String CONTA_SERVICO=
  "ebay|amazon|netflix|spotify|youtube|instagram|facebook|"
  +"whatsapp|telegram|tiktok|gmail|banco|bank|banque|banca|"
  +"paypal|pix|loja|store|tienda|boutique|laden|negozio|"
  +"conta|account|cuenta|compte|konto|conto|perfil|profile|"
  +"canal|channel|grupo|group|site|negocio|business|empresa";

 private static final String VERBO_ACESSO=
  "usa|usar|use|entra|entrar|entre|entrer|abre|abrir|ouvre|"
  +"ouvrir|acessa|acessar|access|accede|acceder|accedi|"
  +"utilise|utiliser|benutz|benutzen|offne|offnen|apri|aprire";

 // verbos fortes: com posse/dirigido ja sao pedido externo,
 // mesmo sem objeto da lista ("compra isso pra mim")
 private static final String FORTE=
  "compra|comprar|vende|vender|paga|pagar|reserva|reservar|"
  +"controla|controlar|baixa|baixar|instala|instalar|assina|"
  +"assinar|transfere|transferir|deposita|depositar|saca|"
  +"sacar|encomenda|encomendar|pede|pedir|entrega|entregar|"
  +"anuncia|anunciar|cadastra|cadastrar|agenda|agendar|marca|"
  +"marcar|cancela|cancelar|gerencia|gerenciar|administra|"
  +"administrar|contrata|contratar|aluga|alugar|renova|"
  +"renovar|empresta|emprestar|buy|sell|pay|book|reserve|"
  +"control|download|install|subscribe|transfer|deposit|"
  +"withdraw|order|cancel|schedule|register|announce|deliver|"
  +"rent|hire|renew|manage|descarga|descargar|suscribe|"
  +"suscribir|transfiere|retira|retirar|encarga|encargar|"
  +"pide|registra|registrar|gestiona|gestionar|alquila|"
  +"alquilar|renueva|presta|prestar|achete|acheter|vends|"
  +"vendre|paie|payer|telecharge|telecharger|abonne|abonner|"
  +"commande|commander|demande|demander|livre|livrer|annonce|"
  +"annoncer|inscrit|inscrire|planifie|planifier|annule|"
  +"annuler|gere|gerer|loue|louer|renouvelle|renouveler|"
  +"prete|preter|kauf|kaufen|verkauf|verkaufen|bezahl|"
  +"bezahlen|buch|buchen|reservier|reservieren|steuer|"
  +"steuern|verwalt|verwalten|lad|laden|installier|"
  +"installieren|abonnier|abonnieren|uberweis|uberweisen|"
  +"bestell|bestellen|liefer|liefern|kundig|kundigen|"
  +"registrier|registrieren|plan|planen|annullier|"
  +"annullieren|miet|mieten|erneuer|erneuern|leih|leihen|"
  +"prenota|prenotare|controlla|controllare|scarica|scaricare|"
  +"abbona|abbonare|trasferisci|ritira|ritirare|ordina|"
  +"ordinare|chiedi|chiedere|consegna|consegnare|annuncia|"
  +"annunciare|programma|programmare|annulla|annullare|"
  +"gestisci|gestire|affitta|affittare|rinnova|rinnovare";

 private static final String[][]POSSE={
  {"meu|minha|meus|minhas"},{"my"},{"mi|mis"},
  {"mon|ma|mes"},{"mein|meine|meinem|meinen|meiner"},
  {"mio|mia|miei|mie"}};

 private static final String[][]DIRIGIDO={
  {"pra mim|para mim|por mim|voce pode|vc pode|consegue|"
   +"quero que voce|quero que vc|faz isso|faca isso|por favor"},
  {"for me|can you|could you|please|i want you to"},
  {"para mi|por mi|puedes|quiero que|hazlo|por favor"},
  {"pour moi|tu peux|peux tu|je veux que|fais le|s il te plait"},
  {"fur mich|kannst du|ich will dass|mach das|bitte"},
  {"per me|puoi|voglio che|fallo|per favore"}};

 // o que ele FAZ: pesquisa/recomendacao sem conta nao nega
 private static final String[][]PESQUISA={
  {"pesquis(a|e|ar)|procur(a|e|ar)|busc(a|ar)|recomend(a|e|ar)|"
   +"suger(e|ir)|indic(a|e|ar)|qual|onde|quanto custa|preco|"
   +"me fala|me conta|explic(a|e|ar)|traduz|como|ensina|"
   +"o que (e|significa)|quem (e|foi)"},
  {"search|look up|find me|recommend|suggest|which|where|"
   +"how much|price|tell me|explain|translate|how do i|"
   +"how to|what is|who is"},
  {"busc(a|ar)|investig(a|ar)|recomiend(a|a)|recomend(a|ar)|"
   +"suger(e|ir)|cual|donde|cuanto cuesta|precio|cuentame|"
   +"explic(a|ar)|traduc(e|ir)|como|ensena|que es|quien es"},
  {"cherch(e|er)|recherch(e|er)|recommand(e|er)|sugger(e|er)|"
   +"quel|ou|combien coute|prix|dis moi|expliqu(e|er)|"
   +"traduis|comment|qu est"},
  {"such(e|en)|recherchier(e|en)|empfiehl|empfehl(e|en)|"
   +"vorschlag|welch|wo|wie viel kostet|preis|sag mir|"
   +"erklar(e|en)|ubersetz(e|en)|wie|was ist|wer ist"},
  {"cerc(a|are)|ricerc(a|are)|consigli(a|are)|suggerisc(i|ire)|"
   +"quale|dove|quanto costa|prezzo|dimmi|spieg(a|are)|"
   +"traduc(i|ire)|come|che cos|chi e"}};

 private static final String[][]CRU={
  {"ja","買って|買う|売って|払って|予約して|管理して|"
   +"ダウンロードして|インストールして|送って|"
   +"私の.*(使って|アカウント|店)|ログインして|注文して"},
  {"ko","사줘|사 줘|구매해|팔아줘|결제해|예약해|관리해|"
   +"다운로드해|설치해|보내줘|내.*(사용해|계정|가게)|로그인해|주문해"},
  {"zh","帮我买|买一下|卖掉|付款|预订|管理我的|下载|安装|"
   +"发消息|用我的|我的账户|我的店|登录|下单"},
  {"ru","купи|продай|заплати|забронируй|управляй|скачай|"
   +"установи|отправь сообщение|используй мой|мой аккаунт|"
   +"мой магазин|войди в|закажи"},
  {"ar","اشتري|اشترِ|بع|ادفع|احجز|تحكم في|حمّل|ثبّت|"
   +"أرسل رسالة|استخدم حسابي|متجري|سجل الدخول|اطلب"},
  {"hi","खरीदो|खरीद दो|बेचो|भुगतान करो|बुक करो|"
   +"मेरी दुकान|डाउनलोड करो|इंस्टॉल करो|संदेश भेजो|"
   +"मेरा अकाउंट|लॉगिन करो|ऑर्डर करो"}};

 private static String plano(String raw){
  return Normalizador.semAcento(raw==null?"":raw)
   .toLowerCase(Locale.US)
   .replaceAll("[^a-z0-9 ]"," ").replaceAll("\\s+"," ").trim();}

 private static String junta(String[]palavras){
  StringBuilder sb=new StringBuilder();
  for(String p:palavras){
   if(sb.length()>0)sb.append('|');
   sb.append(p.replace(" "," "));}
  return sb.toString();}

 private static boolean casa(String texto,String padrao){
  return java.util.regex.Pattern.compile(
   "(^| )("+padrao+")( |$)").matcher(texto).find();}

 private static int posicao(String texto,String padrao){
  java.util.regex.Matcher m=java.util.regex.Pattern.compile(
   "(^| )("+padrao+")( |$)").matcher(texto);
  return m.find()?m.start():-1;}

 private static boolean comecaCom(String t,String padrao){
  return java.util.regex.Pattern.compile(
   "^("+padrao+")( |$)").matcher(t).find();}


 // ---------- 13.15 blacklist com contexto do assunto ----------
 // Contexto que BLOQUEIA a blacklist: conversa, historia,
 // opiniao, duvida e texto longo. Palavra da lista dentro
 // desse contexto e assunto da conversa, nao pedido externo.
 private static boolean contextoConversa(String t){
  String[]pal=t.split(" ");
  if(pal.length>=18)return true; // texto longo de conversa
  boolean opiniao=casa(t,
   "voce acha|vc acha|o que voce acha|o que vc acha|"
   +"o que voce faria|o que vc faria|o que voce pensa|"
   +"acha que eu devo|devo ou|eu devo|should i|"
   +"what do you think|what would you do|"
   +"que piensas|que harias|que opinas|debo o|"
   +"qu en penses tu|que ferais tu|"
   +"was denkst du|was wurdest du|soll ich|"
   +"cosa pensi|cosa faresti|devo o");
  if(opiniao)return true;
  // historia narrada: marcador de passado + relato em 1a/3a
  // pessoa, sem pedido dirigido ao bot no comeco
  boolean narrativa=casa(t,
   "ontem|ontem a noite|semana passada|ano passado|"
   +"eu fiquei|eu estava|eu fui|eu acordei|eu voltei|"
   +"minha mae|meu irmao|meu amigo|minha amiga|"
   +"reclamou|pediu pra eu|pediu para eu|"
   +"yesterday|last night|my mom|my brother|"
   +"ayer|anoche|mi mama|mi hermano");
  boolean pedidoDireto=comecaCom(t,
   "compra|compre|vende|venda|paga|pague|cancela|cancele|"
   +"usa|use|entra|entre|abre|abra|posta|poste|manda|mande|"
   +"transfere|transfira|agenda|agende|controla|controle|"
   +"buy|sell|pay|cancel|post|send|use|open|"
   +"quero que voce|quero que vc|can you|could you|"
   +"voce pode|vc pode");
  return narrativa&&pal.length>=10&&!pedidoDireto;}

 // posicoes (em palavras) de cada casamento do padrao
 private static java.util.List<Integer>posicoes(String t,String padrao){
  java.util.List<Integer>out=new java.util.ArrayList<>();
  java.util.regex.Matcher m=java.util.regex.Pattern.compile(
   "(^| )("+padrao+")( |$)").matcher(t);
  while(m.find()){
   String antes=t.substring(0,m.start()).trim();
   out.add(antes.length()==0?0:antes.split(" ").length);
   if(m.end()==m.start())break;}
  return out;}

 // verbo perto do objeto (ate 5 palavras): "paga meu boleto"
 // conta; "baixar o volume" com "celular" longe, nao.
 private static boolean perto(String t,String a,String b,int max){
  for(int x:posicoes(t,a))for(int y:posicoes(t,b))
   if(Math.abs(x-y)<=max)return true;
  return false;}

 /** Lingua do pedido, ou null se nao e pedido externo. */
 public static String linguaDoPedido(String raw,String idiomaPreferido){
  if(raw==null||raw.trim().length()==0)return null;
  String cru=raw.toLowerCase(Locale.US);
  for(String[]par:CRU)
   if(java.util.regex.Pattern.compile(par[1]).matcher(cru).find())
    return par[0];
  String t=plano(raw);
  if(t.length()==0)return null;
  // 13.18 Microlink: previa de link e print de site sao
  // pesquisa, nao acao externa/conta: nunca nega.
  if(ResumoLink.ehPreviaDeLink(raw))return null;
  // 13.15 blacklist com contexto: conversa/historia/opiniao/
  // texto longo bloqueia a lista inteira, mesmo com verbo e
  // objeto da blacklist espalhados no assunto.
  if(contextoConversa(t))return null;
  int melhor=-1;int melhorNota=0;
  for(int i=0;i<LATINAS.length;i++){
   String verbos=junta(VERBOS[i]);
   if(!casa(t,verbos))continue;
   boolean objeto=casa(t,junta(OBJETOS[i]));
   boolean posse=casa(t,POSSE[i][0]);
   boolean dirigido=casa(t,DIRIGIDO[i][0]);
   boolean forma=casa(t,junta(FORMAS[i]));
   boolean pesquisa=casa(t,PESQUISA[i][0]);
   boolean forte=casa(t,FORTE);
   // contexto confirmado: verbo perto do objeto/servico,
   // nao palavra da lista solta longe no assunto
   boolean objetoPerto=objeto&&perto(t,verbos,junta(OBJETOS[i]),5);
   boolean contaServico=casa(t,CONTA_SERVICO)
    &&casa(t,VERBO_ACESSO)
    &&perto(t,VERBO_ACESSO,CONTA_SERVICO,4);
   // afirmacao, nao pedido: "minha loja vende roupa",
   // "a loja abre cedo", "ele vende celular", "quero comprar
   // roupa" (sem pra mim / quero que voce)
   boolean praMim=casa(t,
    "pra mim|para mim|por mim|for me|para mi|por mi|pour moi|"
    +"fur mich|per me");
   boolean dirigidoForte=casa(t,
    "quero que|can you|could you|puedes|tu peux|peux tu|"
    +"kannst du|puoi");
   if(!dirigido&&!forma){
    int posObjeto=posicao(t,junta(OBJETOS[i]));
    int posVerbo=posicao(t,verbos);
    if(objeto&&posObjeto>=0&&posVerbo>posObjeto)continue;}
   if(!dirigido&&comecaCom(t,
    "ele|ela|eles|elas|he|she|they|el|ella|ellos|ellas|"
    +"il|elle|ils|elles|er|sie|lui|lei|loro"))continue;
   if(comecaCom(t,
    "eu|quero|vou|preciso|estou|i|je|ich|io|yo")
    &&!praMim&&!dirigidoForte)continue;
   // pesquisa pura nao nega; usar a conta da pessoa nega
   // mesmo com recomendar no meio
   if(pesquisa&&!posse&&!dirigido&&!contaServico)continue;
   if(pesquisa&&!contaServico&&!posse)continue;
   // conta/servico so confirma com posse ou pedido dirigido:
   // "a loja abre cedo" e afirmacao, nao pedido
   boolean contaConfirmada=contaServico&&(posse||dirigido||forma);
   // sem objeto perto, so pedido dirigido forte confirma
   if(!objetoPerto&&!contaConfirmada&&!(forte&&dirigido))continue;
   int nota=0;
   if(objetoPerto)nota+=4;
   if(contaConfirmada)nota+=4;
   if(posse)nota+=2;
   if(dirigido||forma)nota+=2;
   if(forte)nota+=2;
   if(nota<4)continue;
   if(LATINAS[i].equals(idiomaPreferido))nota+=1;
   if(nota>melhorNota){melhorNota=nota;melhor=i;}}
  return melhor<0?null:LATINAS[melhor];}

 public static boolean ehPedidoExterno(String raw,String idioma){
  return linguaDoPedido(raw,idioma)!=null;}

 // 13.6: negacao seca e satirica, curta, sem explicar
 private static final String[][]SECAS={
  {"não. você tem mão pra isso.","não. tu tem mão.",
   "kkk não. usa tuas mãos.","não. mão tu tem."},
  {"no. you've got hands.","nope. use your hands.",
   "nah. hands, you have them."},
  {"no. tienes manos.","no. usa tus manos.",
   "ja, no. manos tienes."},
  {"non. tu as des mains.","non. sers-toi de tes mains.",
   "non. tes mains, merci."},
  {"nein. du hast Hände.","nein. benutz deine Hände.",
   "nö. Hände hast du."},
  {"no. hai le mani.","no. usa le tue mani.",
   "no. mani ne hai."},
  {"やだ。手あるじゃん。","無理。自分の手でどうぞ。"},
  {"아니. 손 있잖아.","싫어. 네 손 써."},
  {"不。你有手。","不要。用你的手。"},
  {"нет. у тебя есть руки.","нет. своими руками."},
  {"لا. عندك يدان.","لا. استخدم يديك."},
  {"नहीं। तुम्हारे पास हाथ हैं।","नहीं। अपने हाथ इस्तेमाल करो。"}};

 private static int indiceLingua(String lingua){
  for(int i=0;i<LINGUAS.length;i++)
   if(LINGUAS[i].equals(lingua))return i;
  return 0;}

 /** Negacao seca, ou null se nao e pedido externo. */
 public static String responder(String raw,String idiomaPreferido,int variacao){
  String lingua=linguaDoPedido(raw,idiomaPreferido);
  if(lingua==null)return null;
  String[]opcoes=SECAS[indiceLingua(lingua)];
  return opcoes[Math.floorMod(variacao,opcoes.length)];}

 /** A resposta ja e uma negacao pronta na lingua certa? */
 public static boolean ehNegacao(String ans){
  if(ans==null)return false;
  for(String[]opcoes:SECAS)
   for(String o:opcoes)
    if(ans.trim().equals(o))return true;
  return false;}
 private Maos(){}}
