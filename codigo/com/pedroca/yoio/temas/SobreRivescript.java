package com.pedroca.yoio.temas;

/**
 * rivescript — parte "sobre" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class SobreRivescript {
    public static final String TITULO="rivescript";
    public static final String PASTA="sobre";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"rivescript"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "rivescript: " + entrada.trim();
    }
}
