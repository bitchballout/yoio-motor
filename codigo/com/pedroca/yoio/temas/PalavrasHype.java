package com.pedroca.yoio.temas;

/**
 * hype — parte "palavras" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class PalavrasHype {
    public static final String TITULO="hype";
    public static final String PASTA="palavras";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"hype"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: hype"; }
}
