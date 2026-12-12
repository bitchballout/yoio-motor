package com.pedroca.yoio.temas;

/**
 * lore — parte "vocabulario-extra" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class VocabularioExtraLore {
    public static final String TITULO="lore";
    public static final String PASTA="vocabulario-extra";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"lore"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: lore"; }

    /** Uso concreto de lore dentro do yoio. */
    public String uso() {
        return "quando o assunto é lore, o motor procura em vocabulario-extra, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de lore"; }
    public String exemploSaida() {
        return "lore: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
