package com.pedroca.yoio.temas;

/**
 * cache — parte "tecnologia-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Tecnologia2Cache {
    public static final String TITULO="cache";
    public static final String PASTA="tecnologia-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"cache"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "cache: " + entrada.trim();
    }

    /** Uso concreto de cache dentro do yoio. */
    public String uso() {
        return "quando o assunto é cache, o motor procura em tecnologia-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de cache"; }
    public String exemploSaida() {
        return "cache: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
