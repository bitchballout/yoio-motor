package com.pedroca.yoio.temas;

/**
 * site yoio — parte "coisas-novas" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class CoisasNovasSiteYoio {
    public static final String TITULO="site yoio";
    public static final String PASTA="coisas-novas";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"site", "yoio"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "site yoio: " + entrada.trim();
    }

    /** Uso concreto de site yoio dentro do yoio. */
    public String uso() {
        return "quando o assunto é site yoio, o motor procura em coisas-novas, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de site yoio"; }
    public String exemploSaida() {
        return "site yoio: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
