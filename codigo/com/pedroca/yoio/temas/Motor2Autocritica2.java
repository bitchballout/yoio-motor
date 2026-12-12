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

    /** Uso concreto de autocritica 2 dentro do yoio. */
    public String uso() {
        return "quando o assunto é autocritica 2, o motor procura em motor-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de autocritica 2"; }
    public String exemploSaida() {
        return "autocritica 2: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
