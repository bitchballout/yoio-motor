package com.pedroca.yoio.temas;

/**
 * dor 2 — parte "motor-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Motor2Dor2 {
    public static final String TITULO="dor 2";
    public static final String PASTA="motor-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"dor", "2"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "dor 2: " + entrada.trim();
    }

    /** Uso concreto de dor 2 dentro do yoio. */
    public String uso() {
        return "quando o assunto é dor 2, o motor procura em motor-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de dor 2"; }
    public String exemploSaida() {
        return "dor 2: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
