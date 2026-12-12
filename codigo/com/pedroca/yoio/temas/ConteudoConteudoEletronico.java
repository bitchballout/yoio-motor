package com.pedroca.yoio.temas;

/**
 * conteudo eletronico — parte "conteudo" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class ConteudoConteudoEletronico {
    public static final String TITULO="conteudo eletronico";
    public static final String PASTA="conteudo";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"conteudo", "eletronico"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "conteudo eletronico: " + entrada.trim();
    }

    /** Uso concreto de conteudo eletronico dentro do yoio. */
    public String uso() {
        return "quando o assunto é conteudo eletronico, o motor procura em conteudo, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de conteudo eletronico"; }
    public String exemploSaida() {
        return "conteudo eletronico: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
