package com.pedroca.yoio.temas;

/**
 * api rest — parte "tecnologia-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Tecnologia2ApiRest {
    public static final String TITULO="api rest";
    public static final String PASTA="tecnologia-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"api", "rest"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "api rest: " + entrada.trim();
    }

    /** Uso concreto de api rest dentro do yoio. */
    public String uso() {
        return "quando o assunto é api rest, o motor procura em tecnologia-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de api rest"; }
    public String exemploSaida() {
        return "api rest: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
