package com.pedroca.yoio.temas;

/**
 * magdalena bay — parte "vocabulario-extra" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class VocabularioExtraMagdalenaBay {
    public static final String TITULO="magdalena bay";
    public static final String PASTA="vocabulario-extra";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"magdalena", "bay"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: magdalena bay"; }

    /** Uso concreto de magdalena bay dentro do yoio. */
    public String uso() {
        return "quando o assunto é magdalena bay, o motor procura em vocabulario-extra, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de magdalena bay"; }
    public String exemploSaida() {
        return "magdalena bay: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
