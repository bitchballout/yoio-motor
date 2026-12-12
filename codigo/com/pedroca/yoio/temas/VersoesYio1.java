package com.pedroca.yoio.temas;

/**
 * yio 1 — parte "versoes" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class VersoesYio1 {
    public static final String TITULO="yio 1";
    public static final String PASTA="versoes";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"yio", "1"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "yio 1: " + entrada.trim();
    }
}
