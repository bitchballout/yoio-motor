package com.pedroca.yoio.temas;

/**
 * preview de link — parte "tecnologia" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class TecnologiaPreviewDeLink {
    public static final String TITULO="preview de link";
    public static final String PASTA="tecnologia";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"preview", "de", "link"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "preview de link: " + entrada.trim();
    }

    /** Uso concreto de preview de link dentro do yoio. */
    public String uso() {
        return "quando o assunto é preview de link, o motor procura em tecnologia, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de preview de link"; }
    public String exemploSaida() {
        return "preview de link: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
