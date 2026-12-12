package com.pedroca.yoio.temas;

/**
 * conteudo spotify — parte "conteudo" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class ConteudoConteudoSpotify {
    public static final String TITULO="conteudo spotify";
    public static final String PASTA="conteudo";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"conteudo", "spotify"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "conteudo spotify: " + entrada.trim();
    }

    /** Uso concreto de conteudo spotify dentro do yoio. */
    public String uso() {
        return "quando o assunto é conteudo spotify, o motor procura em conteudo, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de conteudo spotify"; }
    public String exemploSaida() {
        return "conteudo spotify: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
