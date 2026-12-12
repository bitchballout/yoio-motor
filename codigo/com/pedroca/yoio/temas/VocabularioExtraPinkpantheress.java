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

    /** Uso concreto de pinkpantheress dentro do yoio. */
    public String uso() {
        return "quando o assunto é pinkpantheress, o motor procura em vocabulario-extra, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de pinkpantheress"; }
    public String exemploSaida() {
        return "pinkpantheress: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
