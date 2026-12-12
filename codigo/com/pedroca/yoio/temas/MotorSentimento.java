package com.pedroca.yoio.temas;

/**
 * sentimento — parte "motor" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class MotorSentimento {
    public static final String TITULO="sentimento";
    public static final String PASTA="motor";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"sentimento"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "sentimento: " + entrada.trim();
    }

    /** Uso concreto de sentimento dentro do yoio. */
    public String uso() {
        return "quando o assunto é sentimento, o motor procura em motor, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de sentimento"; }
    public String exemploSaida() {
        return "sentimento: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
