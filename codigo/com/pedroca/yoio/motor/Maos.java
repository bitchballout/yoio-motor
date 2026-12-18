package com.pedroca.yoio.motor;
import java.util.*;
/** 13.5: pedido de acao no mundo real / na conta dos outros.
 * Pedro: quem pedir "use meu eBay e compre roupas baratas",
 * "use o Netflix pra recomendar um filme", "controle minha
 * loja de vendas" ouve que ele tem maos pra fazer isso, em
 * qualquer lingua suportada (pt en es fr de it ja ko zh ru
 * ar hi). Sem IA: padroes por lingua + negacao seca e satirica, curta:
 * nao. voce tem mao pra isso.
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

 // 13.6: negacao seca e satirica, curta, sem explicar
 // que e bot, sem alternativa, sem emoji. Pedro: "nao.
 // voce tem mao pra isso."
 private static final String[][]SECAS={
  // pt
  {"não. você tem mão pra isso.","não. tu tem mão.",
   "kkk não. usa tuas mãos.","não. mão tu tem."},
  // en
  {"no. you've got hands.","nope. use your hands.",
   "nah. hands, you have them."},
  // es
  {"no. tienes manos.","no. usa tus manos.",
   "ja, no. manos tienes."},
  // fr
  {"non. tu as des mains.","non. sers-toi de tes mains.",
   "non. tes mains, merci."},
  // de
  {"nein. du hast Hände.","nein. benutz deine Hände.",
   "nö. Hände hast du."},
  // it
  {"no. hai le mani.","no. usa le tue mani.",
   "no. mani ne hai."},
  // ja
  {"やだ。手あるじゃん。","無理。自分の手でどうぞ。"},
  // ko
  {"아니. 손 있잖아.","싫어. 네 손 써."},
  // zh
  {"不。你有手。","不要。用你的手。"},
  // ru
  {"нет. у тебя есть руки.","нет. своими руками."},
  // ar
  {"لا. عندك يدان.","لا. استخدم يديك."},
  // hi
  {"नहीं। तुम्हारे पास हाथ हैं।","नहीं। अपने हाथ इस्तेमाल करो।"},
 };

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

 /** A resposta ja e uma negacao pronta na lingua certa?
  * O app usa pra nao traduzir de novo via MyMemory. */
 public static boolean ehNegacao(String ans){
  if(ans==null)return false;
  for(String[]opcoes:SECAS)
   for(String o:opcoes)
    if(ans.trim().equals(o))return true;
  return false;}
 private Maos(){}}
