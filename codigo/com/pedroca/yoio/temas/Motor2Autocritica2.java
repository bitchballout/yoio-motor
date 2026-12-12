package com.pedroca.yoio.temas;

/**
 * autocritica 2 — parte "motor-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Motor2Autocritica2 {
    public static final String TITULO="autocritica 2";
    public static final String PASTA="motor-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"autocritica", "2"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "autocritica 2: " + entrada.trim();
    }
}
