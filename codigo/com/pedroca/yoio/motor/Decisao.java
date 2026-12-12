package com.pedroca.yoio.motor;
/**
 * YIO-2: escolha de resposta por confianca, nao por ordem fixa.
 * Cada fonte (correcao, memoria, dicionario, QnA) entra com uma nota;
 * a maior nota acima do limiar vence. Nota fraca ou empate apertado
 * entre respostas diferentes = pesquisar, nunca chutar.
 */
public final class Decisao{
 public enum Fonte{CORRECAO,MEMORIA,DICIONARIO,QNA,PESQUISA,CONVERSA}
 public static final class Escolha{
  public final Fonte fonte;public final double confianca;public final String motivo;
  Escolha(Fonte f,double c,String m){fonte=f;confianca=c;motivo=m;}
  public String toString(){return fonte+"("+confianca+"): "+motivo;}}
 public static final double LIMIAR=0.35;
 public static final double MARGEM=0.08;

 /** notas: correcao/memoria/dicionario/qna em 0..1 (0 = fonte nao tem). */
 public static Escolha decidir(double correcao,double memoria,double dicionario,double qna){
  Fonte[] fontes={Fonte.CORRECAO,Fonte.MEMORIA,Fonte.DICIONARIO,Fonte.QNA};
  double[] notas={correcao,memoria,dicionario,qna};
  int melhor=-1,segundo=-1;
  for(int i=0;i<notas.length;i++){
   if(melhor<0||notas[i]>notas[melhor]){segundo=melhor;melhor=i;}
   else if(segundo<0||notas[i]>notas[segundo])segundo=i;}
  if(melhor<0||notas[melhor]<LIMIAR)
   return new Escolha(Fonte.PESQUISA,notas[Math.max(0,melhor)],"nenhuma fonte local confiante");
  if(segundo>=0&&notas[segundo]>=LIMIAR&&notas[melhor]-notas[segundo]<MARGEM
     &&fontes[melhor]!=Fonte.CORRECAO)
   return new Escolha(Fonte.PESQUISA,notas[melhor],"empate apertado entre "+fontes[melhor]+" e "+fontes[segundo]);
  return new Escolha(fontes[melhor],notas[melhor],"maior confianca local");}
 private Decisao(){}
}
