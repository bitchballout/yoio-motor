package com.pedroca.yoio.temas;

/**
 * conteudo meme — parte "conteudo" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class ConteudoConteudoMeme {
    public static final String TITULO="conteudo meme";
    public static final String PASTA="conteudo";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"conteudo", "meme"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "conteudo meme: " + entrada.trim();
    }

    /** Uso concreto de conteudo meme dentro do yoio. */
    public String uso() {
        return "quando o assunto é conteudo meme, o motor procura em conteudo, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de conteudo meme"; }
    public String exemploSaida() {
        return "conteudo meme: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
