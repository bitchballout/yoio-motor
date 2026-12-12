package com.pedroca.yoio.temas;

/**
 * musica — parte "vocabulario" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class VocabularioMusica {
    public static final String TITULO="musica";
    public static final String PASTA="vocabulario";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"musica"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: musica"; }

    /** Uso concreto de musica dentro do yoio. */
    public String uso() {
        return "quando o assunto é musica, o motor procura em vocabulario, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de musica"; }
    public String exemploSaida() {
        return "musica: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
