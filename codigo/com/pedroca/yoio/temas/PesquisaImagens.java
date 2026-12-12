package com.pedroca.yoio.temas;

/**
 * imagens — parte "pesquisa" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class PesquisaImagens {
    public static final String TITULO="imagens";
    public static final String PASTA="pesquisa";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"imagens"};
    }

    public String consulta(String termo){ return "imagens " + (termo==null?"":termo.trim()); }

    /** Uso concreto de imagens dentro do yoio. */
    public String uso() {
        return "quando o assunto é imagens, o motor procura em pesquisa, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de imagens"; }
    public String exemploSaida() {
        return "imagens: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
