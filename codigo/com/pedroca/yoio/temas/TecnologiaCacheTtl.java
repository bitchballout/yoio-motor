package com.pedroca.yoio.temas;

/**
 * cache ttl — parte "tecnologia" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class TecnologiaCacheTtl {
    public static final String TITULO="cache ttl";
    public static final String PASTA="tecnologia";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"cache", "ttl"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "cache ttl: " + entrada.trim();
    }

    /** Uso concreto de cache ttl dentro do yoio. */
    public String uso() {
        return "quando o assunto é cache ttl, o motor procura em tecnologia, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de cache ttl"; }
    public String exemploSaida() {
        return "cache ttl: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
