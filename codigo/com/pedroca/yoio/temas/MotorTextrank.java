package com.pedroca.yoio.temas;

/**
 * textrank — parte "motor" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class MotorTextrank {
    public static final String TITULO="textrank";
    public static final String PASTA="motor";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"textrank"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "textrank: " + entrada.trim();
    }

    /** Uso concreto de textrank dentro do yoio. */
    public String uso() {
        return "quando o assunto é textrank, o motor procura em motor, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de textrank"; }
    public String exemploSaida() {
        return "textrank: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
