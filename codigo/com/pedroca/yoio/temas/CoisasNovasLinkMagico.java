package com.pedroca.yoio.temas;

/**
 * link magico — parte "coisas-novas" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class CoisasNovasLinkMagico {
    public static final String TITULO="link magico";
    public static final String PASTA="coisas-novas";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"link", "magico"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "link magico: " + entrada.trim();
    }

    /** Uso concreto de link magico dentro do yoio. */
    public String uso() {
        return "quando o assunto é link magico, o motor procura em coisas-novas, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de link magico"; }
    public String exemploSaida() {
        return "link magico: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
