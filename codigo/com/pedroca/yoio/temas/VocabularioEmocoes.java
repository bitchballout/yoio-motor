package com.pedroca.yoio.temas;

/**
 * emocoes — parte "vocabulario" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class VocabularioEmocoes {
    public static final String TITULO="emocoes";
    public static final String PASTA="vocabulario";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"emocoes"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: emocoes"; }

    /** Uso concreto de emocoes dentro do yoio. */
    public String uso() {
        return "quando o assunto é emocoes, o motor procura em vocabulario, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de emocoes"; }
    public String exemploSaida() {
        return "emocoes: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
