package com.pedroca.yoio.temas;

/**
 * fomo — parte "vocabulario-extra" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class VocabularioExtraFomo {
    public static final String TITULO="fomo";
    public static final String PASTA="vocabulario-extra";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"fomo"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: fomo"; }

    /** Uso concreto de fomo dentro do yoio. */
    public String uso() {
        return "quando o assunto é fomo, o motor procura em vocabulario-extra, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de fomo"; }
    public String exemploSaida() {
        return "fomo: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
