package com.pedroca.yoio.motor;
import java.util.*;
/** Teste rápido do motor, sem Android: java ...TesteMotor */
public final class TesteMotor{
 public static void main(String[]args){
  Motor m=new Motor();
  m.dicionario.ensinar("lore","história e contexto de um universo","internet","a lore desse álbum é enorme");
  m.aprenderGosto("hyperpop");
  m.aprenderFrase("musica pop eletronica combina com noite e neon");
  System.out.println(m.responderLocal("67"));
  System.out.println(m.responderLocal("que"));
  System.out.println(m.responderLocal("tô triste"));
  System.out.println(m.responderLocal("significado de lore"));
  System.out.println(m.responderLocal("hyperpop ou rock"));
  System.out.println(Intencao.classificar("quem é a SOPHIE"));
  System.out.println(Corretor.corrigir("ghostng",Arrays.asList("ghosting","lore","vibe")));
  System.out.println(Resumo.resumir("O yoio aprende palavras novas todos os dias. Ele guarda frases da conversa. O motor monta respostas com regra e memória. Pesquisa entra quando precisa de fato novo.",2));
  // QnA: só responde par ensinado, por TF-IDF/cosseno; sem par, null = pesquisar.
  Motor q=new Motor();
  q.aprenderPar("quem foi SOPHIE","produtora de pop eletronico");
  q.aprenderPar("quem foi Sophie Charlotte","atriz brasileira");
  checar("produtora de pop eletronico".equals(q.responderLocal("quem foi SOPHIE?")),"SOPHIE nao vira Sophie Charlotte");
  checar("atriz brasileira".equals(q.responderLocal("quem foi Sophie Charlotte")),"nome completo casa com o par certo");
  checar(q.qna.responder("quem foi Olivia Rodrigo")==null,"sem par ensinado, QnA nao chuta: pesquisa");
  checar(q.qna.responder("qual o clima amanha")==null,"tema diferente nao casa");
  q.aprenderPar("quem foi SOPHIE","resposta atualizada");
  checar(q.qna.tamanho()==2&&"resposta atualizada".equals(q.qna.responder("quem foi SOPHIE")),"pergunta repetida atualiza, nao duplica");
  System.out.println("QnA nota SOPHIE="+q.qna.melhorNota("quem foi SOPHIE?"));
  // YIO-2 contexto longo: follow-up expande com o assunto quente
  Motor c=new Motor();
  c.aprenderFrase("quem foi SOPHIE produtora de hyperpop");
  checar(c.contextoLongo.assunto().length()>0,"contexto longo guarda assunto");
  checar(c.consultaPesquisa("continua")!=null&&c.consultaPesquisa("continua").contains(c.contextoLongo.assunto()),"follow-up continua o assunto");
  checar(c.consultaPesquisa("eu estou pensando em criar uma lore")==null,"frase pessoal nao pesquisa (lore)");
  checar(Intencao.classificar("eu estou pensando em criar uma lore")==Intencao.Tipo.PESSOAL,"intencao pessoal");
  // YIO-2 memoria de fato extraido da conversa
  Motor f=new Motor();
  f.aprenderFrase("meu nome e Pedro");
  f.aprenderFrase("gosto de hyperpop");
  f.aprenderFrase("moro em Sao Paulo");
  checar(f.responderLocal("qual meu nome")!=null&&f.responderLocal("qual meu nome").contains("pedro"),"lembra o nome");
  checar(f.responderLocal("o que eu gosto")!=null&&f.responderLocal("o que eu gosto").contains("hyperpop"),"lembra o gosto");
  checar(f.responderLocal("onde moro")!=null,"lembra a cidade");
  // YIO-2 decisao por confianca
  checar(f.decidir("qual meu nome").fonte==Decisao.Fonte.MEMORIA,"decisao escolhe memoria");
  checar(new Motor().decidir("quem foi alguem desconhecido").fonte==Decisao.Fonte.PESQUISA,"sem fonte confiante, pesquisa");
  checar(Decisao.decidir(0,0,0.9,0.88).fonte==Decisao.Fonte.PESQUISA,"empate apertado pesquisa, nao chuta");
  checar(Decisao.decidir(1,0.95,0,0).fonte==Decisao.Fonte.CORRECAO,"correcao ensinada vence");
  // YIO-2 QnA feedback + persistencia + bigramas
  Motor q2=new Motor();
  q2.aprenderPar("quem foi Sophie Charlotte","atriz");
  q2.aprenderPar("quem foi SOPHIE","produtora");
  checar("atriz".equals(q2.qna.responder("quem foi Sophie Charlotte")),"bigrama casa nome completo");
  double antes=q2.qna.pesoDe(0);
  q2.qna.feedback(false);
  checar(q2.qna.pesoDe(0)<antes,"feedback negativo derruba peso");
  Qna restaurado=new Qna();restaurado.desserializar(q2.qna.serializar());
  checar(restaurado.tamanho()==2,"QnA persiste e restaura pares");
  System.out.println("OK");}
 static void checar(boolean ok,String nome){
  if(!ok)throw new AssertionError("FALHOU: "+nome);
  System.out.println("passou: "+nome);}}
