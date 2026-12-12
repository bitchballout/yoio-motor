package com.pedroca.yoio.temas;

/**
 * conteudo funk — parte "conteudo" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class ConteudoConteudoFunk {
    public static final String TITULO="conteudo funk";
    public static final String PASTA="conteudo";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"conteudo", "funk"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "conteudo funk: " + entrada.trim();
    }

    /** Uso concreto de conteudo funk dentro do yoio. */
    public String uso() {
        return "quando o assunto é conteudo funk, o motor procura em conteudo, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de conteudo funk"; }
    public String exemploSaida() {
        return "conteudo funk: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
