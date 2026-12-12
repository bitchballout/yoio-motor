package com.pedroca.yoio.temas;

/**
 * mapas — parte "pesquisa" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class PesquisaMapas {
    public static final String TITULO="mapas";
    public static final String PASTA="pesquisa";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"mapas"};
    }

    public String consulta(String termo){ return "mapas " + (termo==null?"":termo.trim()); }

    /** Uso concreto de mapas dentro do yoio. */
    public String uso() {
        return "quando o assunto é mapas, o motor procura em pesquisa, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de mapas"; }
    public String exemploSaida() {
        return "mapas: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
