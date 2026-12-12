package com.pedroca.yoio.temas;

/**
 * clerk — parte "coisas-novas" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class CoisasNovasClerk {
    public static final String TITULO="clerk";
    public static final String PASTA="coisas-novas";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"clerk"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "clerk: " + entrada.trim();
    }

    /** Uso concreto de clerk dentro do yoio. */
    public String uso() {
        return "quando o assunto é clerk, o motor procura em coisas-novas, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de clerk"; }
    public String exemploSaida() {
        return "clerk: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
