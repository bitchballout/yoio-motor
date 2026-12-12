package com.pedroca.yoio.temas;

/**
 * noticias — parte "pesquisa" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class PesquisaNoticias {
    public static final String TITULO="noticias";
    public static final String PASTA="pesquisa";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"noticias"};
    }

    public String consulta(String termo){ return "noticias " + (termo==null?"":termo.trim()); }

    /** Uso concreto de noticias dentro do yoio. */
    public String uso() {
        return "quando o assunto é noticias, o motor procura em pesquisa, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de noticias"; }
    public String exemploSaida() {
        return "noticias: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
