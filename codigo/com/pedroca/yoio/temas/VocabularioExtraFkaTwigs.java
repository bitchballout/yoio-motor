package com.pedroca.yoio.temas;

/**
 * fka twigs — parte "vocabulario-extra" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class VocabularioExtraFkaTwigs {
    public static final String TITULO="fka twigs";
    public static final String PASTA="vocabulario-extra";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"fka", "twigs"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: fka twigs"; }

    /** Uso concreto de fka twigs dentro do yoio. */
    public String uso() {
        return "quando o assunto é fka twigs, o motor procura em vocabulario-extra, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de fka twigs"; }
    public String exemploSaida() {
        return "fka twigs: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
