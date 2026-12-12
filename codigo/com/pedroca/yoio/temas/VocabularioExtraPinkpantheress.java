package com.pedroca.yoio.temas;

/**
 * pinkpantheress — parte "vocabulario-extra" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class VocabularioExtraPinkpantheress {
    public static final String TITULO="pinkpantheress";
    public static final String PASTA="vocabulario-extra";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"pinkpantheress"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: pinkpantheress"; }
}
