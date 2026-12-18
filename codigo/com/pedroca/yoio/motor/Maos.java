package com.pedroca.yoio.motor;
import java.util.*;
/** 13.5: pedido de acao no mundo real / na conta dos outros.
 * Pedro: quem pedir "use meu eBay e compre roupas baratas",
 * "use o Netflix pra recomendar um filme", "controle minha
 * loja de vendas" ouve que ele tem maos pra fazer isso, em
 * qualquer lingua suportada (pt en es fr de it ja ko zh ru
 * ar hi). Sem IA: padroes por lingua + resposta montada de
 * pecas (abertura + maos + limite + alternativa), variando
 * a cada turno, nunca uma frase pronta unica.
 * Nao nega o que ele faz: pesquisar, recomendar por pesquisa,
 * conversar, jogo, memoria, traducao. Recomendar filme sem
 * usar a conta da pessoa continua valendo; comprar nao. */
public final class Maos{
 public static final String[]LINGUAS=
  {"pt","en","es","fr","de","it","ja","ko","zh","ru","ar","hi"};

 // servicos/contas que sao da pessoa, nao dele
 private static final String SERVICOS=
  "ebay|amazon|netflix|spotify|youtube|instagram|facebook|"
  +"whatsapp|telegram|twitter|tiktok|gmail|outlook|hotmail|"
  +"banco|bank|paypal|pix|mercado livre|mercadolivre|shopee|"
  +"aliexpress|steam|playstation|xbox|disney|hbo|prime video|"
  +"conta|account|cuenta|compte|konto|conto|loja|store|tienda|"
  +"boutique|laden|negozio|negocio|business|empresa|shop";

 // verbos de acao externa por lingua (forma canonica sem acento)
 private static final String[][]ACAO={
  // pt
  {"compr(a|e|ar)|vend(a|e|er)|pag(a|ue|ar)|reserv(a|e|ar)|"
   +"control(a|e|ar)|administr(a|e|ar)|gerenci(a|e|ar)|"
   +"baix(a|e|ar)|instal(a|e|ar)|assin(a|e|ar)|transfer(e|ir)|"
   +"deposit(a|e|ar)|sac(a|ue|ar)|encomend(a|e|ar)|"
   +"mand(a|e|ar) (uma )?(mensagem|msg|email|e mail)|"
   +"envi(a|e|ar) (uma )?(mensagem|msg|email|e mail)|"
   +"entr(a|e|ar) (na|no|em)|us(a|e|ar)|acess(a|e|ar)|"
   +"log(a|ue|ar)|post(a|e|ar)|public(a|e|ar)|respond(a|e|er) (no|na|em)"},
  // en
  {"buy|purchase|sell|pay|book|reserve|control|manage|run|"
   +"download|install|subscribe|transfer|deposit|withdraw|order|"
   +"send (a )?(message|email|text)|log ?in|sign ?in|use|access|"
   +"post|reply (on|to)"},
  // es
  {"compr(a|e|ar)|vend(a|e|er)|pag(a|ue|ar)|reserv(a|e|ar)|"
   +"control(a|e|ar)|administr(a|e|ar)|gestion(a|e|ar)|"
   +"descarg(a|ue|ar)|instal(a|e|ar)|suscrib(e|ir)|"
   +"transfer(e|ir)|deposit(a|e|ar)|encarg(a|ue|ar)|"
   +"mand(a|e|ar) (un )?(mensaje|correo)|"
   +"envi(a|e|ar) (un )?(mensaje|correo)|"
   +"entr(a|e|ar) (en|a)|us(a|e|ar)|acced(e|er)|public(a|e|ar)"},
  // fr
  {"achet(e|er)|vend(s|re)|pay(e|er)|reserv(e|er)|"
   +"control(e|er)|ger(e|er)|telecharg(e|er)|install(e|er)|"
   +"abonn(e|er)|transfer(e|er)|depos(e|er)|command(e|er)|"
   +"envoi(e|er) (un )?(message|mail|courriel)|"
   +"entr(e|er) (dans|sur)|utilis(e|er)|acced(e|er)|publi(e|er)"},
  // de
  {"kauf(e|en)|verkauf(e|en)|bezahl(e|en)|buch(e|en)|"
   +"reservier(e|en)|steuer(e|n)|verwalt(e|en)|leit(e|en)|"
   +"herunterlad(e|en)|installier(e|en)|abonnier(e|en)|"
   +"uberweis(e|en)|einzahl(e|en)|bestell(e|en)|"
   +"schick(e|en) (eine )?(nachricht|mail)|"
   +"meld(e|en) dich an|benutz(e|en)|greif(e|en) zu|post(e|en)"},
  // it
  {"compr(a|are)|vend(i|ere)|pag(a|are)|prenot(a|are)|"
   +"controll(a|are)|gestisc(i|ire)|scaric(a|are)|install(a|are)|"
   +"abbon(a|are)|trasferisc(i|ire)|deposit(a|are)|ordin(a|are)|"
   +"mand(a|are) (un )?(messaggio|email)|"
   +"invi(a|are) (un )?(messaggio|email)|"
   +"entr(a|are) (in|su)|us(a|are)|acced(i|ere)|pubblic(a|are)"},
 };

