package com.pedroca.yoio.temas;

/**
 * web — parte "pesquisa" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class PesquisaWeb {
    public static final String TITULO="web";
    public static final String PASTA="pesquisa";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"web"};
    }

    public String consulta(String termo){ return "web " + (termo==null?"":termo.trim()); }

    /** Uso concreto de web dentro do yoio. */
    public String uso() {
        return "quando o assunto é web, o motor procura em pesquisa, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de web"; }
    public String exemploSaida() {
        return "web: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
