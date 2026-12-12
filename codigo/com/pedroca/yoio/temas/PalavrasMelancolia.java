package com.pedroca.yoio.temas;

/**
 * melancolia — parte "palavras" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class PalavrasMelancolia {
    public static final String TITULO="melancolia";
    public static final String PASTA="palavras";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"melancolia"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: melancolia"; }

    /** Uso concreto de melancolia dentro do yoio. */
    public String uso() {
        return "quando o assunto é melancolia, o motor procura em palavras, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de melancolia"; }
    public String exemploSaida() {
        return "melancolia: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
