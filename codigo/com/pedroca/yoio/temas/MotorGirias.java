package com.pedroca.yoio.temas;

/**
 * girias — parte "motor" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class MotorGirias {
    public static final String TITULO="girias";
    public static final String PASTA="motor";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"girias"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "girias: " + entrada.trim();
    }

    /** Uso concreto de girias dentro do yoio. */
    public String uso() {
        return "quando o assunto é girias, o motor procura em motor, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de girias"; }
    public String exemploSaida() {
        return "girias: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
