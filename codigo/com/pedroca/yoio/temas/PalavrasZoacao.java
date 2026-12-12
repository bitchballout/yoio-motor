package com.pedroca.yoio.temas;

/**
 * zoacao — parte "palavras" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class PalavrasZoacao {
    public static final String TITULO="zoacao";
    public static final String PASTA="palavras";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"zoacao"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: zoacao"; }

    /** Uso concreto de zoacao dentro do yoio. */
    public String uso() {
        return "quando o assunto é zoacao, o motor procura em palavras, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de zoacao"; }
    public String exemploSaida() {
        return "zoacao: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
