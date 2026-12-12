package com.pedroca.yoio.temas;

/**
 * reacao 67 — parte "coisas-novas" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class CoisasNovasReacao67 {
    public static final String TITULO="reacao 67";
    public static final String PASTA="coisas-novas";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"reacao", "67"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "reacao 67: " + entrada.trim();
    }

    /** Uso concreto de reacao 67 dentro do yoio. */
    public String uso() {
        return "quando o assunto é reacao 67, o motor procura em coisas-novas, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de reacao 67"; }
    public String exemploSaida() {
        return "reacao 67: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
