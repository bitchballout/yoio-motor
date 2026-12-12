package com.pedroca.yoio.temas;

/**
 * ppm — parte "motor" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class MotorPpm {
    public static final String TITULO="ppm";
    public static final String PASTA="motor";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"ppm"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "ppm: " + entrada.trim();
    }

    /** Uso concreto de ppm dentro do yoio. */
    public String uso() {
        return "quando o assunto é ppm, o motor procura em motor, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de ppm"; }
    public String exemploSaida() {
        return "ppm: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
