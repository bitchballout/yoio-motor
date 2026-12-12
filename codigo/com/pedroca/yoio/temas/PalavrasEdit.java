package com.pedroca.yoio.temas;

/**
 * edit — parte "palavras" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class PalavrasEdit {
    public static final String TITULO="edit";
    public static final String PASTA="palavras";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"edit"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: edit"; }

    /** Uso concreto de edit dentro do yoio. */
    public String uso() {
        return "quando o assunto é edit, o motor procura em palavras, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de edit"; }
    public String exemploSaida() {
        return "edit: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
