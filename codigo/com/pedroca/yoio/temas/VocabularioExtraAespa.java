package com.pedroca.yoio.temas;

/**
 * aespa — parte "vocabulario-extra" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class VocabularioExtraAespa {
    public static final String TITULO="aespa";
    public static final String PASTA="vocabulario-extra";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"aespa"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: aespa"; }

    /** Uso concreto de aespa dentro do yoio. */
    public String uso() {
        return "quando o assunto é aespa, o motor procura em vocabulario-extra, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de aespa"; }
    public String exemploSaida() {
        return "aespa: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