 // posse da pessoa ("meu/minha/my/mi/mon/mein/mio") perto do pedido
 private static final String[][]POSSE={
  {"meu|minha|meus|minhas"},
  {"my"},
  {"mi|mis"},
  {"mon|ma|mes"},
  {"mein|meine|meinem|meinen|meiner"},
  {"mio|mia|miei|mie"},
 };

 // pedido dirigido a ele (imperativo/pra mim/voce pode/can you)
 private static final String[][]DIRIGIDO={
  {"pra mim|para mim|por mim|voce pode|vc pode|consegue|"
   +"quero que voce|quero que vc|faz isso|faca isso"},
  {"for me|can you|could you|please|i want you to"},
  {"para mi|por mi|puedes|quiero que|hazlo"},
  {"pour moi|tu peux|peux tu|je veux que|fais le"},
  {"fur mich|kannst du|ich will dass|mach das"},
  {"per me|puoi|voglio che|fallo"},
 };

 // o que ele FAZ: pesquisa/recomendacao sem conta nao nega
 private static final String[][]PESQUISA={
  {"pesquis(a|e|ar)|procur(a|e|ar)|busc(a|ar)|recomend(a|e|ar)|"
   +"suger(e|ir)|indic(a|e|ar)|qual (o|a)|onde (compro|acho|encontro)|"
   +"quanto custa|preco de|me fala|me conta|explic(a|e|ar)|traduz"},
  {"search|look up|find me|recommend|suggest|which|where can i|"
   +"how much|price of|tell me|explain|translate"},
  {"busc(a|ar)|investig(a|ar)|recomiend(a|a)|recomend(a|ar)|"
   +"suger(e|ir)|cual|donde (compro|encuentro)|cuanto cuesta|"
   +"precio de|cuentame|explic(a|ar)|traduc(e|ir)"},
  {"cherch(e|er)|recherch(e|er)|recommand(e|er)|sugger(e|er)|"
   +"quel|ou (acheter|trouver)|combien coute|prix de|"
   +"dis moi|expliqu(e|er)|traduis"},
  {"such(e|en)|recherchier(e|en)|empfiehl|empfehl(e|en)|"
   +"vorschlag|welch|wo kann ich|wie viel kostet|preis von|"
   +"sag mir|erklar(e|en)|ubersetz(e|en)"},
  {"cerc(a|are)|ricerc(a|are)|consigli(a|are)|suggerisc(i|ire)|"
   +"quale|dove (compro|trovo)|quanto costa|prezzo di|"
   +"dimmi|spieg(a|are)|traduc(i|ire)"},
 };

