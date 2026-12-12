package com.pedroca.yoio.temas;

/**
 * dor — parte "motor" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class MotorDor {
    public static final String TITULO="dor";
    public static final String PASTA="motor";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"dor"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "dor: " + entrada.trim();
    }

    /** Uso concreto de dor dentro do yoio. */
    public String uso() {
        return "quando o assunto é dor, o motor procura em motor, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de dor"; }
    public String exemploSaida() {
        return "dor: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
