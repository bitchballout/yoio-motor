package com.pedroca.yoio.temas;

/**
 * websocket — parte "tecnologia-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Tecnologia2Websocket {
    public static final String TITULO="websocket";
    public static final String PASTA="tecnologia-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"websocket"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "websocket: " + entrada.trim();
    }

    /** Uso concreto de websocket dentro do yoio. */
    public String uso() {
        return "quando o assunto é websocket, o motor procura em tecnologia-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de websocket"; }
    public String exemploSaida() {
        return "websocket: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