 // linguas sem alfabeto latino: padrao no texto cru minusculo
 private static final String[][]CRU={
  // ja: compre/venda/pague/controle/baixe/use minha conta etc
  {"ja","買って|買う|売って|払って|予約して|管理して|"
   +"ダウンロードして|インストールして|送って|"
   +"私の.*(使って|アカウント|店)|ログインして|注文して"},
  // ko
  {"ko","사줘|사 줘|구매해|팔아줘|결제해|예약해|관리해|"
   +"다운로드해|설치해|보내줘|내.*(사용해|계정|가게)|로그인해|주문해"},
  // zh
  {"zh","帮我买|买一下|卖掉|付款|预订|管理我的|下载|安装|"
   +"发消息|用我的|我的账户|我的店|登录|下单"},
  // ru (cirilico nao sobrevive ao canonico)
  {"ru","купи|продай|заплати|забронируй|управляй|скачай|"
   +"установи|отправь сообщение|используй мой|мой аккаунт|"
   +"мой магазин|войди в|закажи"},
  // ar
  {"ar","اشتري|اشترِ|بع|ادفع|احجز|تحكم في|حمّل|ثبّت|"
   +"أرسل رسالة|استخدم حسابي|متجري|سجل الدخول|اطلب"},
  // hi
  {"hi","खरीदो|खरीद दो|बेचो|भुगतान करो|बुक करो|"
   +"मेरी दुकान|डाउनलोड करो|इंस्टॉल करो|संदेश भेजो|"
   +"मेरा अकाउंट|लॉगिन करो|ऑर्डर करो"},
 };

 private static String plano(String raw){
  return Normalizador.semAcento(raw==null?"":raw)
   .toLowerCase(Locale.US)
   .replaceAll("[^a-z0-9 ]"," ").replaceAll("\\s+"," ").trim();}

 private static boolean casa(String texto,String padrao){
  return java.util.regex.Pattern.compile(
   "(^| )("+padrao+")( |$)").matcher(texto).find();}

 /** Lingua do pedido, ou null se nao e pedido externo.
  * idiomaPreferido = lingua da conta no app (desempate). */
 public static String linguaDoPedido(String raw,String idiomaPreferido){
  if(raw==null||raw.trim().length()==0)return null;
  String cru=raw.toLowerCase(Locale.US);
  for(String[]par:CRU)
   if(java.util.regex.Pattern.compile(par[1]).matcher(cru).find())
    return par[0];
  String t=plano(raw);
  if(t.length()==0)return null;
  String[]latinas={"pt","en","es","fr","de","it"};
  int melhor=-1;int melhorNota=0;
  for(int i=0;i<latinas.length;i++){
   boolean acao=casa(t,ACAO[i][0]);
   if(!acao)continue;
   boolean servico=casa(t,SERVICOS);
   boolean posse=casa(t,POSSE[i][0]);
   boolean dirigido=casa(t,DIRIGIDO[i][0]);
   boolean pesquisa=casa(t,PESQUISA[i][0]);
   // comprar/vender/pagar/controlar/baixar/mandar mensagem ja
   // sao acao externa quando dirigidos a ele ou com posse/servico
   boolean forte=java.util.regex.Pattern.compile(
    "\\b("+
    "compr|vend|pag|reserv|control|administr|gerenci|baix|"
    +"instal|assin|transfer|deposit|encomend|buy|purchase|sell|"
    +"pay|book|manage|download|subscribe|order|compr|vend|pag|"
    +"reserv|control|administr|gestion|descarg|instal|suscrib|"
    +"encarg|achet|vend|pay|reserv|control|telecharg|install|"
    +"abonn|command|kauf|verkauf|bezahl|buch|reservier|steuer|"
    +"verwalt|herunterlad|installier|abonnier|bestell|compr|"
    +"vend|pag|prenot|controll|gestisc|scaric|install|abbon|ordin)")
    .matcher(t).find();
   int nota=0;
   if(servico)nota+=3;
   if(posse)nota+=2;
   if(dirigido)nota+=2;
   if(forte)nota+=2;
   // "usa meu netflix pra recomendar": servico+posse nega mesmo
   // com recomendar no meio. Pesquisa pura sem servico/posse nao.
   if(pesquisa&&!servico&&!posse)continue;
   if(pesquisa&&!posse&&!dirigido)continue;
   // so "usa" solto sem servico/posse nao e pedido externo
   if(nota<4)continue;
   if(latinas[i].equals(idiomaPreferido))nota+=1;
   if(nota>melhorNota){melhorNota=nota;melhor=i;}}
  return melhor<0?null:latinas[melhor];}

