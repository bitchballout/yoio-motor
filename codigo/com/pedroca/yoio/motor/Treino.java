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
 /** 13.8: corpus ampliado pro gerador e pro treino forte do
  * Markov — frases proprias novas (cidade, futuro, memoria,
  * noite, inventar, gerar), mesmo espirito: material de
  * montagem, nao resposta pronta, sem texto de terceiros. */
 static final String[]NOVAS138={
  // gerar e inventar (o bot que monta sozinho)
  "inventar frase nova combina com conversa boa",
  "a ideia nova nasce de palavra conhecida",
  "montar texto sozinho rende surpresa boa",
  "a frase gerada guarda pedaco de conversa antiga",
  "criar coisa nova comeca com tema simples",
  "o assunto puxa palavra que puxa outra",
  "gerar ideia boa pede memoria e calma",
  "a combinacao nova faz a frase nascer",
  "palavra velha em ordem nova vira frase nova",
  "o tema quente guia a montagem da frase",
  "pensar sozinho organiza a cabeca da gente",
  "a memoria guarda tema pra gerar depois",
  // cidade e rua
  "a cidade acorda cedo com barulho de rua",
  "andar na cidade de tarde rende historia",
  "a praca da cidade guarda conversa e sombra",
  "o onibus lotado atravessa a cidade devagar",
  "a rua movimentada mistura cheiro e som",
  "morar na cidade grande cansa e anima",
  "a esquina conhecida guarda lembranca de infancia",
  "o centro da cidade fervilha no fim de tarde",
  "passear na cidade sem pressa descansa a vista",
  "a cidade pequena conhece todo mundo pelo nome",
  // futuro e planos
  "o futuro chega um dia de cada vez",
  "sonhar com o futuro ajuda a organizar o presente",
  "o plano de amanha comeca com passo pequeno hoje",
  "pensar no futuro sem medo deixa a cabeca leve",
  "a semana que vem guarda chance nova",
  "o ano novo traz plano e vontade de mudar",
  "guardar dinheiro hoje ajuda o futuro a respirar",
  "o caminho longo comeca na primeira esquina",
  "amanhã a gente tenta de novo com calma",
  "o futuro bom se constroi com tarefa pequena",
  // memoria e lembranca
  "a memoria guarda cheiro de cafe e chuva",
  "lembrar do passado aquece o peito da gente",
  "a foto antiga traz memoria boa de volta",
  "guardar lembranca boa ajuda em dia ruim",
  "a memoria da conversa rende assunto depois",
  "esquecer detalhe pequeno faz parte da vida",
  "a lembranca da escola volta com musica antiga",
  "contar memoria boa anima a roda de amigo",
  "o caderno guarda memoria escrita a mao",
  "memoria boa merece ser contada com calma",
  // noite
  "a noite calma combina com musica baixa",
  "olhar a lua de noite acalma a cabeca",
  "a rua vazia de noite guarda silencio bom",
  "conversar ate tarde rende risada e sono",
  "a noite de sexta pede filme e pipoca",
  "dormir com a janela aberta traz brisa boa",
  "o ceu de noite guarda estrela e sonho",
  "a madrugada silenciosa ajuda a pensar melhor",
  "acordar de noite quebra o sono bom",
  "a noite longa pede cobertor e descanso",
  // amizade e conversa (mais)
  "amigo de verdade aparece em dia dificil",
  "conversar com amigo velho renova a energia",
  "a risada de amigo contagia a casa toda",
  "guardar segredo de amigo e questao de respeito",
  "amigo bom divide lanche e conversa",
  "a distancia nao apaga amizade de verdade",
  "chamar amigo pra passear anima o fim de semana",
  "ouvir amigo com atencao fortalece a amizade",
  // natureza e tempo
  "o vento da tarde balanca a cortina da janela",
  "a arvore grande guarda sombra pra todo mundo",
  "o rio calmo atravessa a mata devagar",
  "a flor nova abre quando o sol aparece",
  "o tempo muda rapido no fim de tarde",
  "a nuvem pesada anuncia chuva boa",
  "o passarinho canta cedo na janela do quarto",
  "a terra molhada guarda cheiro de chuva",
  "o sol forte pede agua e sombra",
  "a brisa leve refresca a tarde quente",
  // casa e rotina (mais)
  "arrumar a mesa pro jantar junta a familia",
  "a cozinha cheira a comida caseira boa",
  "lavar a louca depois do almoco vira rotina",
  "o sofa macio chama depois do trabalho",
  "abrir a janela renova o ar do quarto",
  "a casa arrumada deixa o dia mais leve",
  "cozinhar arroz soltinho pede calma e agua certa",
  "o banho morno relaxa depois de dia longo",
  // estudo e trabalho (mais)
  "revisar o resumo na vespera ajuda na prova",
  "o trabalho em equipe rende mais que sozinho",
  "aprender com erro faz parte do caminho",
  "a tarefa dificil fica leve dividindo em partes",
  "estudar de manha fixa melhor a materia",
  "o projeto novo comeca com ideia simples",
  "terminar o trabalho cedo libera a noite toda",
  "perguntar duvida na aula ajuda a turma toda",
  // musica e festa (mais)
  "a musica pop nova gruda na cabeca facil",
  "dancar na festa com amigo rende foto boa",
  "o album novo mistura saudade e festa",
  "cantar no chuveiro anima a manha toda",
  "a playlist calma combina com estudo e cafe",
  "ouvir musica alta no quarto espanta o sono",
  "a letra triste guarda verdade escondida",
  "o show ao vivo guarda energia diferente",
  // sentimento (mais)
  "a alegria simples mora em conversa boa",
  "chorar um pouco alivia o peito apertado",
  "o medo passa quando a gente conversa",
  "a saudade de casa aperta no domingo",
  "rir ate doer a barriga faz bem demais",
  "a calma volta depois de respirar fundo",
  "o carinho da familia segura a gente",
  "ficar triste um dia nao apaga o resto",
  // celular e internet (mais)
  "o celular descarrega bem na hora errada",
  "pesquisar assunto novo abre mundo diferente",
  "o video engracado rende risada no grupo",
  "guardar foto no celular guarda memoria viva",
  "a internet lenta testa a paciencia da gente",
  "jogar online com amigo vira rotina boa",
  "o aplicativo novo organiza a semana toda",
  "desligar a tela um pouco descansa a cabeca"};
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
 public static int totalFrases(){return FRASES.length+NOVAS138.length;}
 public static int totalPalavras(){
  int n=0;for(String f:FRASES)n+=Normalizador.tokens(f).size();
  for(String f:NOVAS138)n+=Normalizador.tokens(f).size();
  return n;}
 /** Aplica o treino no motor uma vez (flag no proprio motor via
  * corpus: se a primeira frase ja esta, nao reaplica). Devolve
  * quantas frases novas entraram no corpus do Montador. */
 public static int aplicar(Motor m){
  if(m==null)return 0;
  if(m.montador.conhece("treinoyio38"))return 0;
  int antes=m.montador.tamanhoCorpus();
  int i=0;
  // 13.8: quem ja tinha o treino antigo so recebe as novas,
  // sem dobrar a contagem do Markov nas frases velhas.
  String[][]lotes=m.montador.conhece("treinoyio3")
   ?new String[][]{NOVAS138}:new String[][]{FRASES,NOVAS138};
  int loteIdx=0;
  for(String[]lote:lotes){loteIdx++;
   for(String frase:lote){
   m.montador.aprender(frase);
   m.markov.aprenderPeso(frase,3); // 13.8 treino forte
   m.bidirecional.aprender(frase);
   m.relacoes.aprender(frase);
   m.blocos.aprender(frase,m.dicionario);
   // HMM: subconjunto (1 a cada 4) + giria abaixo — treinar
   // tudo a cada motor novo pesava no aparelho e no teste.
   // HMM fica no subconjunto antigo: corpus novo e do
   // gerador/Markov, nao muda a etiquetagem ja provada
   if(loteIdx==1&&lotes.length>1&&i++%4==0)m.hmm.aprender(
    m.blocos.analisar(Normalizador.fraseParaPos(frase),
    "conversa",null,null,m.dicionario,null).palavras);}}
  for(String frase:GIRIA){
   m.blocos.aprender(frase,m.dicionario);
   m.hmm.aprender(m.blocos.analisar(
    Normalizador.fraseParaPos(frase),"conversa",null,null,
    m.dicionario,null).palavras);}
  // marcador de treino aplicado (palavra fora do uso comum)
  m.montador.aprender("treinoyio3 marca o corpus de fabrica");
  m.montador.aprender("treinoyio38 marca o gerador proprio");
  return m.montador.tamanhoCorpus()-antes;}}
