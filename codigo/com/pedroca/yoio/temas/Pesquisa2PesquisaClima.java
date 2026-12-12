package com.pedroca.yoio.temas;

/**
 * pesquisa clima — parte "pesquisa-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Pesquisa2PesquisaClima {
    public static final String TITULO="pesquisa clima";
    public static final String PASTA="pesquisa-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"pesquisa", "clima"};
    }

    public String consulta(String termo){ return "pesquisa clima " + (termo==null?"":termo.trim()); }

    /** Uso concreto de pesquisa clima dentro do yoio. */
    public String uso() {
        return "quando o assunto é pesquisa clima, o motor procura em pesquisa-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de pesquisa clima"; }
    public String exemploSaida() {
        return "pesquisa clima: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
