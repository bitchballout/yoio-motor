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
  System.out.println("OK");}}
