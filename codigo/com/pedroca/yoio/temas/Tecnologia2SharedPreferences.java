package com.pedroca.yoio.temas;

/**
 * shared preferences — parte "tecnologia-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Tecnologia2SharedPreferences {
    public static final String TITULO="shared preferences";
    public static final String PASTA="tecnologia-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"shared", "preferences"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "shared preferences: " + entrada.trim();
    }
}
