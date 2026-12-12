package com.pedroca.yoio.temas;

/**
 * hyperpop — parte "vocabulario-extra" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class VocabularioExtraHyperpop {
    public static final String TITULO="hyperpop";
    public static final String PASTA="vocabulario-extra";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"hyperpop"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: hyperpop"; }

    /** Uso concreto de hyperpop dentro do yoio. */
    public String uso() {
        return "quando o assunto é hyperpop, o motor procura em vocabulario-extra, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de hyperpop"; }
    public String exemploSaida() {
        return "hyperpop: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
