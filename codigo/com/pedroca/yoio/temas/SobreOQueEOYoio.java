package com.pedroca.yoio.temas;

/**
 * o que e o yoio — parte "sobre" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class SobreOQueEOYoio {
    public static final String TITULO="o que e o yoio";
    public static final String PASTA="sobre";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"o", "que", "e", "o", "yoio"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "o que e o yoio: " + entrada.trim();
    }

    /** Uso concreto de o que e o yoio dentro do yoio. */
    public String uso() {
        return "quando o assunto é o que e o yoio, o motor procura em sobre, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de o que e o yoio"; }
    public String exemploSaida() {
        return "o que e o yoio: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
