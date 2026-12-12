package com.pedroca.yoio.temas;

/**
 * pesquisa tecnologia — parte "pesquisa-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Pesquisa2PesquisaTecnologia {
    public static final String TITULO="pesquisa tecnologia";
    public static final String PASTA="pesquisa-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"pesquisa", "tecnologia"};
    }

    public String consulta(String termo){ return "pesquisa tecnologia " + (termo==null?"":termo.trim()); }

    /** Uso concreto de pesquisa tecnologia dentro do yoio. */
    public String uso() {
        return "quando o assunto é pesquisa tecnologia, o motor procura em pesquisa-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de pesquisa tecnologia"; }
    public String exemploSaida() {
        return "pesquisa tecnologia: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
