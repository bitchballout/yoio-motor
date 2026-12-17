package com.pedroca.yoio.motor;
import java.util.*;
/**
 * 13.3 treino do motor (regras, sem IA): corpus limpo de frases
 * naturais do dia a dia, escritas/curadas pra este projeto (sem
 * copiar texto protegido), que alimenta Montador, Markov,
 * MarkovBidirecional, Relacoes, Blocos e HMM. Nao e resposta
 * pronta: e material de montagem — a frase final continua sendo
 * montada, filtrada por concordancia e reranqueada. Idempotente:
 * aplicar de novo nao duplica (Montador dedupa; flag por motor).
 * Limpar a memoria da pessoa nao apaga o treino de fabrica, igual
 * ao dicionario — mas tambem nao guarda nada da pessoa aqui.
 */
public final class Treino{
 private Treino(){}
 static final String[]FRASES={
  // conversa do dia a dia
  "hoje o dia rendeu mais que ontem",
  "a conversa boa faz o tempo passar rapido",
  "conta com calma que eu acompanho o assunto",
  "ontem a gente conversou ate tarde da noite",
  "uma boa conversa guarda assunto pra depois",
  "falar com calma ajuda a organizar a cabeca",
  "o assunto de hoje rendeu conversa boa",
  "quando a conversa flui a gente nem ve a hora",
  "me conta o resto que eu quero saber",
  "a gente retoma o assunto depois do almoco",
  "conversa leve combina com fim de tarde",
  "ouvir com atencao ajuda a entender o outro",
  // cansaco e sono
  "dormir bem ajuda o corpo a descansar",
  "o sono bom deixa a cabeca leve de manha",
  "quando estou cansado eu deito um pouco",
  "descansar depois do almoco renova a energia",
  "a noite mal dormida cobra caro no dia seguinte",
  "um cochilo curto ajuda a voltar pro ritmo",
  "o cansaco pesa mais quando a semana aperta",
  "dormir cedo combina com acordar disposto",
  "a cama macia chama depois de um dia longo",
  "descanso tambem faz parte do dia bom",
  "o corpo cansado pede pausa e agua",
  "sono atrasado deixa qualquer tarefa mais pesada",
  "deitar cedo ajuda a acordar sem pressa",
  "a cabeca descansa quando a tela apaga",
  // musica
  "musica boa guarda memoria e conversa",
  "ouvir musica pop deixa o quarto mais leve",
  "a musica nova combina com a tarde toda",
  "cantar junto com a musica anima a casa",
  "o fone bom faz a musica brilhar mais",
  "musica calma ajuda a estudar sem pressa",
  "a playlist de hoje mistura pop e saudade",
  "dancar com a musica esquenta o corpo",
  "a letra boa fica na cabeca o dia inteiro",
  "musica alta combina com festa e amigo",
  "ouvir o album inteiro conta uma historia",
  "a musica antiga traz lembranca boa de volta",
  "o ritmo da musica marca o passo da danca",
  "musica e conversa boa combinam demais",
  // cafe e manha
  "cafe quente ajuda a acordar de manha",
  "o cafe da manha rende conversa boa",
  "tomar cafe com calma comeca bem o dia",
  "cafe forte acorda ate a cabeca pesada",
  "a xicara de cafe esquenta a mao fria",
  "cafe depois do almoco espanta o sono",
  "o cheiro do cafe chama todo mundo pra cozinha",
  "cafe com leite combina com pao quente",
  "acordar com cafe deixa a manha mais leve",
  "o cafe passado na hora tem gosto melhor",
  "conversa e cafe combinam em qualquer tarde",
  "cafe ajuda a focar antes da prova",
  // escola e estudo
  "estudar com calma ajuda a aprender de verdade",
  "estudar um pouco por dia rende mais que virar a noite",
  "a escola guarda amigo e historia boa",
  "ler o resumo ajuda a lembrar da materia",
  "a prova fica leve quando a gente estuda antes",
  "aprender coisa nova deixa a cabeca viva",
  "o caderno organizado ajuda a estudar melhor",
  "estudar musica e historia amplia o mundo",
  "a aula boa faz o tempo passar voando",
  "revisar a materia ajuda a fixar o assunto",
  "estudar junto com amigo rende conversa e nota",
  "o livro da escola conta historia de outro tempo",
  "perguntar na aula ajuda todo mundo a entender",
  "estudar e bom porque abre caminho novo",
  // mar, chuva e natureza
  "o mar calmo guarda onda e historia",
  "olhar o mar de tarde acalma a cabeca",
  "a onda do mar chega e volta sem pressa",
  "nadar no mar refresca o corpo todo",
  "a brisa do mar combina com fim de tarde",
  "o barco pequeno atravessa o mar devagar",
  "a praia guarda pegada e concha bonita",
  "o mar azul brilha quando o sol aparece",
  "ouvir o mar ajuda a dormir melhor",
  "a historia do mar mora em cada onda",
  "chuva fina molha a rua e refresca o ar",
  "a chuva da tarde combina com cafe quente",
  "depois da chuva o ceu fica mais limpo",
  "o barulho da chuva acalma o quarto todo",
  "chuva boa enche o rio e rega a planta",
  "o sol da manha esquenta a casa inteira",
  "a planta nova cresce com agua e luz",
  "o vento leve balanca a arvore da praca",
  // casa, comida e rotina
  "comer com calma faz bem pro corpo",
  "a comida caseira guarda gosto de familia",
  "beber agua durante o dia ajuda a cabeca",
  "o almoco em familia rende conversa boa",
  "arrumar o quarto deixa a cabeca mais leve",
  "a casa limpa combina com tarde tranquila",
  "cozinhar junto mistura conversa e cheiro bom",
  "o jantar simples fecha bem o dia",
  "tomar banho quente relaxa o corpo cansado",
  "a rua calma combina com passeio de tarde",
  "andar um pouco ajuda a pensar melhor",
  "o mercado da esquina guarda fruta fresca",
  // amizade e sentimento
  "amigo bom escuta sem pressa de julgar",
  "a amizade guarda conversa e risada boa",
  "rir com amigo deixa o dia mais leve",
  "saudade aperta quando a distancia cresce",
  "um abraco sincero acalma o coracao apertado",
  "contar o que pegou ajuda a aliviar o peito",
  "a tristeza passa mais leve com conversa boa",
  "alegria boa merece ser dividida com amigo",
  "o carinho simples faz diferenca no dia",
  "lembranca boa volta quando a musica toca",
  // celular, jogo e internet
  "o celular ajuda a falar com quem esta longe",
  "jogar com amigo rende risada e revanche",
  "o jogo da velha combina com conversa leve",
  "pesquisar na internet ajuda a tirar duvida",
  "a tela acesa ate tarde rouba o sono",
  "guardar o celular um pouco descansa a vista",
  "o video curto rouba a tarde sem perceber",
  "jogo bom prende a atencao sem cansar",
  // trabalho e planos
  "trabalhar com foco rende mais que correria",
  "o plano simples sai do papel mais facil",
  "terminar a tarefa cedo libera a tarde toda",
  "organizar a semana ajuda a cabeca a respirar",
  "um passo por vez constroi coisa grande",
  "o descanso depois do trabalho tem outro gosto",
  // giria e jeito de falar (material de leitura, nao de resposta)
  "vc dormiu bem hj ou foi mal de novo",
  "pq a gente sempre deixa pra depois",
  "to cansado hj tb queria so deitar",
  "agr eu entendi o que vc quis dizer",
  "hj a musica nova tocou o dia todo",
  "vc ta bem mesmo ou so falando",
  "to de boa hj sem pressa nenhuma",
  "a gente conversa depois sem falta"};
 /** Frases de treino com giria/abreviacao pro HMM/POS: a forma
  * normalizada (pre-POS) e que etiqueta, o original fica. */
 static final String[]GIRIA={
  "vc dormiu pq tava cansado tb",
  "hj eu to bem melhor que ontem",
  "vc ta mal pq dormiu nada agr",
  "a gente se fala depois ta bom",
  "to exausta hj queria so descansar",
  "vc ouviu a musica nova tb",
  "pq vc nao me contou antes",
  "agr sim eu entendi tudo direito"};
 public static int totalFrases(){return FRASES.length;}
 public static int totalPalavras(){
  int n=0;for(String f:FRASES)n+=Normalizador.tokens(f).size();
  return n;}
 /** Aplica o treino no motor uma vez (flag no proprio motor via
  * corpus: se a primeira frase ja esta, nao reaplica). Devolve
  * quantas frases novas entraram no corpus do Montador. */
 public static int aplicar(Motor m){
  if(m==null)return 0;
  if(m.montador.conhece("treinoyio3"))return 0;
  int antes=m.montador.tamanhoCorpus();
  int i=0;
  for(String frase:FRASES){
   m.montador.aprender(frase);
   m.markov.aprender(frase);
   m.bidirecional.aprender(frase);
   m.relacoes.aprender(frase);
   m.blocos.aprender(frase,m.dicionario);
   // HMM: subconjunto (1 a cada 4) + giria abaixo — treinar
   // tudo a cada motor novo pesava no aparelho e no teste.
   if(i++%4==0)m.hmm.aprender(m.blocos.analisar(
    Normalizador.fraseParaPos(frase),"conversa",null,null,
    m.dicionario,null).palavras);}
  for(String frase:GIRIA){
   m.blocos.aprender(frase,m.dicionario);
   m.hmm.aprender(m.blocos.analisar(
    Normalizador.fraseParaPos(frase),"conversa",null,null,
    m.dicionario,null).palavras);}
  // marcador de treino aplicado (palavra fora do uso comum)
  m.montador.aprender("treinoyio3 marca o corpus de fabrica");
  return m.montador.tamanhoCorpus()-antes;}}
