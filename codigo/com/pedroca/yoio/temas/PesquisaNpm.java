package com.pedroca.yoio.temas;

/**
 * npm — parte "pesquisa" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class PesquisaNpm {
    public static final String TITULO="npm";
    public static final String PASTA="pesquisa";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"npm"};
    }

    public String consulta(String termo){ return "npm " + (termo==null?"":termo.trim()); }
}
