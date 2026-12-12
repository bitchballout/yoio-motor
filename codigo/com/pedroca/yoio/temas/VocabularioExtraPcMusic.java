package com.pedroca.yoio.temas;

/**
 * pc music — parte "vocabulario-extra" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class VocabularioExtraPcMusic {
    public static final String TITULO="pc music";
    public static final String PASTA="vocabulario-extra";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"pc", "music"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: pc music"; }

    /** Uso concreto de pc music dentro do yoio. */
    public String uso() {
        return "quando o assunto é pc music, o motor procura em vocabulario-extra, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de pc music"; }
    public String exemploSaida() {
        return "pc music: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
