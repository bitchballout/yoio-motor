package com.pedroca.yoio.motor;
import java.util.*;
/**
 * YIO-3 etapa 1 (Ideia): grafo local de relacoes entre palavras.
 *
 * Honesto: nao e ConceptNet nem Wikidata ao vivo (isso seria API
 * na hora de montar, e montar tem que funcionar offline). E um
 * grafo local no mesmo espirito: relacoes-semente do dia a dia
 * (cafe -> acordar) mais relacoes APRENDIDAS por co-ocorrencia
 * na conversa e na pesquisa cortada. Quanto mais andam juntas,
 * mais forte a aresta. A ideia da frase nasce daqui: tema +
 * relacao mais forte dele.
 */
public final class Relacoes{
 private final Map<String,Map<String,Integer>>grafo=
  new HashMap<String,Map<String,Integer>>();
 public Relacoes(){
  // sementes: tema -> o que ele puxa (verbo/ideia ligada)
  ligar("cafe","acordar",5);ligar("cafe","energia",3);
  ligar("sono","descansar",5);ligar("sono","dormir",4);
  ligar("musica","ouvir",5);ligar("musica","dancar",3);
  ligar("livro","ler",5);ligar("livro","aprender",3);
  ligar("agua","beber",5);ligar("fome","comer",5);
  ligar("chuva","molhar",4);ligar("sol","esquentar",4);
  ligar("estudo","aprender",5);ligar("prova","estudar",5);
  ligar("jogo","jogar",5);ligar("filme","assistir",5);
  ligar("celular","mexer",4);ligar("internet","pesquisar",4);
  ligar("cansaco","descansar",5);ligar("tristeza","conversar",4);
  ligar("amizade","conversar",4);ligar("sonho","dormir",4);
  ligar("trabalho","trabalhar",4);ligar("escola","estudar",4);
  // 13.3 treino: grafo do dia a dia ampliado (tema -> verbo/ideia)
  ligar("mar","nadar",5);ligar("mar","olhar",4);
  ligar("praia","nadar",5);ligar("praia","passear",4);
  ligar("chuva","refrescar",4);ligar("sol","brilhar",4);
  ligar("estudar","aprender",5);ligar("estudar","revisar",4);
  ligar("ler","aprender",4);ligar("escrever","contar",4);
  ligar("historia","contar",5);ligar("historia","lembrar",4);
  ligar("texto","escrever",5);ligar("cantar","dancar",4);
  ligar("dancar","cantar",4);ligar("comer","cozinhar",4);
  ligar("cozinhar","comer",5);ligar("beber","refrescar",3);
  ligar("dormir","descansar",5);ligar("acordar","levantar",4);
  ligar("descansar","dormir",4);ligar("conversar","ouvir",4);
  ligar("ouvir","conversar",4);ligar("rir","conversar",4);
  ligar("saudade","lembrar",5);ligar("lembranca","lembrar",4);
  ligar("amigo","conversar",5);ligar("familia","conversar",4);
  ligar("casa","descansar",4);ligar("quarto","dormir",4);
  ligar("rua","passear",4);ligar("passear","andar",4);
  ligar("andar","pensar",4);ligar("pensar","criar",4);
  ligar("criar","inventar",4);ligar("desenhar","criar",5);
  ligar("foto","lembrar",4);ligar("video","assistir",5);
  ligar("serie","assistir",5);ligar("anime","assistir",5);
  ligar("futebol","jogar",5);ligar("bola","jogar",4);
  ligar("dinheiro","guardar",4);ligar("tempo","passar",4);
  ligar("manha","acordar",5);ligar("noite","dormir",5);
  ligar("tarde","passear",3);ligar("semana","organizar",3);
  ligar("plano","organizar",4);ligar("tarefa","terminar",4);
  ligar("dor","descansar",4);ligar("cabeca","pensar",4);
  ligar("coracao","sentir",4);ligar("alegria","rir",5);
  ligar("medo","conversar",3);ligar("vergonha","conversar",3);
  // 13.11 semente forte nao perde pra co-ocorrencia do
  // corpus de treino maior (mar->nadar, cafe->acordar).
  ligar("mar","nadar",20);ligar("cafe","acordar",20);
  ligar("estudar","aprender",20);ligar("musica","ouvir",15);
  ligar("livro","ler",15);ligar("chuva","molhar",15);
  ligar("escola","estudar",15);ligar("prova","estudar",15);
  ligar("cachorro","passear",15);ligar("gato","dormir",15);
  ligar("pizza","comer",15);ligar("bicicleta","andar",15);
  ligar("violao","tocar",15);ligar("futebol","jogar",15);
  ligar("praia","nadar",15);ligar("celular","mexer",15);
  // 13.13 pares do dia a dia: semantica menos torta
  ligar("cachorro","latir",15);ligar("cachorro","bolinha",10);
  ligar("gato","ronronar",15);ligar("gato","caixa",10);
  ligar("pizza","forno",12);ligar("pizza","queijo",12);
  ligar("bolo","aniversario",12);ligar("bolo","vela",10);
  ligar("escola","recreio",12);ligar("escola","caderno",12);
  ligar("aula","professor",12);ligar("prova","nota",12);
  ligar("bicicleta","pedalar",15);ligar("bicicleta","pneu",10);
  ligar("carro","estrada",12);ligar("onibus","ponto",12);
  ligar("chuva","guarda",10);ligar("chuva","poca",10);
  ligar("sol","sombra",10);ligar("praia","areia",12);
  ligar("mar","onda",12);ligar("rio","margem",10);
  ligar("celular","bateria",12);ligar("celular","tela",10);
  ligar("computador","teclado",12);ligar("internet","sinal",10);
  ligar("musica","refrao",12);ligar("violao","corda",12);
  ligar("filme","pipoca",12);ligar("serie","episodio",12);
  ligar("livro","capitulo",12);ligar("historia","final",10);
  ligar("futebol","gol",15);ligar("bola","chutar",12);
  ligar("jogo","ganhar",10);ligar("festa","dancar",12);
  ligar("aniversario","presente",12);ligar("presente","embrulho",10);
  ligar("mercado","fila",10);ligar("padaria","pao",12);
  ligar("cafe","xicara",12);ligar("almoco","prato",10);
  ligar("janta","sopa",10);ligar("cozinha","fogao",12);
  ligar("casa","porta",10);ligar("quarto","cama",12);
  ligar("banho","toalha",10);ligar("sono","sonho",12);
  ligar("manha","despertador",12);ligar("noite","lua",10);
  ligar("trabalho","reuniao",12);ligar("dinheiro","conta",10);
  ligar("viagem","mala",12);ligar("aviao","aeroporto",12);
  ligar("cidade","rua",10);ligar("bairro","vizinho",12);
  ligar("amigo","abraco",12);ligar("familia","almoco",12);
  ligar("mae","colo",12);ligar("avo","bolo",12);
  ligar("irmao","briga",8);ligar("crianca","brinquedo",12);
  ligar("jardim","flor",12);ligar("planta","regar",12);
  ligar("arvore","sombra",12);ligar("passarinho","cantar",12);
  ligar("peixe","aquario",12);ligar("cavalo","galopar",12);
  ligar("vaca","pasto",10);ligar("galinha","ovo",12);
  ligar("ovo","frigideira",10);ligar("leite","vaca",8);
  ligar("queijo","vinho",8);ligar("vinho","taca",10);
  ligar("cerveja","gelada",8);ligar("sorvete","derreter",12);
  ligar("chocolate","doce",12);ligar("fruta","feira",10);
  ligar("banana","casca",10);ligar("maca","vermelha",8);
  ligar("laranja","suco",12);ligar("limao","azedo",12);
  ligar("tomate","salada",12);ligar("cebola","chorar",12);
  ligar("alho","tempero",10);ligar("sal","comida",8);
  ligar("acucar","cafe",8);ligar("farinha","bolo",10);
  ligar("manteiga","pao",12);ligar("geleia","torrada",10);
  ligar("torrada","cafe",10);ligar("pipoca","cinema",12);
  ligar("cinema","tela",12);ligar("teatro","palco",12);
  ligar("museu","quadro",12);ligar("biblioteca","silencio",12);
  ligar("hospital","medico",12);ligar("farmacia","remedio",12);
  ligar("dor","remedio",10);ligar("febre","termometro",12);
  ligar("tosse","xarope",12);ligar("gripe","descansar",12);
  ligar("academia","treino",12);ligar("corrida","folego",12);
  ligar("piscina","mergulhar",12);ligar("quadra","rede",10);
  ligar("skate","rampa",12);ligar("patins","equilibrio",12);
  ligar("danca","ritmo",12);ligar("canto","voz",12);
  ligar("desenho","lapis",12);ligar("pintura","pincel",12);
  ligar("foto","camera",12);ligar("video","gravar",12);
  ligar("carta","correio",12);ligar("mensagem","responder",12);
  ligar("telefone","ligar",12);ligar("relogio","hora",12);
  ligar("chave","fechadura",12);ligar("bolsa","carteira",10);
  ligar("sapato","cadarco",12);ligar("camiseta","gaveta",8);
  ligar("calca","bolso",10);ligar("chapeu","sol",10);
  ligar("oculos","lente",12);ligar("guarda","chuva",12);}

