package com.pedroca.yoio.temas;

/**
 * pesquisa arte — parte "pesquisa-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Pesquisa2PesquisaArte {
    public static final String TITULO="pesquisa arte";
    public static final String PASTA="pesquisa-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"pesquisa", "arte"};
    }

    public String consulta(String termo){ return "pesquisa arte " + (termo==null?"":termo.trim()); }
}
