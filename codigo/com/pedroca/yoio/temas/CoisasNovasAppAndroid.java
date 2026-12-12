package com.pedroca.yoio.temas;

/**
 * app android — parte "coisas-novas" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class CoisasNovasAppAndroid {
    public static final String TITULO="app android";
    public static final String PASTA="coisas-novas";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"app", "android"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "app android: " + entrada.trim();
    }
}
