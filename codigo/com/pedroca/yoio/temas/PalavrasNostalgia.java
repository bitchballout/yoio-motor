package com.pedroca.yoio.temas;

/**
 * nostalgia — parte "palavras" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class PalavrasNostalgia {
    public static final String TITULO="nostalgia";
    public static final String PASTA="palavras";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"nostalgia"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: nostalgia"; }

    /** Uso concreto de nostalgia dentro do yoio. */
    public String uso() {
        return "quando o assunto é nostalgia, o motor procura em palavras, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de nostalgia"; }
    public String exemploSaida() {
        return "nostalgia: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
