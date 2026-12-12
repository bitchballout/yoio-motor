package com.pedroca.yoio.temas;

/**
 * clima — parte "pesquisa" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class PesquisaClima {
    public static final String TITULO="clima";
    public static final String PASTA="pesquisa";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"clima"};
    }

    public String consulta(String termo){ return "clima " + (termo==null?"":termo.trim()); }

    /** Uso concreto de clima dentro do yoio. */
    public String uso() {
        return "quando o assunto é clima, o motor procura em pesquisa, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de clima"; }
    public String exemploSaida() {
        return "clima: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
