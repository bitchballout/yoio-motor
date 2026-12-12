package com.pedroca.yoio.temas;

/**
 * rima — parte "conversa" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class ConversaRima {
    public static final String TITULO="rima";
    public static final String PASTA="conversa";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"rima"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "rima: " + entrada.trim();
    }

    /** Uso concreto de rima dentro do yoio. */
    public String uso() {
        return "quando o assunto é rima, o motor procura em conversa, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de rima"; }
    public String exemploSaida() {
        return "rima: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
