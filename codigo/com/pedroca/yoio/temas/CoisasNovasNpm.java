package com.pedroca.yoio.temas;

/**
 * npm — parte "coisas-novas" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class CoisasNovasNpm {
    public static final String TITULO="npm";
    public static final String PASTA="coisas-novas";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"npm"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "npm: " + entrada.trim();
    }

    /** Uso concreto de npm dentro do yoio. */
    public String uso() {
        return "quando o assunto é npm, o motor procura em coisas-novas, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de npm"; }
    public String exemploSaida() {
        return "npm: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
