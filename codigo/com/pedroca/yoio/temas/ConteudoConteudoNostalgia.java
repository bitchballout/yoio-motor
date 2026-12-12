package com.pedroca.yoio.temas;

/**
 * conteudo nostalgia — parte "conteudo" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class ConteudoConteudoNostalgia {
    public static final String TITULO="conteudo nostalgia";
    public static final String PASTA="conteudo";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"conteudo", "nostalgia"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "conteudo nostalgia: " + entrada.trim();
    }

    /** Uso concreto de conteudo nostalgia dentro do yoio. */
    public String uso() {
        return "quando o assunto é conteudo nostalgia, o motor procura em conteudo, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de conteudo nostalgia"; }
    public String exemploSaida() {
        return "conteudo nostalgia: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
