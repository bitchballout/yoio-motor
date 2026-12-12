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
}
