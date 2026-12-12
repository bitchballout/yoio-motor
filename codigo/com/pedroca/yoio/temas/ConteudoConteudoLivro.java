package com.pedroca.yoio.temas;

/**
 * conteudo livro — parte "conteudo" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class ConteudoConteudoLivro {
    public static final String TITULO="conteudo livro";
    public static final String PASTA="conteudo";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"conteudo", "livro"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "conteudo livro: " + entrada.trim();
    }

    /** Uso concreto de conteudo livro dentro do yoio. */
    public String uso() {
        return "quando o assunto é conteudo livro, o motor procura em conteudo, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de conteudo livro"; }
    public String exemploSaida() {
        return "conteudo livro: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
