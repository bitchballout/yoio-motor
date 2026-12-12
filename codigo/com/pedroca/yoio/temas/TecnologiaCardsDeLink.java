package com.pedroca.yoio.temas;

/**
 * cards de link — parte "tecnologia" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class TecnologiaCardsDeLink {
    public static final String TITULO="cards de link";
    public static final String PASTA="tecnologia";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"cards", "de", "link"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "cards de link: " + entrada.trim();
    }

    /** Uso concreto de cards de link dentro do yoio. */
    public String uso() {
        return "quando o assunto é cards de link, o motor procura em tecnologia, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de cards de link"; }
    public String exemploSaida() {
        return "cards de link: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
