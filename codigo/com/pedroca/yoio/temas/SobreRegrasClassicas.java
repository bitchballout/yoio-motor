package com.pedroca.yoio.temas;

/**
 * regras classicas — parte "sobre" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class SobreRegrasClassicas {
    public static final String TITULO="regras classicas";
    public static final String PASTA="sobre";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"regras", "classicas"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "regras classicas: " + entrada.trim();
    }
}