 public void ligar(String a,String b,int peso){
  if(a==null||b==null||a.equals(b))return;
  Map<String,Integer>m=grafo.get(a);
  if(m==null){m=new HashMap<String,Integer>();grafo.put(a,m);}
  Integer v=m.get(b);m.put(b,(v==null?0:v)+peso);}
 /** Aprende co-ocorrencia: palavras de conteudo da mesma frase
  * ganham aresta (peso menor que semente, cresce com repeticao). */
 public void aprender(String frase){
  if(frase==null)return;
  List<String>w=new ArrayList<String>();
  for(String t:Normalizador.tokens(frase))
   if(t.length()>=3&&!Arrays.asList("que","com","pra","para","uma",
     "uns","umas","dos","das","nos","nas","por","pelo","pela","mas",
     "como","quando","muito","mais","bem","tambem","isso","esse",
     "essa","este","esta","meu","minha","seu","sua").contains(t))
    w.add(t);
  for(int i=0;i<w.size();i++)
   for(int j=0;j<w.size();j++)
    if(i!=j)ligar(w.get(i),w.get(j),1);}
 public void aprenderTexto(String texto){
  if(texto==null)return;
  for(String frase:texto.split("[.!?\\n]"))aprender(frase);}
 /** Relacoes do tema, mais forte primeiro. */
 public List<String>descobrir(String tema){
  List<String>out=new ArrayList<String>();
  if(tema==null)return out;
  final Map<String,Integer>m=grafo.get(
   Normalizador.canonico(tema).split(" ")[0]);
  if(m==null||m.isEmpty())return out;
  out.addAll(m.keySet());
  Collections.sort(out,new Comparator<String>(){
   public int compare(String a,String b){
    int d=m.get(b)-m.get(a);
    return d!=0?d:a.compareTo(b);}});
  return out;}
 public int peso(String a,String b){
  Map<String,Integer>m=grafo.get(a);
  if(m==null)return 0;
  Integer v=m.get(b);return v==null?0:v;}
 public int tamanho(){return grafo.size();}}
