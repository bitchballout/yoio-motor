package com.pedroca.yoio.temas;

/**
 * deboche — parte "palavras" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class PalavrasDeboche {
    public static final String TITULO="deboche";
    public static final String PASTA="palavras";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"deboche"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: deboche"; }
}
