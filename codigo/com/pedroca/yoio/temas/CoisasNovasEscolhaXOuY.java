package com.pedroca.yoio.temas;

/**
 * escolha x ou y — parte "coisas-novas" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class CoisasNovasEscolhaXOuY {
    public static final String TITULO="escolha x ou y";
    public static final String PASTA="coisas-novas";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"escolha", "x", "ou", "y"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "escolha x ou y: " + entrada.trim();
    }

    /** Uso concreto de escolha x ou y dentro do yoio. */
    public String uso() {
        return "quando o assunto é escolha x ou y, o motor procura em coisas-novas, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de escolha x ou y"; }
    public String exemploSaida() {
        return "escolha x ou y: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
