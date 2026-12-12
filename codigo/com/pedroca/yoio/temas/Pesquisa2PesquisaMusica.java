package com.pedroca.yoio.temas;

/**
 * pesquisa musica — parte "pesquisa-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Pesquisa2PesquisaMusica {
    public static final String TITULO="pesquisa musica";
    public static final String PASTA="pesquisa-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"pesquisa", "musica"};
    }

    public String consulta(String termo){ return "pesquisa musica " + (termo==null?"":termo.trim()); }
}
