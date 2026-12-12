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
  System.out.println("OK");}
 static void checar(boolean ok,String nome){
  if(!ok)throw new AssertionError("FALHOU: "+nome);
  System.out.println("passou: "+nome);}}
