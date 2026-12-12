package com.pedroca.yoio.temas;

/**
 * euforia — parte "palavras" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class PalavrasEuforia {
    public static final String TITULO="euforia";
    public static final String PASTA="palavras";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"euforia"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: euforia"; }

    /** Uso concreto de euforia dentro do yoio. */
    public String uso() {
        return "quando o assunto é euforia, o motor procura em palavras, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de euforia"; }
    public String exemploSaida() {
        return "euforia: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
