package com.pedroca.yoio.temas;

/**
 * saudade — parte "palavras" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class PalavrasSaudade {
    public static final String TITULO="saudade";
    public static final String PASTA="palavras";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"saudade"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: saudade"; }

    /** Uso concreto de saudade dentro do yoio. */
    public String uso() {
        return "quando o assunto é saudade, o motor procura em palavras, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de saudade"; }
    public String exemploSaida() {
        return "saudade: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
