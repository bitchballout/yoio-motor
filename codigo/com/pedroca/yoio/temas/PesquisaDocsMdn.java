package com.pedroca.yoio.temas;

/**
 * docs mdn — parte "pesquisa" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class PesquisaDocsMdn {
    public static final String TITULO="docs mdn";
    public static final String PASTA="pesquisa";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"docs", "mdn"};
    }

    public String consulta(String termo){ return "docs mdn " + (termo==null?"":termo.trim()); }
}
