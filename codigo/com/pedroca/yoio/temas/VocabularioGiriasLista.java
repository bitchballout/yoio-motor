package com.pedroca.yoio.temas;

/**
 * girias lista — parte "vocabulario" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class VocabularioGiriasLista {
    public static final String TITULO="girias lista";
    public static final String PASTA="vocabulario";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"girias", "lista"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: girias lista"; }
}
