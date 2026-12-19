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
  ligar("poema","escrever",5);ligar("cantar","dancar",4);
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
  ligar("praia","nadar",15);ligar("celular","mexer",15);}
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
