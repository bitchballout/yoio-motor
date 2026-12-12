package com.pedroca.yoio.temas;

/**
 * debate — parte "conversa" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class ConversaDebate {
    public static final String TITULO="debate";
    public static final String PASTA="conversa";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"debate"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "debate: " + entrada.trim();
    }

    /** Uso concreto de debate dentro do yoio. */
    public String uso() {
        return "quando o assunto é debate, o motor procura em conversa, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de debate"; }
    public String exemploSaida() {
        return "debate: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
