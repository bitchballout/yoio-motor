package com.pedroca.yoio.temas;

/**
 * pesquisa jogo — parte "pesquisa-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Pesquisa2PesquisaJogo {
    public static final String TITULO="pesquisa jogo";
    public static final String PASTA="pesquisa-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"pesquisa", "jogo"};
    }

    public String consulta(String termo){ return "pesquisa jogo " + (termo==null?"":termo.trim()); }

    /** Uso concreto de pesquisa jogo dentro do yoio. */
    public String uso() {
        return "quando o assunto é pesquisa jogo, o motor procura em pesquisa-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de pesquisa jogo"; }
    public String exemploSaida() {
        return "pesquisa jogo: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
