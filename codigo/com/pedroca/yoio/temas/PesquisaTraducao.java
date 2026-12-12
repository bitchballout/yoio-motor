package com.pedroca.yoio.temas;

/**
 * traducao — parte "pesquisa" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class PesquisaTraducao {
    public static final String TITULO="traducao";
    public static final String PASTA="pesquisa";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"traducao"};
    }

    public String consulta(String termo){ return "traducao " + (termo==null?"":termo.trim()); }

    /** Uso concreto de traducao dentro do yoio. */
    public String uso() {
        return "quando o assunto é traducao, o motor procura em pesquisa, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de traducao"; }
    public String exemploSaida() {
        return "traducao: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
