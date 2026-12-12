package com.pedroca.yoio.temas;

/**
 * simsimi local — parte "motor" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class MotorSimsimiLocal {
    public static final String TITULO="simsimi local";
    public static final String PASTA="motor";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"simsimi", "local"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "simsimi local: " + entrada.trim();
    }

    /** Uso concreto de simsimi local dentro do yoio. */
    public String uso() {
        return "quando o assunto é simsimi local, o motor procura em motor, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de simsimi local"; }
    public String exemploSaida() {
        return "simsimi local: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
