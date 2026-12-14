package com.pedroca.yoio.motor;
/** Follow-up: "mais/continua/por quê" continua o último assunto. */
public final class Contexto{
 private String ultimoAssunto="",ultimaResposta="";
 public void lembrar(String assunto,String resposta){
  if(assunto!=null&&assunto.trim().length()>2)ultimoAssunto=assunto.trim();
  if(resposta!=null)ultimaResposta=resposta;}
 public String consultaFollowUp(String raw){
  String t=Normalizador.canonico(raw);
  if(t.matches("mais|continua|continua isso|porque|por que|explica melhor|e ele|e ela|e isso")
     &&ultimoAssunto.length()>2)return ultimoAssunto+" "+t;
  return null;}
 public void limpar(){ultimoAssunto="";ultimaResposta="";}
 public String ultimoAssunto(){return ultimoAssunto;}
 public String ultimaResposta(){return ultimaResposta;}}
