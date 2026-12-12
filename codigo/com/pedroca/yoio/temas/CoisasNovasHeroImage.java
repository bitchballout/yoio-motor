package com.pedroca.yoio.temas;

/**
 * hero image — parte "coisas-novas" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class CoisasNovasHeroImage {
    public static final String TITULO="hero image";
    public static final String PASTA="coisas-novas";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"hero", "image"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "hero image: " + entrada.trim();
    }

    /** Uso concreto de hero image dentro do yoio. */
    public String uso() {
        return "quando o assunto é hero image, o motor procura em coisas-novas, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de hero image"; }
    public String exemploSaida() {
        return "hero image: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
