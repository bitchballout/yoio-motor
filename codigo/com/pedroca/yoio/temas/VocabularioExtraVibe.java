package com.pedroca.yoio.temas;

/**
 * vibe — parte "vocabulario-extra" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class VocabularioExtraVibe {
    public static final String TITULO="vibe";
    public static final String PASTA="vocabulario-extra";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"vibe"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: vibe"; }

    /** Uso concreto de vibe dentro do yoio. */
    public String uso() {
        return "quando o assunto é vibe, o motor procura em vocabulario-extra, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de vibe"; }
    public String exemploSaida() {
        return "vibe: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
