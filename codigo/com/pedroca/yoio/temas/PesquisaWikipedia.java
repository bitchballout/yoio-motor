package com.pedroca.yoio.temas;

/**
 * wikipedia — parte "pesquisa" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class PesquisaWikipedia {
    public static final String TITULO="wikipedia";
    public static final String PASTA="pesquisa";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"wikipedia"};
    }

    public String consulta(String termo){ return "wikipedia " + (termo==null?"":termo.trim()); }

    /** Uso concreto de wikipedia dentro do yoio. */
    public String uso() {
        return "quando o assunto é wikipedia, o motor procura em pesquisa, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de wikipedia"; }
    public String exemploSaida() {
        return "wikipedia: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
