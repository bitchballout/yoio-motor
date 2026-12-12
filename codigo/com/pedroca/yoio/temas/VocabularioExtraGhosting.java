package com.pedroca.yoio.temas;

/**
 * ghosting — parte "vocabulario-extra" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class VocabularioExtraGhosting {
    public static final String TITULO="ghosting";
    public static final String PASTA="vocabulario-extra";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"ghosting"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: ghosting"; }

    /** Uso concreto de ghosting dentro do yoio. */
    public String uso() {
        return "quando o assunto é ghosting, o motor procura em vocabulario-extra, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de ghosting"; }
    public String exemploSaida() {
        return "ghosting: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
