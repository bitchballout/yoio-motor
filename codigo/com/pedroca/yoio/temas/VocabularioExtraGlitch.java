package com.pedroca.yoio.temas;

/**
 * glitch — parte "vocabulario-extra" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class VocabularioExtraGlitch {
    public static final String TITULO="glitch";
    public static final String PASTA="vocabulario-extra";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"glitch"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: glitch"; }

    /** Uso concreto de glitch dentro do yoio. */
    public String uso() {
        return "quando o assunto é glitch, o motor procura em vocabulario-extra, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de glitch"; }
    public String exemploSaida() {
        return "glitch: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
