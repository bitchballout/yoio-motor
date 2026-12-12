package com.pedroca.yoio.temas;

/**
 * memoria — parte "motor" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class MotorMemoria {
    public static final String TITULO="memoria";
    public static final String PASTA="motor";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"memoria"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "memoria: " + entrada.trim();
    }

    /** Uso concreto de memoria dentro do yoio. */
    public String uso() {
        return "quando o assunto é memoria, o motor procura em motor, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de memoria"; }
    public String exemploSaida() {
        return "memoria: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