 public static boolean ehPedidoExterno(String raw,String idioma){
  return linguaDoPedido(raw,idioma)!=null;}

 // pecas da resposta por lingua: abertura / maos / limite / alternativa
 private static final String[][][]PECAS={
  // pt
  {{"pera aí","kkk pera","opa, pera","então"},
   {"você tem mãos pra fazer isso","tu tem mão pra fazer isso",
    "quem tem mão aqui é você","suas mãos fazem isso, as minhas não existem"},
   {"eu sou um bot de regras, não compro, não vendo e não controlo loja nem conta de ninguém",
    "eu não entro em conta, não pago nada e não mando mensagem por você",
    "não tenho acesso ao seu eBay, Netflix, banco ou loja, e nem quero ter"},
   {"mas eu pesquiso preço e recomendo filme ou roupa barata se você pedir a pesquisa",
    "o que eu faço é pesquisar e recomendar, o clique final é seu",
    "me pede a pesquisa que eu acho as opções, comprar é contigo"}},
  // en
  {{"hold on","wait a second","hmm, hold on","so"},
   {"you have hands to do that","you've got hands for that",
    "you're the one with hands here","your hands can do that, mine don't exist"},
   {"i'm a rule based bot, i don't buy, sell or run anyone's store or account",
    "i don't log into accounts, pay for things or send messages for you",
    "i have no access to your eBay, Netflix, bank or shop, and i don't want it"},
   {"but i can search prices and recommend a movie or cheap clothes if you ask me to search",
    "what i do is search and recommend, the final click is yours",
    "ask me to search and i'll find options, buying is on you"}},
  // es
  {{"espera","un momento","epa, espera","entonces"},
   {"tú tienes manos para hacer eso","tienes manos para eso",
    "quien tiene manos aquí eres tú","tus manos hacen eso, las mías no existen"},
   {"soy un bot de reglas, no compro, no vendo y no controlo tienda ni cuenta de nadie",
    "no entro en cuentas, no pago nada y no mando mensajes por ti",
    "no tengo acceso a tu eBay, Netflix, banco o tienda, y ni quiero tenerlo"},
   {"pero busco precios y recomiendo película o ropa barata si me pides la búsqueda",
    "lo que hago es buscar y recomendar, el clic final es tuyo",
    "pídeme la búsqueda y encuentro opciones, comprar es contigo"}},
  // fr
  {{"attends","une seconde","hop, attends","alors"},
   {"tu as des mains pour faire ça","tu as les mains pour ça",
    "c'est toi qui as des mains ici","tes mains font ça, les miennes n'existent pas"},
   {"je suis un bot à règles, je n'achète pas, je ne vends pas et je ne gère ni boutique ni compte",
    "je ne me connecte à aucun compte, je ne paie rien et je n'envoie pas de messages pour toi",
    "je n'ai pas accès à ton eBay, Netflix, banque ou boutique, et je n'en veux pas"},
   {"mais je cherche des prix et je recommande un film ou des vêtements pas chers si tu me demandes la recherche",
    "moi je cherche et je recommande, le clic final est à toi",
    "demande-moi la recherche et je trouve des options, acheter c'est pour toi"}},
  // de
  {{"moment","warte mal","halt, moment","also"},
   {"du hast Hände, um das zu machen","du hast Hände dafür",
    "du bist hier der mit den Händen","deine Hände machen das, meine gibt es nicht"},
   {"ich bin ein Regel-Bot, ich kaufe nichts, verkaufe nichts und steuere keinen Laden und kein Konto",
    "ich logge mich in keine Konten ein, bezahle nichts und schicke keine Nachrichten für dich",
    "ich habe keinen Zugriff auf dein eBay, Netflix, deine Bank oder deinen Laden, und will ihn auch nicht"},
   {"aber ich suche Preise und empfehle einen Film oder günstige Kleidung, wenn du mich suchen lässt",
    "ich suche und empfehle, der letzte Klick ist deiner",
    "lass mich suchen und ich finde Optionen, kaufen ist deine Sache"}},
  // it
  {{"aspetta","un attimo","ehi, aspetta","allora"},
   {"tu hai le mani per farlo","hai le mani per quello",
    "sei tu quello con le mani qui","le tue mani lo fanno, le mie non esistono"},
   {"sono un bot a regole, non compro, non vendo e non controllo negozio né account di nessuno",
    "non entro in nessun account, non pago niente e non mando messaggi per te",
    "non ho accesso al tuo eBay, Netflix, banca o negozio, e non lo voglio"},
   {"ma cerco prezzi e consiglio un film o vestiti economici se mi chiedi la ricerca",
    "io cerco e consiglio, il clic finale è tuo",
    "chiedimi la ricerca e trovo opzioni, comprare tocca a te"}},
  // ja
  {{"ちょっと待って","待って待って","えっと"},
   {"それをする手は君にあるよ","手があるのは君の方だよ",
    "君の手でできることだよ、私に手はないんだ"},
   {"私はルールのボットで、買ったり売ったり、お店やアカウントを管理したりはしないよ",
    "アカウントに入ったり、支払ったり、代わりにメッセージを送ったりはしないよ"},
   {"でも検索して値段を調べたり、映画や安い服をおすすめしたりはできるよ",
    "探しておすすめするのは私、最後に押すのは君だよ"}},
  // ko
  {{"잠깐만","기다려 봐","음, 잠깐"},
   {"그걸 할 손은 너한테 있어","손이 있는 건 너야",
    "네 손으로 할 수 있는 일이야, 나는 손이 없어"},
   {"나는 규칙 봇이라 사거나 팔거나 가게나 계정을 관리하지 않아",
    "계정에 들어가거나 결제하거나 대신 메시지를 보내지 않아"},
   {"대신 검색해서 가격을 찾거나 영화나 싼 옷을 추천해 줄 수는 있어",
    "찾아서 추천하는 건 나, 마지막 클릭은 너야"}},
  // zh
  {{"等一下","等等","嗯，等一下"},
   {"你有手可以做这件事","有手的是你",
    "你的手能做，我根本没有手"},
   {"我是规则机器人，不买东西、不卖东西，也不管理任何人的店或账户",
    "我不登录账户、不付款，也不替你发消息"},
   {"但我可以帮你搜索价格，推荐电影或便宜衣服",
    "我负责搜索和推荐，最后点击的是你"}},
  // ru
  {{"подожди","секунду","так, подожди"},
   {"у тебя есть руки, чтобы это сделать","руки тут у тебя",
    "твои руки это сделают, моих просто нет"},
   {"я бот на правилах, я не покупаю, не продаю и не управляю чужими магазинами и аккаунтами",
    "я не захожу в аккаунты, ничего не оплачиваю и не отправляю сообщения за тебя"},
   {"но я могу поискать цены и порекомендовать фильм или недорогую одежду",
    "я ищу и рекомендую, последний клик за тобой"}},
  // ar
  {{"لحظة","انتظر قليلًا","طيب، لحظة"},
   {"عندك يدان لتفعل ذلك","أنت من لديه يدان هنا",
    "يداك تفعلان ذلك، أما أنا فليس لدي يدان أصلًا"},
   {"أنا بوت يعمل بالقواعد، لا أشتري ولا أبيع ولا أدير متجر أو حساب أحد",
    "لا أدخل إلى الحسابات ولا أدفع شيئًا ولا أرسل رسائل بدلًا عنك"},
   {"لكن أستطيع البحث عن الأسعار وترشيح فيلم أو ملابس رخيصة إذا طلبت البحث",
    "أنا أبحث وأرشّح، والنقرة الأخيرة عليك"}},
  // hi
  {{"रुको","एक मिनट","अच्छा, रुको"},
   {"यह करने के लिए तुम्हारे पास हाथ हैं","हाथ तुम्हारे पास हैं",
    "तुम्हारे हाथ यह कर सकते हैं, मेरे हाथ हैं ही नहीं"},
   {"मैं नियमों वाला बॉट हूँ, मैं न खरीदता हूँ, न बेचता हूँ, न किसी की दुकान या अकाउंट चलाता हूँ",
    "मैं अकाउंट में नहीं घुसता, कुछ भुगतान नहीं करता और तुम्हारी जगह संदेश नहीं भेजता"},
   {"लेकिन मैं कीमत खोज सकता हूँ और फिल्म या सस्ते कपड़े सुझा सकता हूँ",
    "मैं खोजकर सुझाता हूँ, आखिरी क्लिक तुम्हारा है"}},
 };

