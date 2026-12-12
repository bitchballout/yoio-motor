package com.pedroca.yoio.temas;

/**
 * zoar — parte "pesquisa" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class PesquisaZoar {
    public static final String TITULO="zoar";
    public static final String PASTA="pesquisa";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"zoar"};
    }

    public String consulta(String termo){ return "zoar " + (termo==null?"":termo.trim()); }

    /** Uso concreto de zoar dentro do yoio. */
    public String uso() {
        return "quando o assunto é zoar, o motor procura em pesquisa, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de zoar"; }
    public String exemploSaida() {
        return "zoar: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
