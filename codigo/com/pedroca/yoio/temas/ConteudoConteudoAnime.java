package com.pedroca.yoio.temas;

/**
 * conteudo anime — parte "conteudo" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class ConteudoConteudoAnime {
    public static final String TITULO="conteudo anime";
    public static final String PASTA="conteudo";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"conteudo", "anime"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "conteudo anime: " + entrada.trim();
    }

    /** Uso concreto de conteudo anime dentro do yoio. */
    public String uso() {
        return "quando o assunto é conteudo anime, o motor procura em conteudo, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de conteudo anime"; }
    public String exemploSaida() {
        return "conteudo anime: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
