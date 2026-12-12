package com.pedroca.yoio.temas;

/**
 * nota — parte "conversa" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class ConversaNota {
    public static final String TITULO="nota";
    public static final String PASTA="conversa";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"nota"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "nota: " + entrada.trim();
    }

    /** Uso concreto de nota dentro do yoio. */
    public String uso() {
        return "quando o assunto é nota, o motor procura em conversa, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de nota"; }
    public String exemploSaida() {
        return "nota: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
