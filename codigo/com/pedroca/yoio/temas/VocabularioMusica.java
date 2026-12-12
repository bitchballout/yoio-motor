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
}
