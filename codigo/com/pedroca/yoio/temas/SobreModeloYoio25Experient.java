package com.pedroca.yoio.temas;

/**
 * modelo yoio 2 5 experient — parte "sobre" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class SobreModeloYoio25Experient {
    public static final String TITULO="modelo yoio 2 5 experient";
    public static final String PASTA="sobre";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"modelo", "yoio", "2", "5", "experient"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "modelo yoio 2 5 experient: " + entrada.trim();
    }

    /** Uso concreto de modelo yoio 2 5 experient dentro do yoio. */
    public String uso() {
        return "quando o assunto é modelo yoio 2 5 experient, o motor procura em sobre, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de modelo yoio 2 5 experient"; }
    public String exemploSaida() {
        return "modelo yoio 2 5 experient: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
