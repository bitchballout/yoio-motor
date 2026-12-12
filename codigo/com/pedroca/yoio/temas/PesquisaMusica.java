package com.pedroca.yoio.temas;

/**
 * musica — parte "pesquisa" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class PesquisaMusica {
    public static final String TITULO="musica";
    public static final String PASTA="pesquisa";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"musica"};
    }

    public String consulta(String termo){ return "musica " + (termo==null?"":termo.trim()); }
}