 private static int indiceLingua(String lingua){
  for(int i=0;i<LINGUAS.length;i++)
   if(LINGUAS[i].equals(lingua))return i;
  return 0;}

 /** Resposta de negacao montada, ou null se nao e pedido externo. */
 public static String responder(String raw,String idiomaPreferido,int variacao){
  String lingua=linguaDoPedido(raw,idiomaPreferido);
  if(lingua==null)return null;
  String[][]pecas=PECAS[indiceLingua(lingua)];
  int v=Math.floorMod(variacao,97);
  String abertura=pecas[0][v%pecas[0].length];
  String maos=pecas[1][(v/2)%pecas[1].length];
  String limite=pecas[2][(v/3)%pecas[2].length];
  String alternativa=pecas[3][(v/5)%pecas[3].length];
  String frase=abertura+", "+maos+" 🐰 "+limite+". "+alternativa+".";
  return Character.toUpperCase(frase.charAt(0))+frase.substring(1);}

 /** A resposta ja e uma negacao pronta na lingua certa?
  * O app usa pra nao traduzir de novo via MyMemory. */
 public static boolean ehNegacao(String ans){
  if(ans==null)return false;
  String t=plano(ans);
  if(t.contains("voce tem maos")||t.contains("tu tem mao")
   ||t.contains("quem tem mao")||t.contains("suas maos fazem")
   ||t.contains("you have hands")||t.contains("you ve got hands")
   ||t.contains("one with hands")||t.contains("your hands can")
   ||t.contains("tienes manos")||t.contains("tienes manos para")
   ||t.contains("quien tiene manos")||t.contains("tus manos hacen")
   ||t.contains("tu as des mains")||t.contains("tu as les mains")
   ||t.contains("qui as des mains")||t.contains("tes mains font")
   ||t.contains("du hast hande")||t.contains("mit den handen")
   ||t.contains("deine hande machen")
   ||t.contains("hai le mani")||t.contains("con le mani")
   ||t.contains("le tue mani"))return true;
  String cru=ans;
  return cru.contains("君にある")||cru.contains("手があるのは君")
   ||cru.contains("君の手で")||cru.contains("손은 너")
   ||cru.contains("손이 있는 건 너")||cru.contains("네 손으로")
   ||cru.contains("你有手")||cru.contains("有手的是你")
   ||cru.contains("你的手能")||cru.contains("у тебя есть руки")
   ||cru.contains("руки тут у тебя")||cru.contains("твои руки")
   ||cru.contains("عندك يدان")||cru.contains("لديه يدان")
   ||cru.contains("يداك تفعلان")
   ||cru.contains("तुम्हारे पास हाथ")||cru.contains("हाथ तुम्हारे")
   ||cru.contains("तुम्हारे हाथ");}
 private Maos(){}}
