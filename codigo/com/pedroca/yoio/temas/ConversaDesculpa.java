package com.pedroca.yoio.temas;

/**
 * desculpa — parte "conversa" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class ConversaDesculpa {
    public static final String TITULO="desculpa";
    public static final String PASTA="conversa";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"desculpa"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "desculpa: " + entrada.trim();
    }

    /** Uso concreto de desculpa dentro do yoio. */
    public String uso() {
        return "quando o assunto é desculpa, o motor procura em conversa, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de desculpa"; }
    public String exemploSaida() {
        return "desculpa: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
