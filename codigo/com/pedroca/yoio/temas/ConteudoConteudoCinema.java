package com.pedroca.yoio.temas;

/**
 * conteudo cinema — parte "conteudo" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class ConteudoConteudoCinema {
    public static final String TITULO="conteudo cinema";
    public static final String PASTA="conteudo";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"conteudo", "cinema"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "conteudo cinema: " + entrada.trim();
    }

    /** Uso concreto de conteudo cinema dentro do yoio. */
    public String uso() {
        return "quando o assunto é conteudo cinema, o motor procura em conteudo, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de conteudo cinema"; }
    public String exemploSaida() {
        return "conteudo cinema: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
